# Check if Docker is running
if (!(docker info)) {
    Write-Error "Docker is not running! Please start Docker Desktop first."
    exit 1
}

Write-Host "Starting Database and Queue via Docker..."
docker-compose up -d

Write-Host "Waiting 10 seconds for services to initialize..."
Start-Sleep -Seconds 10

$env:JAVA_HOME = 'C:\Program Files\Java\jdk-23'
Write-Host "Starting Application with JAVA_HOME=$env:JAVA_HOME"

mvn spring-boot:run
