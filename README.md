# Scheduled Task Executor - Spring Boot Application

This is a Spring Boot application that demonstrates scheduled task execution using various scheduling approaches.

## Project Structure

```
task-72/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── example/
│                   └── scheduler/
│                       └── ScheduledTaskApplication.java
├── pom.xml
├── README.md
└── task-72-prompt.txt
```

## Features Demonstrated

- **@EnableScheduling** - Enables Spring's scheduling capabilities
- **@Scheduled** with cron expressions
- **@Scheduled** with fixed rate
- **@Scheduled** with fixed delay
- **@Scheduled** with initial delay

## Scheduled Tasks Included

1. **Daily Task** - Runs at 5 AM every day using cron expression `"0 0 5 * * ?"`
2. **Fixed Rate Task** - Runs every 30 seconds regardless of execution time
3. **Fixed Delay Task** - Runs 15 seconds after previous execution completes
4. **Every Minute Task** - Runs every minute using cron expression `"0 * * * * ?"`
5. **Delayed Start Task** - Starts 10 seconds after app launch, then runs every 45 seconds

## How to Build and Run

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Commands

1. **Clean and Compile:**

   ```bash
   mvn clean compile
   ```

2. **Run the Application:**

   ```bash
   mvn spring-boot:run
   ```

3. **Alternative - Build JAR and Run:**
   ```bash
   mvn clean package
   java -jar target/scheduled-task-executor-1.0.0.jar
   ```

## Expected Output

When you run the application, you'll see console output like:

```
Scheduled Task Application started successfully!
Check console for scheduled task executions...
[FIXED RATE] Task #1 executed at: 2025-01-15 18:06:48 (every 30 seconds)
[DELAYED START] Task executed at: 2025-01-15 18:06:58 (started 10s after app launch, runs every 45s)
[CRON MINUTE] Task executed at: 2025-01-15 18:07:00 - Running every minute
[FIXED DELAY] Task executed at: 2025-01-15 18:07:03 (15 seconds after previous completion)
```

## Cron Expression Examples

- `"0 0 5 * * ?"` - Every day at 5:00 AM
- `"0 * * * * ?"` - Every minute
- `"0 0 */2 * * ?"` - Every 2 hours
- `"0 0 9-17 * * MON-FRI"` - Every hour from 9 AM to 5 PM, Monday to Friday

## Key Annotations Used

- `@SpringBootApplication` - Main Spring Boot application class
- `@EnableScheduling` - Enables Spring's scheduling capabilities
- `@Component` - Makes the class a Spring-managed bean
- `@Scheduled` - Marks methods for scheduled execution

## Skills Demonstrated

- Task scheduling in Spring Boot
- Spring's scheduling annotations
- Cron expression syntax
- Different scheduling strategies (fixed rate, fixed delay, cron)
- Proper Spring Boot application structure
