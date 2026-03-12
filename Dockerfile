FROM openjdk:8-jdk-alpine
COPY target/k8s-docker-devops-exec.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
