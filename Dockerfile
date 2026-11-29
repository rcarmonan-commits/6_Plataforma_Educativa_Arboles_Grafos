# Imagen para ejecutar la Plataforma Educativa con Docker.
#
#   docker build -t plataforma-educativa .
#   docker run -it --rm plataforma-educativa
#
# -it es necesario porque la aplicacion es un menu interactivo de consola.

# Se construye y se ejecuta con Java 17, la version minima que pide el proyecto:
# si funciona aqui, funciona en cualquier version posterior.

# Etapa 1: compilar y ejecutar las pruebas
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY .mvn ./.mvn
COPY src ./src
RUN mvn -q -B package

# Etapa 2: solo el JRE y el jar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/plataforma-educativa.jar app.jar
ENV LANG=C.UTF-8
# Memoria minima medida (ver run.ps1): 64 MB de heap, recolector simple y compilacion rapida.
# stdout.encoding existe desde Java 19; Java 17 usa sun.stdout.encoding: se pasan las dos.
ENTRYPOINT ["java", "-Xmx64m", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-Dstdout.encoding=UTF-8", "-Dstdin.encoding=UTF-8", "-Dsun.stdout.encoding=UTF-8", "-jar", "app.jar"]
