#!/bin/bash
# Builds a double-clickable DinoGame.jar
cd "$(dirname "$0")"
mkdir -p out && javac -d out *.java && jar cfm DinoGame.jar manifest.txt -C out . && echo "Built DinoGame.jar  ->  run: java -jar DinoGame.jar"
