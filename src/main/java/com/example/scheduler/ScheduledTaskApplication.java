package com.example.scheduler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Spring Boot application demonstrating scheduled task execution.
 * 
 * This application showcases:
 * - @EnableScheduling to enable Spring's scheduling capabilities
 * - @Scheduled annotation with different scheduling options
 * - Cron expressions for complex scheduling
 * - Fixed rate and fixed delay scheduling
 */
@SpringBootApplication
@EnableScheduling
public class ScheduledTaskApplication {

    public static void main(String[] args) {
        SpringApplication.run(ScheduledTaskApplication.class, args);
        System.out.println("Scheduled Task Application started successfully!");
        System.out.println("Check console for scheduled task executions...");
    }
}

/**
 * Component containing scheduled tasks demonstrating different scheduling approaches.
 */
@Component
class ScheduledTaskService {
    
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private int taskCounter = 0;

    /**
     * Scheduled task using cron expression - runs at 5 AM every day.
     * Cron format: second minute hour day-of-month month day-of-week
     * "0 0 5 * * ?" = 0 seconds, 0 minutes, 5 hours, any day of month, any month, any day of week
     */
    @Scheduled(cron = "0 0 5 * * ?")
    public void dailyTask() {
        String currentTime = LocalDateTime.now().format(formatter);
        System.out.println("[DAILY TASK] Executed at: " + currentTime + " - Running daily maintenance task");
    }

    /**
     * Scheduled task using fixed rate - runs every 30 seconds.
     * Fixed rate means the task will run every 30 seconds regardless of how long the previous execution took.
     */
    @Scheduled(fixedRate = 30000)
    public void fixedRateTask() {
        taskCounter++;
        String currentTime = LocalDateTime.now().format(formatter);
        System.out.println("[FIXED RATE] Task #" + taskCounter + " executed at: " + currentTime + " (every 30 seconds)");
    }

    /**
     * Scheduled task using fixed delay - runs 15 seconds after the previous execution completes.
     * Fixed delay means there will be a 15-second gap between the completion of one execution and the start of the next.
     */
    @Scheduled(fixedDelay = 15000)
    public void fixedDelayTask() {
        String currentTime = LocalDateTime.now().format(formatter);
        System.out.println("[FIXED DELAY] Task executed at: " + currentTime + " (15 seconds after previous completion)");
        
        // Simulate some processing time
        try {
            Thread.sleep(2000); // 2 seconds processing time
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Scheduled task using cron expression - runs every minute.
     * "0 * * * * ?" = at 0 seconds of every minute
     */
    @Scheduled(cron = "0 * * * * ?")
    public void everyMinuteTask() {
        String currentTime = LocalDateTime.now().format(formatter);
        System.out.println("[CRON MINUTE] Task executed at: " + currentTime + " - Running every minute");
    }

    /**
     * Scheduled task with initial delay - starts 10 seconds after application startup, then runs every 45 seconds.
     */
    @Scheduled(fixedRate = 45000, initialDelay = 10000)
    public void delayedStartTask() {
        String currentTime = LocalDateTime.now().format(formatter);
        System.out.println("[DELAYED START] Task executed at: " + currentTime + " (started 10s after app launch, runs every 45s)");
    }
}
