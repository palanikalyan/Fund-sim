#!/bin/bash

# S3 to SQS Setup Script
# This script sets up event notifications from S3 to SQS

QUEUE_URL="https://sqs.us-east-2.amazonaws.com/742336692555/simulator-trade-queue"
QUEUE_ARN="arn:aws:sqs:us-east-2:742336692555:simulator-trade-queue"
BUCKET_NAME="simulator-trade-bucket-20251207-094931"
ACCOUNT_ID="742336692555"
REGION="us-east-2"

echo "🔧 Setting up S3 to SQS integration..."
echo "Queue: $QUEUE_URL"
echo "Bucket: $BUCKET_NAME"
echo ""

# Create SQS policy
echo "Creating SQS policy..."
cat > sqs-policy.json << EOF
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Sid": "AllowS3SendMessage",
      "Effect": "Allow",
      "Principal": {
        "Service": "s3.amazonaws.com"
      },
      "Action": "sqs:SendMessage",
      "Resource": "$QUEUE_ARN",
      "Condition": {
        "ArnEquals": {
          "aws:SourceArn": "arn:aws:s3:::$BUCKET_NAME"
        }
      }
    }
  ]
}
EOF

# Apply SQS policy
echo "Applying SQS policy..."
POLICY_JSON=$(cat sqs-policy.json | tr '\n' ' ')
aws sqs set-queue-attributes \
  --queue-url "$QUEUE_URL" \
  --attributes "Policy=$POLICY_JSON" \
  --region $REGION \
  --profile kalyan

echo "✓ SQS policy applied"
echo ""

# Create S3 notification config
echo "Creating S3 notification configuration..."
cat > s3-notification.json << EOF
{
  "QueueConfigurations": [
    {
      "Id": "send-to-sqs",
      "QueueArn": "$QUEUE_ARN",
      "Events": ["s3:ObjectCreated:*"]
    }
  ]
}
EOF

# Apply S3 notification
echo "Applying S3 event notification..."
aws s3api put-bucket-notification-configuration \
  --bucket "$BUCKET_NAME" \
  --notification-configuration file://s3-notification.json \
  --region $REGION \
  --profile kalyan

echo "✓ S3 event notification configured"
echo ""

# Verify configuration
echo "📋 Verifying S3 configuration..."
aws s3api get-bucket-notification-configuration \
  --bucket "$BUCKET_NAME" \
  --region $REGION \
  --profile kalyan

echo ""
echo "✅ Setup Complete!"
echo ""
echo "📊 Your infrastructure is now configured:"
echo "  • NAV data files uploaded to: s3://$BUCKET_NAME/incoming/"
echo "  • SQS queue receives event notifications: $QUEUE_URL"
echo "  • Messages contain S3 event metadata (key, size, ETag, etc.)"
echo ""
echo "🧪 To test:"
echo "  1. Run: mvn exec:java -Dexec.mainClass=\"org.example.Main\""
echo "  2. App will generate and upload NAV files every 30 seconds"
echo "  3. Each upload triggers SQS notification with metadata"
echo "  4. Read queue messages: aws sqs receive-message --queue-url $QUEUE_URL --region $REGION --profile kalyan"
