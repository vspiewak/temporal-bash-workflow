# Temporal Bash Workflow

Simple Temporal Bash Workflow running a specified command

## Install 

    brew install temporal

# Start temporal server

    temporal server start-dev

    # or with persisted db
    temporal server start-dev --db-filename temporal.db

# Launch a Worker

    ./mvnw clean compile exec:java -Dexec.mainClass="com.github.vspiewak.temporal.BashWorker"

# Launch a workflow

    temporal workflow start \
    --task-queue bash-task-queue \
    --type BashWorkflow \
    --workflow-id my-first-workflow \
    --input '"echo 1; echo 2"'

