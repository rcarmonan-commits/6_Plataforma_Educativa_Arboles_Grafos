# Imagen para ejecutar la Plataforma Educativa con Docker.
#
#   docker build -t plataforma-educativa .
#   docker run -it --rm plataforma-educativa
#
# -it es necesario porque la aplicacion es un menu interactivo de consola.

# Etapa 1: compilar y ejecutar las pruebas
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package

# Etapa 2: solo el JRE y el jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/plataforma-educativa.jar app.jar
ENV LANG=C.UTF-8
ENTRYPOINT ["java", "-Xmx256m", "-Dstdout.encoding=UTF-8", "-Dstdin.encoding=UTF-8", "-jar", "app.jar"]
