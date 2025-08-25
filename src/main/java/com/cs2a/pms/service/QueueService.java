package com.cs2a.pms.service;

import com.cs2a.pms.domain.Patient;
import com.cs2a.pms.domain.Severity;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class QueueService {

    private final ReentrantLock lock = new ReentrantLock();

    // Critical: ordered by severity (1..5) then arrival time
    private final PriorityQueue<Patient> criticalQueue =
            new PriorityQueue<>(Comparator
                    .comparingInt((Patient p) -> p.getSeverity().getLevel())
                    .thenComparing(Patient::getArrival));

    // Normal: FIFO
    private final ArrayDeque<Patient> normalQueue = new ArrayDeque<>();

    // Simple ID generator (or move this elsewhere if you’ll persist later)
    private final AtomicInteger idSeq = new AtomicInteger(1);

    // Metrics
    private int totalServed = 0;
    private int maxCriticalSize = 0;
    private int maxNormalSize = 0;

    // Wait-time aggregates per severity level (1..5)
    private final long[] totalWaitNanosByLevel = new long[6];
    private final int[] countByLevel = new int[6];

    public int nextId() {
        return idSeq.getAndIncrement();
    }

    public void arrive(Patient p) {
        lock.lock();
        try {
            if (p.getSeverity().isCritical()) {
                criticalQueue.add(p);
                maxCriticalSize = Math.max(maxCriticalSize, criticalQueue.size());
            } else {
                normalQueue.addLast(p);
                maxNormalSize = Math.max(maxNormalSize, normalQueue.size());
            }
        } finally {
            lock.unlock();
        }
    }

    /** Returns the next patient to be treated or null if none. Updates metrics. */
    public Patient treatNext() {
        lock.lock();
        try {
            Patient served = !criticalQueue.isEmpty()
                    ? criticalQueue.poll()
                    : normalQueue.pollFirst();

            if (served != null) {
                totalServed++;
                int level = served.getSeverity().getLevel();
                long waitNanos = Duration.between(served.getArrival(), LocalDateTime.now()).toNanos();
                totalWaitNanosByLevel[level] += waitNanos;
                countByLevel[level] += 1;
            }
            return served;
        } finally {
            lock.unlock();
        }
    }

    /** Thread-safe snapshots of the queues (copies). */
    public List<Patient> snapshotCritical() {
        lock.lock();
        try { return new ArrayList<>(criticalQueue); }
        finally { lock.unlock(); }
    }

    public List<Patient> snapshotNormal() {
        lock.lock();
        try { return new ArrayList<>(normalQueue); }
        finally { lock.unlock(); }
    }

    public int getTotalServed() { return totalServed; }
    public int getMaxCriticalSize() { return maxCriticalSize; }
    public int getMaxNormalSize() { return maxNormalSize; }

    /** Average wait in minutes per severity. Missing levels are omitted. */
    public Map<Integer, Double> avgWaitMinutesBySeverity() {
        Map<Integer, Double> out = new LinkedHashMap<>();
        for (int lvl = 1; lvl <= 5; lvl++) {
            if (countByLevel[lvl] > 0) {
                double min = (totalWaitNanosByLevel[lvl] / 1_000_000_000.0) / 60.0 / countByLevel[lvl];
                out.put(lvl, Math.round(min * 100.0) / 100.0); // round to 2 dp
            }
        }
        return out;
    }
}
