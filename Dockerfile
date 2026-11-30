FROM tomcat:10.1-jdk17
RUN rm -rf /usr/local/tomcat/webapps/*
COPY out/artifacts/BonuApp_war_exploded /usr/local/tomcat/webapps/ROOT
EXPOSE 8081
CMD ["catalina.sh", "run"]