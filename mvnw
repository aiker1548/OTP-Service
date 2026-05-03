#!/bin/sh
# Maven Wrapper Script for Unix-like systems

MAVEN_VERSION="3.9.6"
MAVEN_HOME=".mvn/wrapper"
MAVEN_JAR="$MAVEN_HOME/apache-maven-$MAVEN_VERSION/bin/mvn"

if [ ! -f "$MAVEN_JAR" ]; then
    mkdir -p "$MAVEN_HOME"
    cd "$MAVEN_HOME"
    curl -fsSL "https://archive.apache.org/dist/maven/maven-3/$MAVEN_VERSION/binaries/apache-maven-$MAVEN_VERSION-bin.zip" -o maven.zip
    unzip -q maven.zip
    rm maven.zip
    cd ../..
fi

exec "$MAVEN_JAR" "$@"
