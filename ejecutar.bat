@echo off
chcp 65001 > nul
echo =====================================================================
echo   UAI GLOBAL - Iniciando servidor Spring Boot (Java 21 + UTF-8)
echo =====================================================================
set "MAVEN_OPTS=-Dfile.encoding=UTF-8"
call mvnw.cmd spring-boot:run -Dspring-boot.run.jvmArguments="-Dfile.encoding=UTF-8"
pause
