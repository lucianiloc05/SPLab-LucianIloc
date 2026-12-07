package org.sp.redapple.command;

import java.time.Instant;

/**
 * Tracks lifecycle state and output of asynchronously executed commands.
 */
public record AsyncJobStatus(
    String jobId,
    State state,
    Object result,
    String error,
    Instant createdAt,
    Instant completedAt
) {
    public enum State {
        PENDING,
        RUNNING,
        COMPLETED,
        FAILED
    }

    public static AsyncJobStatus pending(String jobId, Instant createdAt) {
        return new AsyncJobStatus(jobId, State.PENDING, null, null, createdAt, null);
    }

    public static AsyncJobStatus running(String jobId, Instant createdAt) {
        return new AsyncJobStatus(jobId, State.RUNNING, null, null, createdAt, null);
    }

    public static AsyncJobStatus completed(String jobId, Object result, Instant createdAt) {
        return new AsyncJobStatus(jobId, State.COMPLETED, result, null, createdAt, Instant.now());
    }

    public static AsyncJobStatus failed(String jobId, String error, Instant createdAt) {
        return new AsyncJobStatus(jobId, State.FAILED, null, error, createdAt, Instant.now());
    }
}
