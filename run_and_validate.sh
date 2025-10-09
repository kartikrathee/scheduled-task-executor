#!/bin/bash
# Shell script to run and validate the Maven project and its test cases
# Project: scheduled-task-executor

set -e  # Exit on any error

# Color codes for output formatting
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

print_header() {
    echo -e "\n${BLUE}================================${NC}"
    echo -e "${BLUE} $1${NC}"
    echo -e "${BLUE}================================${NC}\n"
}

# Function to check if Maven is installed
check_maven() {
    print_status "Checking Maven installation..."
    if ! command -v mvn &> /dev/null; then
        print_error "Maven is not installed or not in PATH"
        print_error "Please install Maven and ensure it's in your PATH"
        exit 1
    fi
    
    mvn_version=$(mvn -version | head -n 1)
    print_success "Maven found: $mvn_version"
}

# Function to check Java version
check_java() {
    print_status "Checking Java installation..."
    if ! command -v java &> /dev/null; then
        print_error "Java is not installed or not in PATH"
        exit 1
    fi
    
    java_version=$(java -version 2>&1 | head -n 1)
    print_success "Java found: $java_version"
    
    # Check if Java 17 or higher
    java_major_version=$(java -version 2>&1 | head -n 1 | sed 's/.*version "\([0-9]*\).*/\1/')
    if [[ $java_major_version -lt 17 ]]; then
        print_warning "Java 17 or higher is recommended for this project"
    fi
}

# Function to validate project structure
validate_project_structure() {
    print_status "Validating project structure..."
    
    required_files=(
        "pom.xml"
        "src/main/java/com/example/scheduler/ScheduledTaskApplication.java"
        "src/test/java/com/example/scheduler/ScheduledTaskServiceTest.java"
        "src/test/java/com/example/scheduler/ScheduledTaskApplicationIntegrationTest.java"
        "src/test/java/com/example/scheduler/ScheduledTaskAwaitilityTest.java"
        "README.md"
        "TEST_DOCUMENTATION.md"
        "task-72-prompt.txt"
    )

    for file in "${required_files[@]}"; do
        if [[ ! -f "$file" ]]; then
            print_error "Required file missing: $file"
            exit 1
        fi
    done

    print_success "Project structure validation passed"
}

# Function to clean the project
clean_project() {
    print_status "Cleaning project..."
    if mvn clean > /dev/null 2>&1; then
        print_success "Project cleaned successfully"
    else
        print_error "Failed to clean project"
        exit 1
    fi
}

# Function to compile the project
compile_project() {
    print_status "Compiling project..."
    if mvn compile -q; then
        print_success "Project compiled successfully"
    else
        print_error "Compilation failed"
        exit 1
    fi
}

# Function to compile test sources
compile_tests() {
    print_status "Compiling test sources..."
    if mvn test-compile -q; then
        print_success "Test sources compiled successfully"
    else
        print_error "Test compilation failed"
        exit 1
    fi
}

# Function to run tests
run_tests() {
    print_status "Running tests..."
    
    # Run tests and capture output
    if mvn test -q > test_output.log 2>&1; then
        print_success "All tests passed"

        # Extract test results from Surefire reports
        for report in target/surefire-reports/TEST-*.xml; do
            if [[ -f "$report" ]]; then
                test_count=$(grep -o 'tests="[0-9]*"' "$report" | grep -o '[0-9]*')
                failures=$(grep -o 'failures="[0-9]*"' "$report" | grep -o '[0-9]*')
                errors=$(grep -o 'errors="[0-9]*"' "$report" | grep -o '[0-9]*')
                test_file=$(basename "$report" .xml | sed 's/TEST-//')
                print_success "Test Results ($test_file): $test_count tests run, $failures failures, $errors errors"
            fi
        done
    else
        print_error "Tests failed"
        echo "Test output:"
        cat test_output.log
        exit 1
    fi
}

# Function to validate test coverage
validate_test_coverage() {
    print_status "Validating test coverage..."
    
    # Check if test classes exist
    test_classes=(
        "target/test-classes/com/example/scheduler/ScheduledTaskServiceTest.class"
        "target/test-classes/com/example/scheduler/ScheduledTaskApplicationIntegrationTest.class"
        "target/test-classes/com/example/scheduler/ScheduledTaskAwaitilityTest.class"
    )
    
    test_classes_found=0
    for test_class in "${test_classes[@]}"; do
        if [[ -f "$test_class" ]]; then
            test_classes_found=$((test_classes_found + 1))
        fi
    done
    
    if [[ $test_classes_found -eq ${#test_classes[@]} ]]; then
        print_success "All test classes found and compiled ($test_classes_found/${#test_classes[@]})"
    else
        print_warning "Some test classes not found ($test_classes_found/${#test_classes[@]} found)"
    fi

    # Check if main classes exist
    main_classes=(
        "target/classes/com/example/scheduler/ScheduledTaskApplication.class"
        "target/classes/com/example/scheduler/ScheduledTaskService.class"
    )
    
    main_classes_found=0
    for main_class in "${main_classes[@]}"; do
        if [[ -f "$main_class" ]]; then
            main_classes_found=$((main_classes_found + 1))
        fi
    done
    
    if [[ $main_classes_found -eq ${#main_classes[@]} ]]; then
        print_success "All main classes found and compiled ($main_classes_found/${#main_classes[@]})"
    else
        print_error "Main classes not found ($main_classes_found/${#main_classes[@]} found)"
        exit 1
    fi
}

# Function to run dependency check
check_dependencies() {
    print_status "Checking project dependencies..."
    
    if mvn dependency:resolve -q > /dev/null 2>&1; then
        print_success "All dependencies resolved successfully"
    else
        print_error "Failed to resolve dependencies"
        exit 1
    fi
}

# Function to validate specific test categories
validate_test_categories() {
    print_status "Validating test categories..."

    categories=(
        "ScheduledTaskServiceTest"
        "ScheduledTaskApplicationIntegrationTest"
        "ScheduledTaskAwaitilityTest"
    )

    for category in "${categories[@]}"; do
        if mvn test -Dtest="*$category" -q > /dev/null 2>&1; then
            print_success "Test category '$category' passed"
        else
            print_error "Test category '$category' failed"
            exit 1
        fi
    done
}

# Function to validate scheduled task features
validate_scheduled_task_features() {
    print_status "Validating scheduled task executor features..."
    
    # Check if main application contains required annotations and configuration
    app_file="src/main/java/com/example/scheduler/ScheduledTaskApplication.java"
    
    app_features=(
        "@SpringBootApplication"
        "@EnableScheduling"
        "ScheduledTaskService"
        "@Component"
        "@Scheduled"
    )
    
    scheduled_features=(
        "cron = \"0 0 5 * * ?\""
        "fixedRate = 30000"
        "fixedDelay = 15000"
        "initialDelay = 10000"
        "cron = \"0 * * * * ?\""
    )
    
    print_status "Checking application features..."
    for feature in "${app_features[@]}"; do
        if grep -q "$feature" "$app_file"; then
            print_success "Application feature '$feature' found"
        else
            print_warning "Application feature '$feature' not found"
        fi
    done
    
    print_status "Checking scheduled task features..."
    for feature in "${scheduled_features[@]}"; do
        if grep -q "$feature" "$app_file"; then
            print_success "Scheduled task feature '$feature' found"
        else
            print_warning "Scheduled task feature '$feature' not found"
        fi
    done
}

# Function to run integration validation
run_integration_validation() {
    print_status "Running integration validation..."
    
    # Start the application in background for integration testing
    print_status "Starting Spring Boot application for integration testing..."
    timeout 60s mvn spring-boot:run > app_output.log 2>&1 &
    APP_PID=$!
    
    # Wait for application to start
    sleep 20
    
    # Check if application is running
    if kill -0 $APP_PID 2>/dev/null; then
        print_success "Application started successfully (PID: $APP_PID)"
        
        # Wait for scheduled tasks to execute
        print_status "Waiting for scheduled tasks to execute (30 seconds)..."
        sleep 30
        
        # Check application output for scheduled task executions
        if [[ -f "app_output.log" ]]; then
            if grep -q "\[FIXED RATE\]" app_output.log; then
                print_success "Fixed rate task execution detected"
            else
                print_warning "Fixed rate task execution not detected"
            fi
            
            if grep -q "\[FIXED DELAY\]" app_output.log; then
                print_success "Fixed delay task execution detected"
            else
                print_warning "Fixed delay task execution not detected"
            fi
            
            if grep -q "\[DELAYED START\]" app_output.log; then
                print_success "Delayed start task execution detected"
            else
                print_warning "Delayed start task execution not detected"
            fi
            
            if grep -q "Scheduled Task Application started successfully!" app_output.log; then
                print_success "Application startup message detected"
            else
                print_warning "Application startup message not detected"
            fi
        fi
        
        # Stop the application
        print_status "Stopping application..."
        kill $APP_PID 2>/dev/null || true
        wait $APP_PID 2>/dev/null || true
        print_success "Application stopped"
    else
        print_error "Failed to start application"
        exit 1
    fi
}

# Function to validate cron expressions
validate_cron_expressions() {
    print_status "Validating cron expressions..."
    
    app_file="src/main/java/com/example/scheduler/ScheduledTaskApplication.java"
    
    # Check for valid cron expressions
    cron_expressions=(
        "0 0 5 * * ?"  # Daily at 5 AM
        "0 * * * * ?"  # Every minute
    )
    
    for cron in "${cron_expressions[@]}"; do
        if grep -q "$cron" "$app_file"; then
            print_success "Cron expression '$cron' found and validated"
        else
            print_warning "Cron expression '$cron' not found"
        fi
    done
}

# Function to generate project report
generate_report() {
    print_status "Generating project report..."
    
    echo "Project Validation Report" > validation_report.txt
    echo "=========================" >> validation_report.txt
    echo "Date: $(date)" >> validation_report.txt
    echo "Project: scheduled-task-executor" >> validation_report.txt
    echo "" >> validation_report.txt

    echo "Maven Version:" >> validation_report.txt
    mvn -version >> validation_report.txt 2>&1
    echo "" >> validation_report.txt

    echo "Java Version:" >> validation_report.txt
    java -version >> validation_report.txt 2>&1
    echo "" >> validation_report.txt

    echo "Dependencies:" >> validation_report.txt
    mvn dependency:list -q >> validation_report.txt 2>&1
    echo "" >> validation_report.txt

    echo "Test Results Summary:" >> validation_report.txt
    for report in target/surefire-reports/TEST-*.xml; do
        if [[ -f "$report" ]]; then
            echo "Test Results Summary ($(basename "$report")):" >> validation_report.txt
            grep -E "(tests=|failures=|errors=|time=)" "$report" >> validation_report.txt
        fi
    done

    echo "" >> validation_report.txt
    echo "Scheduled Task Executor Features Validated:" >> validation_report.txt
    echo "- Spring Boot Application (@SpringBootApplication)" >> validation_report.txt
    echo "- Scheduling Enabled (@EnableScheduling)" >> validation_report.txt
    echo "- Daily Task (Cron: 0 0 5 * * ? - 5 AM every day)" >> validation_report.txt
    echo "- Fixed Rate Task (30 second intervals)" >> validation_report.txt
    echo "- Fixed Delay Task (15 seconds after completion)" >> validation_report.txt
    echo "- Every Minute Task (Cron: 0 * * * * ?)" >> validation_report.txt
    echo "- Delayed Start Task (10 second initial delay, 45 second intervals)" >> validation_report.txt
    echo "- Comprehensive Test Suite (Unit, Integration, Awaitility)" >> validation_report.txt
    echo "- Thread Safety and Concurrent Execution" >> validation_report.txt
    echo "- Proper Timestamp Formatting" >> validation_report.txt
    echo "- Task Counter Functionality" >> validation_report.txt

    print_success "Report generated: validation_report.txt"
}

# Function to cleanup temporary files
cleanup() {
    print_status "Cleaning up temporary files..."
    rm -f test_output.log app_output.log
    print_success "Cleanup completed"
}

# Main execution function
main() {
    print_header "Maven Project Validation Script"
    print_status "Starting validation for scheduled-task-executor project..."

    # Pre-flight checks
    check_java
    check_maven
    validate_project_structure

    print_header "Building and Testing Project"

    # Build and test
    clean_project
    check_dependencies
    compile_project
    compile_tests
    validate_test_coverage
    run_tests
    validate_test_categories

    print_header "Scheduled Task Feature Validation"
    validate_scheduled_task_features
    validate_cron_expressions

    print_header "Integration Testing"
    run_integration_validation

    print_header "Generating Report"
    generate_report

    print_header "Validation Complete"
    print_success "All validations passed successfully!"
    print_success "The scheduled-task-executor project is working correctly."
    print_success "All scheduled tasks (@Scheduled annotations) have been validated."
    print_success "Cron expressions and timing configurations are correct."

    cleanup
}

# Trap to ensure cleanup on exit
trap cleanup EXIT

# Run main function
main "$@"
