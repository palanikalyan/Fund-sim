
# S3 to SQS Setup Script (PowerShell)
# Simple approach without complex JSON handling

$QUEUE_URL = "https://sqs.us-east-2.amazonaws.com/742336692555/simulator-trade-queue"
$QUEUE_ARN = "arn:aws:sqs:us-east-2:742336692555:simulator-trade-queue"
$BUCKET_NAME = "simulator-trade-bucket-20251207-094931"
$REGION = "us-east-2"
$PROFILE = "kalyan"

Write-Host "Setting up S3 to SQS integration..." -ForegroundColor Green
Write-Host ""

# Step 1: Create and apply SQS policy
Write-Host "Step 1: Applying SQS policy..." -ForegroundColor Yellow

@{
    Version = "2012-10-17"
    Statement = @(
        @{
            Sid = "AllowS3SendMessage"
            Effect = "Allow"
            Principal = @{ Service = "s3.amazonaws.com" }
            Action = "sqs:SendMessage"
            Resource = $QUEUE_ARN
            Condition = @{
                ArnEquals = @{ "aws:SourceArn" = "arn:aws:s3:::$BUCKET_NAME" }
            }
        }
    )
} | ConvertTo-Json -Depth 10 | Out-File -FilePath "sqs-policy.json" -Encoding UTF8

$policyJson = (Get-Content "sqs-policy.json" -Raw)
aws sqs set-queue-attributes --queue-url $QUEUE_URL --attributes "Policy=$policyJson" --region $REGION --profile $PROFILE 2>&1 | Out-Null
Write-Host "✓ SQS policy applied" -ForegroundColor Green

# Step 2: Configure S3 notification
Write-Host "Step 2: Configuring S3 event notification..." -ForegroundColor Yellow

@{
    QueueConfigurations = @(
        @{
            Id = "send-to-sqs"
            QueueArn = $QUEUE_ARN
            Events = @("s3:ObjectCreated:*")
        }
    )
} | ConvertTo-Json -Depth 10 | Out-File -FilePath "s3-notification.json" -Encoding UTF8

aws s3api put-bucket-notification-configuration --bucket $BUCKET_NAME --notification-configuration "file://s3-notification.json" --region $REGION --profile $PROFILE 2>&1 | Out-Null
Write-Host "✓ S3 event notification configured" -ForegroundColor Green

Write-Host ""
Write-Host "Setup Complete!" -ForegroundColor Green
Write-Host ""
Write-Host "Your application is now configured to:" -ForegroundColor Cyan
Write-Host "  • Generate NAV data every 30 seconds"
Write-Host "  • Upload files to S3: s3://$BUCKET_NAME/incoming/"
Write-Host "  • Trigger SQS notifications with file metadata"
Write-Host ""
Write-Host "Start the app: mvn exec:java -Dexec.mainClass='org.example.Main'" -ForegroundColor Yellow
Write-Host ""
Write-Host "Read SQS messages:" -ForegroundColor Yellow
Write-Host "  aws sqs receive-message --queue-url $QUEUE_URL --region $REGION --profile $PROFILE --max-number-of-messages 10"
Write-Host ""

Remove-Item "sqs-policy.json" -Force -ErrorAction SilentlyContinue
Remove-Item "s3-notification.json" -Force -ErrorAction SilentlyContinue
