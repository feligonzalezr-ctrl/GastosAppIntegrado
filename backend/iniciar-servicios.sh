#!/usr/bin/env bash
# Levanta usuarios-service (8081) y gastos-service (8082). Requiere JDK 17+ y Maven.
cd "$(dirname "$0")"
(cd usuarios-service && mvn spring-boot:run) &
sleep 15
(cd gastos-service && mvn spring-boot:run) &
wait
