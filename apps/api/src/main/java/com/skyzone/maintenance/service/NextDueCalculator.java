package com.skyzone.maintenance.service;

import com.skyzone.maintenance.domain.PMFrequency;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

@Component
public class NextDueCalculator {

    private static final Map<PMFrequency, Duration> INTERVALS = Map.of(
            PMFrequency.DAILY, Duration.ofDays(1),
            PMFrequency.WEEKLY, Duration.ofDays(7),
            PMFrequency.MONTHLY, Duration.ofDays(30),
            PMFrequency.QUARTERLY, Duration.ofDays(91),
            PMFrequency.SEMIANNUAL, Duration.ofDays(182),
            PMFrequency.ANNUAL, Duration.ofDays(365));

    // OEM_DEFINED and AS_NEEDED have no fixed interval - leadership sets
    // nextDue manually for those, so this returns null rather than guessing.
    public Instant compute(PMFrequency frequency, Instant from) {
        Duration interval = INTERVALS.get(frequency);
        if (interval == null) return null;
        Instant base = from != null ? from : Instant.now();
        return base.plus(interval);
    }
}
