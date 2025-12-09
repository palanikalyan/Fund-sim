# Backend Deployment Guide for Fund Simulator WebSocket Server

## Overview
This guide covers deploying the WebSocket backend server to AWS for production use.

## Option 1: AWS EC2 Deployment

### 1. Create EC2 Instance
```bash
# Launch Amazon Linux 2 instance
aws ec2 run-instances \
    --image-id ami-0c02fb55956c7d316 \
    --count 1 \
    --instance-type t3.micro \
    --key-name your-key-pair \
    --security-groups fund-simulator-sg
```

### 2. Setup Security Group
```bash
# Create security group
aws ec2 create-security-group \
    --group-name fund-simulator-sg \
    --description "Security group for Fund Simulator WebSocket server"

# Allow WebSocket traffic
aws ec2 authorize-security-group-ingress \
    --group-name fund-simulator-sg \
    --protocol tcp \
    --port 8080 \
    --cidr 0.0.0.0/0
```

### 3. Server Setup Commands
```bash
# Install Java 17+ on EC2
sudo yum update -y
sudo yum install -y java-17-amazon-corretto maven

# Upload and run the application
scp -i your-key.pem fund-simulator.jar ec2-user@your-instance:/home/ec2-user/
ssh -i your-key.pem ec2-user@your-instance
nohup java -jar fund-simulator.jar > app.log 2>&1 &
```

## Option 2: AWS ECS with Fargate

### 1. Create Dockerfile
```dockerfile
FROM openjdk:17-jre-slim
COPY target/fund-simulator-1.0.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
```

### 2. Build and Push to ECR
```bash
# Create ECR repository
aws ecr create-repository --repository-name fund-simulator

# Build and push Docker image
docker build -t fund-simulator .
docker tag fund-simulator:latest $AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/fund-simulator:latest
docker push $AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/fund-simulator:latest
```

## Option 3: AWS Lambda (Alternative)
For serverless deployment, consider using AWS API Gateway with WebSocket support and Lambda functions.

## Production Configuration

### Environment Variables
```bash
export WEBSOCKET_PORT=8080
export NAV_UPDATE_INTERVAL=3000
export LOG_LEVEL=INFO
```

### Client Configuration Update
Update the WebSocket URL in client.html:
```javascript
// Replace localhost with your production server
const ws = new WebSocket('ws://your-ec2-instance:8080/funds');
```

## Cost Considerations
- EC2 t3.micro: ~$8-10/month
- ECS Fargate: ~$15-20/month
- Lambda + API Gateway: Pay-per-use, typically $1-5/month for low traffic

## Monitoring
- CloudWatch for logs and metrics
- Health check endpoint recommendation
- Auto-scaling based on WebSocket connections