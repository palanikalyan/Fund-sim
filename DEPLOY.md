# Deploy Mutual Fund NAV Simulator to AWS S3

## Prerequisites
1. AWS CLI installed and configured
2. S3 bucket with static website hosting enabled

## Deployment Steps

### 1. Create S3 Bucket (if not exists)
```bash
aws s3 mb s3://fund-nav-simulator --region us-east-1
```

### 2. Enable Static Website Hosting
```bash
aws s3 website s3://fund-nav-simulator --index-document index.html --error-document error.html
```

### 3. Update Bucket Policy for Public Access
```bash
aws s3api put-bucket-policy --bucket fund-nav-simulator --policy file://bucket-policy.json
```

### 4. Build the Project
```bash
mvn clean compile
```

### 5. Deploy Static Files to S3
```bash
aws s3 sync ./src/main/resources/ s3://fund-nav-simulator/ --delete
```

### 6. Deploy JAR for Backend (Alternative: Use EC2/Lambda)
For the WebSocket server, you'll need:
- EC2 instance or
- AWS Lambda with API Gateway (for REST API alternative)
- ECS/Fargate container

## Access the Application
- Static files: `http://fund-nav-simulator.s3-website-us-east-1.amazonaws.com`
- Update WebSocket URL in client.html to point to your backend server

## Files Included
- `client.html` - Main web interface
- `nav-data.json` - Fund data
- `deploy.ps1` - PowerShell deployment script
- `bucket-policy.json` - S3 bucket policy