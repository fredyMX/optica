from amazoncorretto:11-alpine-jdk

copy target/optiva-1.0.0.jar /api-v1.jar

ENTRYPOINT [ "java", "-jar", "/api-v1.jar" ]