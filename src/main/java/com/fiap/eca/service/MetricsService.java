package com.fiap.eca.service;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MetricsService {
    private final AtomicLong totalReadings = new AtomicLong();
    private volatile long lastTimestampMs = 0L;
    private final AtomicLong counterWindow = new AtomicLong();
    private volatile long windowStartMs = System.currentTimeMillis();
    private volatile double rps = 0.0;

    public void markReading() {
        totalReadings.incrementAndGet();
        lastTimestampMs = System.currentTimeMillis();
        long now = lastTimestampMs;
        long count = counterWindow.incrementAndGet();
        long elapsed = Math.max(1, now - windowStartMs);
        // cálculo simples de RPS por janela deslizante
        rps = (count * 1000.0) / elapsed;
        if (elapsed > 5000) { // reseta janela a cada 5s para estabilidade
            counterWindow.set(0);
            windowStartMs = now;
        }
    }

    public long getTotalReadings() {
        return totalReadings.get();
    }

    public double getReadingsPerSecond() {
        return rps;
    }

    public long getLastTimestampMs() {
        return lastTimestampMs;
    }
}
