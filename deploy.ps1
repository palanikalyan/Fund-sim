# PowerShell deployment script for Fund Simulator to AWS S3
param(
    [Parameter(Mandatory=$true)]
    [string]$BucketName,
    
    [Parameter(Mandatory=$false)]
    [string]$Region = "us-east-1"
)

Write-Host "🚀 Deploying Mutual Fund NAV Simulator to AWS S3..." -ForegroundColor Green

# Check if AWS CLI is installed
try {
    aws --version | Out-Null
    Write-Host "✓ AWS CLI is available" -ForegroundColor Green
} catch {
    Write-Host "❌ AWS CLI not found. Please install AWS CLI first." -ForegroundColor Red
    exit 1
}

# Check AWS credentials with girue profile
try {
    aws sts get-caller-identity --profile girue | Out-Null
    Write-Host "✓ AWS credentials configured (profile: girue)" -ForegroundColor Green
} catch {
    Write-Host "❌ AWS credentials not configured for girue profile. Run 'aws configure --profile girue' first." -ForegroundColor Red
    exit 1
}

# Create S3 bucket if it doesn't exist
Write-Host "📦 Creating S3 bucket: $BucketName" -ForegroundColor Yellow
try {
    aws s3 mb s3://$BucketName --region $Region --profile girue
    Write-Host "✓ S3 bucket created successfully" -ForegroundColor Green
} catch {
    Write-Host "⚠️ Bucket may already exist or error occurred" -ForegroundColor Yellow
}

# Enable static website hosting
Write-Host "🌐 Enabling static website hosting..." -ForegroundColor Yellow
aws s3 website s3://$BucketName --index-document client.html --profile girue

# Set bucket policy for public access
Write-Host "🔒 Setting bucket policy..." -ForegroundColor Yellow
$bucketPolicy = @"
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "PublicReadGetObject",
            "Effect": "Allow",
            "Principal": "*",
            "Action": "s3:GetObject",
            "Resource": "arn:aws:s3:::$BucketName/*"
        }
    ]
}
"@
$bucketPolicy | Out-File -FilePath "temp-policy.json" -Encoding UTF8
aws s3api put-bucket-policy --bucket $BucketName --policy file://temp-policy.json --profile girue
Remove-Item "temp-policy.json"

# Build the project
Write-Host "🔨 Building project..." -ForegroundColor Yellow
mvn clean compile

# Upload files to S3
Write-Host "⬆️ Uploading files to S3..." -ForegroundColor Yellow
aws s3 sync ./src/main/resources/ s3://$BucketName/ --delete --exclude "*.java" --profile girue

Write-Host "🎉 Deployment completed!" -ForegroundColor Green
Write-Host "🌐 Website URL: http://$BucketName.s3-website-$Region.amazonaws.com" -ForegroundColor Cyan
Write-Host "📝 Note: Update WebSocket URL in client.html to point to your backend server" -ForegroundColor Yellow