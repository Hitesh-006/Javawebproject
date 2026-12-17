#!/bin/sh
# Compiles the project and starts the Java web server on http://localhost:8080
cd "$(dirname "$0")" || exit 1
command -v javac >/dev/null 2>&1 || { echo "JDK not found. Install JDK 11 or newer."; exit 1; }
echo "Compiling..."
rm -rf out
javac -d out src/*.java src/*/*.java || exit 1
echo "Starting server..."
java -cp out Main
