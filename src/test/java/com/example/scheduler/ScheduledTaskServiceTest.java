package com.example.scheduler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.context.TestPropertySource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for ScheduledTaskService class.
 * Tests the individual scheduled task methods without actual scheduling.
 */
@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
@SpringBootTest(classes = ScheduledTaskApplication.class)
@TestPropertySource(properties = {
    "spring.task.scheduling.pool.size=1",
    "logging.level.org.springframework.scheduling=DEBUG"
})
class ScheduledTaskServiceTest {

    private ScheduledTaskService scheduledTaskService;
    private ByteArrayOutputStream outputStream;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() {
        scheduledTaskService = new ScheduledTaskService();
        
        // Capture System.out for testing console output
        outputStream = new ByteArrayOutputStream();
        originalOut = System.out;
        System.setOut(new PrintStream(outputStream));
    }

    @Test
    void testDailyTask() {
        // When
        scheduledTaskService.dailyTask();
        
        // Then
        String output = outputStream.toString();
        assertThat(output).contains("[DAILY TASK] Executed at:");
        assertThat(output).contains("Running daily maintenance task");
        
        // Verify timestamp format
        String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        assertThat(output).contains(currentTime);
    }

    @Test
    void testFixedRateTask() {
        // When - Execute multiple times to test counter
        scheduledTaskService.fixedRateTask();
        scheduledTaskService.fixedRateTask();
        scheduledTaskService.fixedRateTask();
        
        // Then
        String output = outputStream.toString();
        assertThat(output).contains("[FIXED RATE] Task #1 executed at:");
        assertThat(output).contains("[FIXED RATE] Task #2 executed at:");
        assertThat(output).contains("[FIXED RATE] Task #3 executed at:");
        assertThat(output).contains("(every 30 seconds)");
    }

    @Test
    void testFixedDelayTask() throws InterruptedException {
        // Given
        long startTime = System.currentTimeMillis();
        
        // When
        scheduledTaskService.fixedDelayTask();
        
        // Then
        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;
        
        String output = outputStream.toString();
        assertThat(output).contains("[FIXED DELAY] Task executed at:");
        assertThat(output).contains("(15 seconds after previous completion)");
        
        // Verify that the method includes the 2-second sleep
        assertThat(executionTime).isGreaterThanOrEqualTo(2000);
    }

    @Test
    void testEveryMinuteTask() {
        // When
        scheduledTaskService.everyMinuteTask();
        
        // Then
        String output = outputStream.toString();
        assertThat(output).contains("[CRON MINUTE] Task executed at:");
        assertThat(output).contains("Running every minute");
        
        // Verify timestamp format
        String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        assertThat(output).contains(currentTime);
    }

    @Test
    void testDelayedStartTask() {
        // When
        scheduledTaskService.delayedStartTask();
        
        // Then
        String output = outputStream.toString();
        assertThat(output).contains("[DELAYED START] Task executed at:");
        assertThat(output).contains("(started 10s after app launch, runs every 45s)");
    }

    @Test
    void testTaskCounterIncrement() {
        // Given - Initial state
        scheduledTaskService.fixedRateTask();
        String firstOutput = outputStream.toString();
        
        // Reset output stream
        outputStream.reset();
        
        // When - Execute again
        scheduledTaskService.fixedRateTask();
        String secondOutput = outputStream.toString();
        
        // Then - Counter should increment
        assertThat(firstOutput).contains("Task #1");
        assertThat(secondOutput).contains("Task #2");
    }

    @Test
    void testTimestampFormat() {
        // When
        scheduledTaskService.dailyTask();
        
        // Then
        String output = outputStream.toString();
        
        // Verify timestamp format matches expected pattern (yyyy-MM-dd HH:mm:ss)
        assertThat(output).containsPattern("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}");
    }

    @Test
    void testFixedDelayTaskInterruptionHandling() {
        // Given - Create a thread to test interruption
        Thread testThread = new Thread(() -> {
            Thread.currentThread().interrupt(); // Set interrupt flag
            scheduledTaskService.fixedDelayTask();
        });
        
        // When
        testThread.start();
        
        // Then - Should complete without throwing exception
        assertDoesNotThrow(() -> {
            testThread.join(5000); // Wait up to 5 seconds
        });
        
        // Verify output was still generated
        String output = outputStream.toString();
        assertThat(output).contains("[FIXED DELAY] Task executed at:");
    }

    @Test
    void testAllTasksProduceOutput() {
        // When - Execute all tasks
        scheduledTaskService.dailyTask();
        scheduledTaskService.fixedRateTask();
        scheduledTaskService.fixedDelayTask();
        scheduledTaskService.everyMinuteTask();
        scheduledTaskService.delayedStartTask();
        
        // Then - All should produce output
        String output = outputStream.toString();
        assertThat(output).contains("[DAILY TASK]");
        assertThat(output).contains("[FIXED RATE]");
        assertThat(output).contains("[FIXED DELAY]");
        assertThat(output).contains("[CRON MINUTE]");
        assertThat(output).contains("[DELAYED START]");
    }

    @Test
    void testConcurrentExecution() throws InterruptedException {
        // Given - Multiple threads
        Thread thread1 = new Thread(() -> scheduledTaskService.fixedRateTask());
        Thread thread2 = new Thread(() -> scheduledTaskService.fixedRateTask());
        Thread thread3 = new Thread(() -> scheduledTaskService.fixedRateTask());
        
        // When - Execute concurrently
        thread1.start();
        thread2.start();
        thread3.start();
        
        thread1.join();
        thread2.join();
        thread3.join();
        
        // Then - All executions should complete
        String output = outputStream.toString();
        long taskCount = output.lines()
            .filter(line -> line.contains("[FIXED RATE]"))
            .count();
        
        assertThat(taskCount).isEqualTo(3);
    }

    void tearDown() {
        // Restore original System.out
        System.setOut(originalOut);
    }
}
