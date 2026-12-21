#!/usr/bin/env bash
set -e
if [ -x "./gradlew" ]; then
  ./gradlew build
else
  gradle wrapper --gradle-version 8.10
  ./gradlew build
fi
echo ""
echo "Built mod JAR is in build/libs/hostiletame-1.0.0.jar"
