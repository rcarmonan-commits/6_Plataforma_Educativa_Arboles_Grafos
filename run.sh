#!/bin/sh
# Compila y ejecuta la Plataforma Educativa en Linux, macOS o Git Bash, sin Docker.
#
# Uso:   ./run.sh            (compila solo si hace falta y abre el menu)
#        ./run.sh --pruebas  (ejecuta antes las pruebas JUnit)
#
# Requisito: JDK 17 o posterior. Maven NO hace falta: lo descarga mvnw.
set -e
cd "$(dirname "$0")"

version_de() {
  "$1" -version 2>&1 | head -1 | sed -E 's/.*version "([0-9]+)(\.([0-9]+))?.*/\1 \3/' | {
    read mayor menor
    if [ "$mayor" = "1" ]; then echo "${menor:-0}"; else echo "${mayor:-0}"; fi
  }
}

JAVA_BIN=""
for candidato in "${JAVA_HOME:+$JAVA_HOME/bin/java}" "$(command -v java 2>/dev/null)"; do
  if [ -n "$candidato" ] && [ -x "$candidato" ] && [ "$(version_de "$candidato")" -ge 17 ] 2>/dev/null; then
    JAVA_BIN="$candidato"
    break
  fi
done

if [ -z "$JAVA_BIN" ]; then
  echo "No se encontro un JDK 17 o posterior."
  echo "  Ubuntu/Debian: sudo apt install openjdk-21-jdk"
  echo "  macOS:         brew install openjdk@21"
  exit 1
fi
export JAVA_HOME="$(cd "$(dirname "$JAVA_BIN")/.." && pwd)"
echo "JDK: $JAVA_HOME (version $(version_de "$JAVA_BIN"))"

JAR=target/plataforma-educativa.jar
# Solo se compila si hace falta: si ningun archivo de src/ ni el pom es mas nuevo que el jar.
if [ "$1" = "--pruebas" ]; then
  shift
  sh ./mvnw -q package
elif [ ! -f "$JAR" ] || [ -n "$(find src pom.xml -newer "$JAR" -type f 2>/dev/null | head -1)" ]; then
  sh ./mvnw -q package -DskipTests
else
  echo "El programa ya esta compilado y al dia: se abre sin recompilar."
fi

# Memoria minima medida (ver run.ps1): 64 MB de heap, recolector simple y compilacion rapida.
# stdout.encoding existe desde Java 19; Java 17 usa sun.stdout.encoding: se pasan las dos.
exec "$JAVA_BIN" -Xmx64m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 \
  -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -Dstdin.encoding=UTF-8 \
  -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -jar "$JAR" "$@"
