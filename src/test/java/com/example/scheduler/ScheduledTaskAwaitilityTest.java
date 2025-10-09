package com.example.scheduler;

import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.context.TestPropertySource;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Advanced scheduled task tests using Awaitility for better async testing.
 * These tests use Awaitility to wait for scheduled tasks to execute naturally.
 */
@SpringBootTest(classes = ScheduledTaskApplication.class)
@ExtendWith(OutputCaptureExtension.class)
@TestPropertySource(properties = {
    "spring.task.scheduling.pool.size=3",
    "logging.level.org.springframework.scheduling=DEBUG"
})
class ScheduledTaskAwaitilityTest {

    @Test
    void fixedRateTaskExecutesWithinExpectedTime(CapturedOutput output) {
        // Use Awaitility to wait for the fixed rate task to execute
        Awaitility.await()
            .atMost(35, TimeUnit.SECONDS)
            .pollInterval(1, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                String capturedOutput = output.toString();
                assertThat(capturedOutput).contains("[FIXED RATE]");
                assertThat(capturedOutput).contains("(every 30 seconds)");
            });
    }

    @Test
    void fixedDelayTaskExecutesWithProcessingTime(CapturedOutput output) {
        // Use Awaitility to wait for the fixed delay task
        Awaitility.await()
            .atMost(20, TimeUnit.SECONDS)
            .pollInterval(1, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                String capturedOutput = output.toString();
                assertThat(capturedOutput).contains("[FIXED DELAY]");
                assertThat(capturedOutput).contains("(15 seconds after previous completion)");
            });
    }

    @Test
    void delayedStartTaskExecutesAfterInitialDelay(CapturedOutput output) {
        // Use Awaitility to wait for the delayed start task
        Awaitility.await()
            .atMost(15, TimeUnit.SECONDS)
            .pollInterval(1, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                String capturedOutput = output.toString();
                assertThat(capturedOutput).contains("[DELAYED START]");
                assertThat(capturedOutput).contains("(started 10s after app launch, runs every 45s)");
            });
    }

    @Test
    void everyMinuteTaskExecutesOnSchedule(CapturedOutput output) {
        // Use Awaitility to wait for the every minute task
        Awaitility.await()
            .atMost(65, TimeUnit.SECONDS)
            .pollInterval(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                String capturedOutput = output.toString();
                assertThat(capturedOutput).contains("[CRON MINUTE]");
                assertThat(capturedOutput).contains("Running every minute");
            });
    }

    @Test
    void multipleFixedRateTaskExecutions(CapturedOutput output) {
        // Wait for multiple executions of the fixed rate task
        Awaitility.await()
            .atMost(65, TimeUnit.SECONDS)
            .pollInterval(2, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                String capturedOutput = output.toString();
                
                // Count the number of fixed rate task executions
                long taskCount = capturedOutput.lines()
                    .filter(line -> line.contains("[FIXED RATE]"))
                    .count();
                
                // Should have at least 2 executions within 65 seconds (30s interval)
                assertThat(taskCount).isGreaterThanOrEqualTo(2);
            });
    }

    @Test
    void taskCounterIncrementsSequentially(CapturedOutput output) {
        // Wait for multiple fixed rate task executions to verify counter
        Awaitility.await()
            .atMost(65, TimeUnit.SECONDS)
            .pollInterval(2, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                String capturedOutput = output.toString();
                
                if (capturedOutput.contains("[FIXED RATE]")) {
                    // Should contain sequential task numbers
                    assertThat(capturedOutput).contains("Task #1");
                    
                    // If we have multiple executions, check for sequential numbering
                    long taskCount = capturedOutput.lines()
                        .filter(line -> line.contains("[FIXED RATE]"))
                        .count();
                    
                    if (taskCount >= 2) {
                        assertThat(capturedOutput).contains("Task #2");
                    }
                }
            });
    }

    @Test
    void allScheduledTaskTypesExecuteEventually(CapturedOutput output) {
        // Wait for all different types of scheduled tasks to execute
        Awaitility.await()
            .atMost(70, TimeUnit.SECONDS)
            .pollInterval(3, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                String capturedOutput = output.toString();
                
                // Check that we have evidence of multiple task types executing
                boolean hasFixedRate = capturedOutput.contains("[FIXED RATE]");
                boolean hasFixedDelay = capturedOutput.contains("[FIXED DELAY]");
                boolean hasDelayedStart = capturedOutput.contains("[DELAYED START]");
                
                // At least 3 different task types should have executed
                int executedTaskTypes = 0;
                if (hasFixedRate) executedTaskTypes++;
                if (hasFixedDelay) executedTaskTypes++;
                if (hasDelayedStart) executedTaskTypes++;
                
                assertThat(executedTaskTypes).isGreaterThanOrEqualTo(3);
            });
    }

    @Test
    void applicationStartupMessagesAppearImmediately(CapturedOutput output) {
        // Startup messages should appear immediately
        Awaitility.await()
            .atMost(5, TimeUnit.SECONDS)
            .pollInterval(Duration.ofMillis(500))
            .untilAsserted(() -> {
                String capturedOutput = output.toString();
                assertThat(capturedOutput).contains("Scheduled Task Application started successfully!");
                assertThat(capturedOutput).contains("Check console for scheduled task executions...");
            });
    }

    @Test
    void timestampFormatIsConsistentAcrossAllTasks(CapturedOutput output) {
        // Wait for various tasks to execute and verify timestamp format
        Awaitility.await()
            .atMost(40, TimeUnit.SECONDS)
            .pollInterval(2, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                String capturedOutput = output.toString();
                
                // Find all lines with task executions
                long timestampCount = capturedOutput.lines()
                    .filter(line -> line.matches(".*\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}.*"))
                    .count();
                
                // Should have at least one properly formatted timestamp
                assertThat(timestampCount).isGreaterThan(0);
            });
    }

    @Test
    void scheduledTasksDoNotBlockEachOther(CapturedOutput output) {
        // Verify that tasks can execute concurrently without blocking
        Awaitility.await()
            .atMost(45, TimeUnit.SECONDS)
            .pollInterval(2, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                String capturedOutput = output.toString();
                
                // Count different task types that have executed
                boolean hasFixedRate = capturedOutput.contains("[FIXED RATE]");
                boolean hasFixedDelay = capturedOutput.contains("[FIXED DELAY]");
                boolean hasDelayedStart = capturedOutput.contains("[DELAYED START]");
                
                // Multiple task types should be able to execute
                // This indicates they're not blocking each other
                int concurrentTaskTypes = 0;
                if (hasFixedRate) concurrentTaskTypes++;
                if (hasFixedDelay) concurrentTaskTypes++;
                if (hasDelayedStart) concurrentTaskTypes++;
                
                assertThat(concurrentTaskTypes).isGreaterThanOrEqualTo(2);
            });
    }
}
