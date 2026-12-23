package com.onlinevoting.util;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.metrics.Meter;
import org.springframework.stereotype.Component;

/**
 * Reused and adapted from main branch (ApexVoter) MetricsUtil.
 * Tracks total votes successfully cast using OpenTelemetry.
 */
@Component
public class MetricsUtil {

    private final LongCounter votesCastCounter;

    public MetricsUtil() {
        Meter meter = GlobalOpenTelemetry.getMeter("OnlineVotingSystem");
        this.votesCastCounter = meter.counterBuilder("votes_cast_total")
                .setDescription("Total votes successfully cast")
                .setUnit("1")
                .build();
    }

    public void incrementVotesCast() {
        votesCastCounter.add(1);
    }
}
