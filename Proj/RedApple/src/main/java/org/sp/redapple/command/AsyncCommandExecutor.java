package org.sp.redapple.command;

import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Asynchronous command invoker backed by a fixed worker thread pool.
 * Returns an {@link AsyncJobStatus} handle that clients can poll via {@code /api/jobs/{jobId}}.
 */
@Component
public class AsyncCommandExecutor {

    private final ExecutorService executorPool = Executors.newFixedThreadPool(4);
    private final Map<String, AsyncJobStatus> jobs = new ConcurrentHashMap<>();

    public <R> AsyncJobStatus submit(Command<R> command) {
        String jobId = UUID.randomUUID().toString();
        Instant createdAt = Instant.now();
        AsyncJobStatus pending = AsyncJobStatus.pending(jobId, createdAt);
        jobs.put(jobId, pending);

        executorPool.submit(() -> {
            jobs.put(jobId, AsyncJobStatus.running(jobId, createdAt));
            try {
                R result = command.execute();
                jobs.put(jobId, AsyncJobStatus.completed(jobId, result, createdAt));
            } catch (Exception ex) {
                jobs.put(jobId, AsyncJobStatus.failed(jobId, ex.getMessage(), createdAt));
            }
        });

        return pending;
    }

    public AsyncJobStatus getStatus(String jobId) {
        AsyncJobStatus status = jobs.get(jobId);
        if (status == null) {
            throw new NoSuchElementException("Async job not found: " + jobId);
        }
        return status;
    }

    @PreDestroy
    public void shutdown() {
        executorPool.shutdown();
    }
}
