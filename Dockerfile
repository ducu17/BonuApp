FROM tomcat:10.1-jdk17-temurin

LABEL maintainer="Aprendiz SENA ADSO - Proyecto BonuApp"
LABEL version="1.0"

# Limpiar aplicaciones por defecto de Tomcat
RUN rm -rf /usr/local/tomcat/webapps/*

# Copiar el artefacto explotado generado en IntelliJ (Build -> Build Artifacts)
COPY out/artifacts/BonuApp_war_exploded/ /usr/local/tomcat/webapps/BonuApp/

EXPOSE 8080

CMD ["catalina.sh", "run"]