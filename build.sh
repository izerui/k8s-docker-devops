mvn clean package -DskipTests=true -B -e -U
docker build -f Dockerfile -t devops .
docker tag devops harbor.yj2025.com/platform/devops:1.0.1
docker push harbor.yj2025.com/platform/devops:1.0.1
