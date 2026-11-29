FROM tomcat:10.1-jdk17-temurin
LABEL maintainer="Aprendiz SENA ADSO - Proyecto BonuApp"
LABEL version="1.0"

RUN rm -rf /usr/local/tomcat/webapps/*
COPY out/artifacts/BonuApp_war_exploded /usr/local/tomcat/webapps/BonuApp

EXPOSE 8080
CMD ["catalina.sh", "run"]