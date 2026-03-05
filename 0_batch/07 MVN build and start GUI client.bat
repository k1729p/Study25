@echo off
set JAVA_HOME=C:\PROGRA~1\JAVA\JDK-25
set M2_HOME=c:\tools\apache-maven
set MAVEN_OPTS="--enable-native-access=ALL-UNNAMED"
set PROJECT=gui-client

call %M2_HOME%\bin\mvn -f ..\pom.xml --projects %PROJECT% clean install javafx:run
pause
