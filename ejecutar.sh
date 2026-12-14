#!/usr/bin/env bash
set -euo pipefail

echo "====================================================================="
echo "  UAI GLOBAL - Iniciando servidor Spring Boot (Java 21 + UTF-8)"
echo "====================================================================="

export MAVEN_OPTS="-Dfile.encoding=UTF-8"
chmod +x ./mvnw
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-Dfile.encoding=UTF-8"
