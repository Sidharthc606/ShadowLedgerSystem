AWS Deployment Documentation
Deployed Service

Event Service

Deployment Goal

Demonstrate the ability to deploy a Spring Boot microservice to AWS using Docker without complex infrastructure.

AWS Components Used

EC2 (Amazon Linux 2)

Docker

Amazon ECR

Security Group with port 8080 open

Build Docker Image
docker build -t event-service .

Create ECR Repository
aws ecr create-repository --repository-name event-service

Authenticate Docker to ECR
aws ecr get-login-password --region ap-south-1 | docker login --username AWS --password-stdin <account-id>.dkr.ecr.ap-south-1.amazonaws.com

Tag and Push Docker Image
docker tag event-service:latest <ecr-uri>:latest
docker push <ecr-uri>:latest

Launch EC2 Instance

Instance type: t2.micro
Operating System: Amazon Linux 2

Security group configuration:

Allow inbound TCP traffic on port 8080 from your IP address

Install Docker on EC2
sudo yum install docker -y
sudo service docker start
sudo usermod -a -G docker ec2-user

Run the Container
docker run -d -p 8080:8080 \
-e SPRING_PROFILES_ACTIVE=prod \
-e KAFKA_BOOTSTRAP_SERVERS=<kafka-ip>:9092 \
<ecr-uri>:latest

Verify Deployment
curl http://<public-ip>:8080/actuator/health


Expected output:

{"status":"UP"}