# Remote Command Execution Service

A Spring Boot service that executes shell commands on remote executors using Docker containers.

## Architecture

The service accepts shell commands via REST API and executes them inside Docker containers. It supports two executor modes:
- **Local** — Docker Desktop on your machine
- **EC2** — Remote AWS EC2 instance via Docker API

## Features

- REST API for submitting commands and tracking execution status (QUEUED / IN_PROGRESS / FINISHED)
- Pre-warmed container pool for faster execution (no cold start)
- Threshold-based autoscaler that dynamically adjusts pool size based on demand
- AWS infrastructure provisioned via CDK

## How It Works

1. On startup, the service pre-warms a pool of N Docker containers
2. When a command is submitted, a container is immediately taken from the pool
3. The command executes inside the container
4. After execution, the container is discarded and a new one is added to the pool
5. The autoscaler monitors utilization every 5 seconds:
    - If utilization > 80% → scale up (add container)
    - If utilization < 20% → scale down (remove container)

## API

### Submit a command
```
POST /api/execute
{
    "command": "echo Hello World",
    "cpuCount": 1
}
```

### Check execution status
```
GET /api/status/{id}
```

## Configuration
```properties
executor.type=local        # local or ec2
docker.host.remote=tcp://YOUR_EC2_IP:2375
pool.size=3                # initial pool size
```

## Infrastructure (AWS CDK)

The `infrastructure/` folder contains a CDK stack that provisions:
- EC2 instance (Ubuntu, t3.micro)
- Security group with ports 22 and 2375
- Docker installed and configured via User Data

### Deploy infrastructure
```bash
cd infrastructure
cdk deploy
```

## Running Locally
```bash
./mvnw spring-boot:run
```

## Demo

### Submitting a command
![POST execute](docs/images/post-execute.png)

### Checking status - IN_PROGRESS
![IN_PROGRESS](docs/images/status-in-progress.png)

### Checking status - FINISHED
![FINISHED](docs/images/status-finished.png)

### Autoscaler scaling up under load
![Autoscaler](docs/images/autoscaler.png)

### Docker containers on EC2
![EC2 containers](docs/images/ec2-containers.png)