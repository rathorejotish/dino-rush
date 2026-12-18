#!/bin/bash
# Compile and run the Dino game (Linux / macOS)
cd "$(dirname "$0")"
mkdir -p out
javac -d out *.java && java -cp out Main
