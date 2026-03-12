export APP_NAME=crm-api
export APP_VERSION=1.0.0
export APP_PORT=11001
export NAME_SPACE=dev
curl -X POST "http://YOUR_DEVOPS_HOST:8080/app/deploy/jar?app=${APP_NAME}&port=${APP_PORT}&space=${NAME_SPACE}&version=${APP_VERSION}" -H "accept: */*" -H "Content-Type: multipart/form-data" -F "file=@/tmp/${APP_NAME}-exec.jar;type=application/java-archive"
