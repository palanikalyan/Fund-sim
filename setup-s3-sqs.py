#!/usr/bin/env python3
import json
import subprocess
import sys

# SQS Queue and S3 Bucket details
QUEUE_URL = "https://sqs.us-east-2.amazonaws.com/742336692555/simulator-trade-queue"
BUCKET_NAME = "simulator-trade-bucket-20251207-094931"
ACCOUNT_ID = "742336692555"
REGION = "us-east-2"

# SQS Policy
sqs_policy = {
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "AllowS3SendMessage",
            "Effect": "Allow",
            "Principal": {
                "Service": "s3.amazonaws.com"
            },
            "Action": "sqs:SendMessage",
            "Resource": f"arn:aws:sqs:{REGION}:{ACCOUNT_ID}:simulator-trade-queue",
            "Condition": {
                "ArnEquals": {
                    "aws:SourceArn": f"arn:aws:s3:::{BUCKET_NAME}"
                }
            }
        }
    ]
}

# S3 Notification Configuration
s3_notification = {
    "QueueConfigurations": [
        {
            "Id": "send-to-sqs",
            "QueueArn": f"arn:aws:sqs:{REGION}:{ACCOUNT_ID}:simulator-trade-queue",
            "Events": ["s3:ObjectCreated:*"]
        }
    ]
}

# Set SQS policy
print("Setting SQS policy...")
policy_str = json.dumps(sqs_policy)
cmd = [
    "aws", "sqs", "set-queue-attributes",
    "--queue-url", QUEUE_URL,
    "--attributes", f"Policy={policy_str}",
    "--region", REGION,
    "--profile", "kalyan"
]
result = subprocess.run(cmd, capture_output=True, text=True)
if result.returncode != 0:
    print(f"Error setting SQS policy: {result.stderr}")
    sys.exit(1)
print("✓ SQS policy set")

# Set S3 notification
print("Setting S3 notification...")
notification_str = json.dumps(s3_notification)
with open("s3-notification-temp.json", "w") as f:
    f.write(notification_str)

cmd = [
    "aws", "s3api", "put-bucket-notification-configuration",
    "--bucket", BUCKET_NAME,
    "--notification-configuration", f"file://s3-notification-temp.json",
    "--region", REGION,
    "--profile", "kalyan"
]
result = subprocess.run(cmd, capture_output=True, text=True)
if result.returncode != 0:
    print(f"Error setting S3 notification: {result.stderr}")
    sys.exit(1)
print("✓ S3 event notification configured")

print(f"\nSetup Complete!")
print(f"SQS Queue: {QUEUE_URL}")
print(f"S3 Bucket: {BUCKET_NAME}")
print(f"Files uploaded to S3 will now trigger SQS messages")
