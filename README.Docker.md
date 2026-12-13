# Spring Boot CI/CD Pipeline with Jenkins, Docker & Docker Hub

A fully automated CI/CD pipeline for deploying a Spring Boot application using Jenkins, Docker, Docker Hub, and an Ubuntu virtual machine.

The pipeline automates the complete deployment process, from checking out source code from GitHub to deploying the latest Docker image on the Ubuntu host.

I built this project to expand my knowledge and gain hands-on experience with Docker, Jenkins, and CI/CD automation. I hope this project will be helpful to others who are also learning about DevOps and looking to gain practical experience with CI/CD pipelines.


## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Architecture](#2-architecture)
3. [Prerequisites](#3-prerequisites)
4. [Create an Ubuntu VM](#4-create-an-ubuntu-vm)
5. [Install Docker](#5-install-docker)
6. [Set Up Jenkins Using Docker Compose](#6-set-up-jenkins-using-docker-compose)
7. [Configure Jenkins](#7-configure-jenkins)
8. [Configure Jenkins Backup](#8-configure-jenkins-backup)
9. [Create a Docker Network](#9-create-a-docker-network)
10. [Set Up MariaDB](#10-set-up-mariadb)
11. [Configure GitHub Credentials](#11-configure-github-credentials)
12. [Configure Docker Access Inside Jenkins](#12-configure-docker-access-inside-jenkins)
13. [Configure Docker Hub Credentials](#13-configure-docker-hub-credentials)
14. [Create the Jenkinsfile](#14-create-the-jenkinsfile)
15. [Run the Pipeline](#15-run-the-pipeline)
16. [Verify the Deployment](#16-verify-the-deployment)

---

## 1. Project Overview

This project implements a fully automated CI/CD pipeline for a Spring Boot application.

Whenever the Jenkins pipeline is triggered, it automatically:

1. Pulls source code from GitHub.
2. Builds the Spring Boot application using Maven.
3. Runs automated tests.
4. Builds a Docker image.
5. Pushes the image to Docker Hub.
6. Stops and removes the old application container.
7. Deploys the new container on the same Ubuntu host.

The objective is to automate application deployment without manually building JAR files, creating Docker images, or starting containers.

## 2. Architecture

The deployment uses a single Ubuntu VM to host Jenkins, MariaDB, and the Spring Boot application.

![mermaid-diagram.png](docker%20compose%20files/mermaid-diagram.png)

### Components

| Component | Purpose |
|---|---|
| Ubuntu Server | Hosts the entire deployment environment |
| Docker | Containerization platform |
| Docker Compose | Manages Jenkins and database containers |
| Jenkins | CI/CD automation |
| GitHub | Source code repository |
| Maven | Builds and tests the Spring Boot application |
| Docker Hub | Stores Docker images |
| MariaDB | Application database |
| Docker Network | Enables communication between containers |

### CI/CD Workflow

```text
             GitHub Repository
                    |
                    v
             Jenkins Pipeline
                    |
                    v
             Checkout Source
                    |
                    v
              Maven Build
                    |
                    v
              Run Tests
                    |
                    v
             Build Docker Image
                    |
                    v
             Push to Docker Hub
                    |
                    v
          Ubuntu Deployment Host
                    |
                    v
          Stop Old Application
                    |
                    v
          Deploy New Container
                    |
                    v
             Spring Boot API
                    |
                    v
                 MariaDB
```

---

## 3. Prerequisites

Before starting, make sure you have:

- An Ubuntu Server VM.
- Internet connectivity on the VM.
- A GitHub account.
- A Docker Hub account.
- A Spring Boot application using Maven.
- Basic knowledge of Linux commands and Docker.

---

## 4. Create an Ubuntu VM

Create a virtual machine using VirtualBox, VMware, or another virtualization platform.

Recommended configuration:

- Operating System: Ubuntu Server
- CPU: 2 or more cores
- RAM: 2 GB or more
- Storage: 30 GB or more
- Network: Bridged Adapter (for access from your local network)

After installing Ubuntu, update the packages:

```bash
sudo apt update && sudo apt upgrade -y
```

Check the VM's IP address:

```bash
ip addr
```

---

## 5. Install Docker

Follow the official Docker documentation to install Docker Engine on Ubuntu.

Documentation:

https://docs.docker.com/engine/install/ubuntu/

After installation, verify Docker:

```bash
docker --version
```

Check Docker Compose:

```bash
docker compose version
```

Verify that Docker is running:

```bash
sudo systemctl status docker
```

---

## 6. Set Up Jenkins Using Docker Compose

Follow the official Jenkins documentation:

https://www.jenkins.io/doc/book/installing/docker/

Create a project directory:

```bash
mkdir -p ~/dockeryml
cd ~/dockeryml
```

Create a Jenkins Compose file:

```bash
vim jenkins-compose.yml
```

Configure Jenkins using Docker Compose.

The configuration should include:

- Jenkins LTS image.
- Persistent Jenkins home volume.
- Docker socket mount.
- Docker socket group access.
- Jenkins port mapping.
- Docker network configuration.

Make sure the Jenkins container uses a persistent volume for `/var/jenkins_home`.

Start Jenkins:

```bash
docker compose -f jenkins-compose.yml up -d
```

Check the container:

```bash
docker ps
```

Access Jenkins:

```text
http://YOUR-VM-IP:8080
```

---

## 7. Configure Jenkins

Open Jenkins in your browser and complete the initial setup.

1. Retrieve the initial administrator password.
2. Install the suggested plugins.
3. Create an administrator account.
4. Complete the Jenkins setup.

Retrieve the initial password if needed:

```bash
docker exec jenkins cat /var/jenkins_home/secrets/initialAdminPassword
```

### Install the ThinBackup Plugin

1. Navigate to **Manage Jenkins**.
2. Open **Plugins**.
3. Search for `ThinBackup`.
4. Install the plugin.

---

## 8. Configure Jenkins Backup

It is important to back up Jenkins configuration, credentials, jobs, and other important data.

First, inspect the Jenkins container mounts:

```bash
docker inspect jenkins --format '{{json .Mounts}}' | python3 -m json.tool
```

Identify the location of the persistent Jenkins volume.

Next:

1. Navigate to **Manage Jenkins → System**.
2. Find the ThinBackup configuration.
3. Configure the backup directory.

Example:

```text
/var/jenkins_home/thinbackup
```

4. Configure a backup schedule according to your requirements.
5. Save the configuration.

**Important:** Make sure the backup directory is persistent and that backups are copied to storage outside the Jenkins container or VM. A backup stored only on the same VM will not protect against VM failure.

---

## 9. Create a Docker Network

Create a dedicated Docker network for communication between Jenkins, MariaDB, and the application.

```bash
docker network create app-network
```

Verify the network:

```bash
docker network ls
```

Connect Jenkins to the network:

```bash
docker network connect app-network jenkins
```

Verify the network configuration:

```bash
docker network inspect app-network
```

**Note:** If the network is already configured in your Jenkins Compose file, you do not need to connect it manually.

---

## 10. Set Up MariaDB

Use Docker Compose to deploy MariaDB.

Docker Hub image reference:

https://hub.docker.com/r/linuxserver/mariadb

Create a separate Compose file for the database.

Make sure the MariaDB service is attached to the shared Docker network:

```yaml
services:
  mariadb:
    networks:
      - app-network

networks:
  app-network:
    external: true
```

Configure the required database environment variables, credentials, persistent storage, and port settings according to the MariaDB image documentation.

Start the database:

```bash
docker compose -f mariadb-compose.yml up -d
```

Check the container:

```bash
docker ps
```

### Access the MariaDB Container

```bash
docker exec -it mariadb bash
```

Check the database connection and verify that the database is accessible.

**Important:** The Spring Boot application's database URL should use the MariaDB container's network name or alias, rather than `localhost`.

Example:

```properties
spring.datasource.url=jdbc:mariadb://mariadb:3306/searchapp_db
```

Both the application and MariaDB containers must be connected to `app-network`.

---

## 11. Configure GitHub Credentials

Jenkins needs access to the GitHub repository to check out the source code.

### Step 1 — Prepare GitHub Credentials

On GitHub:

1. Open **Settings**.
2. Navigate to **Developer settings**.
3. Select **Personal access tokens → Fine-grained tokens**.
4. Generate a new token.
5. Give the token access to the required repository.
6. Grant the following permission:

   - Contents: Read-only

7. Generate and copy the token.

### Step 2 — Add GitHub Credentials to Jenkins

In Jenkins:

1. Navigate to **Manage Jenkins**.
2. Open **Credentials**.
3. Select **System → Global credentials**.
4. Click **Add Credentials**.
5. Select the appropriate credential type.
6. Add your GitHub username and token.
7. Save the credentials.

Use the corresponding credentials ID in your Jenkinsfile.

---

## 12. Configure Docker Access Inside Jenkins

Jenkins needs Docker CLI access to build images, push them to Docker Hub, and deploy containers.

### Step 1 — Mount the Docker Socket

Edit your `jenkins-compose.yml` file.

Add the following volume:

```yaml
volumes:
  - jenkins_home:/var/jenkins_home
  - /var/run/docker.sock:/var/run/docker.sock
```

### Step 2 — Install Docker CLI

For an initial test, access the Jenkins container:

```bash
docker exec -u root -it jenkins bash
```

Install Docker CLI:

```bash
apt-get update
apt-get install -y docker.io
```

Verify:

```bash
docker --version
```

**Important:** Installing Docker CLI manually inside a running container is temporary. For a permanent setup, create a custom Jenkins Docker image that installs Docker CLI during image building.

### Step 3 — Configure Docker Socket Permissions

Run this command on the Ubuntu host:

```bash
stat -c '%g' /var/run/docker.sock
```

Example output:

```text
983
```

Add the returned group ID to the Jenkins service in `jenkins-compose.yml`:

```yaml
group_add:
  - "983"
```

Replace `983` with the actual group ID returned by your VM.

Recreate Jenkins:

```bash
DOCKER_GID=$(stat -c '%g' /var/run/docker.sock) \
docker compose -f jenkins-compose.yml up -d --build --force-recreate
```

Verify Docker access:

```bash
docker exec jenkins docker ps
```

If successful, Jenkins can communicate with the Docker Engine on the Ubuntu host.

**Security note:** Access to the Docker socket effectively grants extensive control over the host. Only trusted Jenkins jobs and administrators should have this access.

---

## 13. Configure Docker Hub Credentials

Jenkins needs Docker Hub credentials to push the generated Docker images.

### Step 1 — Create a Docker Hub Access Token

1. Sign in to Docker Hub.
2. Navigate to **Account Settings → Personal access tokens**.
3. Click **Generate new token**.
4. Set the token name to:

   `jenkins-ci-cd`

5. Select **Read & Write** permissions.
6. Generate and copy the token.

Never commit this token to your GitHub repository or expose it in Jenkins logs.

### Step 2 — Add Credentials to Jenkins

In Jenkins:

1. Open **Manage Jenkins**.
2. Navigate to **Credentials**.
3. Select **System → Global credentials (unrestricted)**.
4. Click **Add Credentials**.
5. Select **Username with password**.
6. Enter your Docker Hub username.
7. Use the Docker Hub access token as the password.
8. Set the credentials ID:

```text
dockerhub-credentials
```

9. Save the credentials.

Your Jenkinsfile can now reference this credential ID when authenticating with Docker Hub.

---

## 14. Create the Jenkinsfile

Create a file named `Jenkinsfile` in the root directory of your Spring Boot project.

The Jenkinsfile defines the CI/CD stages, including:

1. Checkout
2. Environment Check
3. Build and Test
4. Archive JAR
5. Build Docker Image
6. Push to Docker Hub
7. Deploy
8. Verify

The pipeline should use Jenkins credentials for GitHub and Docker Hub authentication.

It should also use a securely configured environment file for database connection settings.

### Docker Deployment Configuration

The application container should use the shared network and expose the application on the Ubuntu host.

Example configuration:

```bash
docker run -d \
    --name search-api \
    --restart unless-stopped \
    --network app-network \
    --env-file "$ENV_FILE" \
    -p 8081:8080 \
    akashd13/search-api:latest
```

Here:

- `8081` is the Ubuntu host port.
- `8080` is the Spring Boot container port.
- `app-network` allows communication with MariaDB.

---

## 15. Run the Pipeline

After configuring Jenkins:

1. Open your Jenkins dashboard.
2. Create a new Pipeline job.
3. Configure the GitHub repository.
4. Select the correct branch.
5. Configure the Jenkinsfile location.
6. Save the job.
7. Click **Build Now**.

Monitor the pipeline through **Console Output**.

The pipeline should automatically build, test, publish, and deploy the application.

---

## 16. Verify the Deployment

### Check Running Containers

```bash
docker ps
```

### Check Docker Network

```bash
docker network inspect app-network
```

You should see the application and MariaDB containers connected to the network. Jenkins should also be connected if your verification stage uses container DNS.

### Check Application Logs

```bash
docker logs --tail 100 search-api
```

Follow logs in real time:

```bash
docker logs -f search-api
```

### Access the Application

If Spring Boot runs on port `8080` inside the container and is mapped to host port `8081`:

```text
http://YOUR-VM-IP:8081
```

### Access Swagger UI

If Springdoc OpenAPI is configured:

```text
http://YOUR-VM-IP:8081/swagger-ui/index.html
```

### Verify Database Connectivity

Check the application logs for successful database initialization and connection messages.

---

## Useful Docker Commands

| Command | Description |
|---|---|
| `docker ps` | List running containers |
| `docker ps -a` | List all containers |
| `docker images` | List Docker images |
| `docker network ls` | List Docker networks |
| `docker network inspect app-network` | Inspect network configuration |
| `docker logs -f search-api` | Follow application logs |
| `docker inspect jenkins` | Inspect Jenkins container |
| `docker exec -it search-api bash` | Access application container |
| `docker restart search-api` | Restart application container |
| `docker system df` | Check Docker disk usage |

---

## Important Notes

- Keep Jenkins data in a persistent Docker volume.
- Back up Jenkins configuration regularly.
- Never store GitHub or Docker Hub tokens directly in your Jenkinsfile.
- Keep MariaDB data in a persistent volume.
- Ensure Jenkins, MariaDB, and the application use the correct Docker network.
- Ensure host and container port mappings are correct.
- Use health checks to verify application availability after deployment.
- Remember that access to `/var/run/docker.sock` gives Jenkins significant privileges over the Ubuntu host.
- Avoid deleting database volumes when updating or redeploying the application.

## Official Documentation

- [Docker Engine Installation on Ubuntu](https://docs.docker.com/engine/install/ubuntu/)
- [Jenkins Installation Using Docker](https://www.jenkins.io/doc/book/installing/docker/)
- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Docker Hub](https://hub.docker.com/)
- [MariaDB Docker Image](https://hub.docker.com/r/linuxserver/mariadb)
- [GitHub Personal Access Tokens](https://github.com/settings/personal-access-tokens)
- [Jenkins ThinBackup Plugin](https://plugins.jenkins.io/thinBackup/)
- [Springdoc OpenAPI](https://springdoc.org/)

---

**Project Goal:** Achieve a fully automated CI/CD workflow using Jenkins and Docker, allowing application updates to be deployed to the Ubuntu VM without manually building or deploying the application.