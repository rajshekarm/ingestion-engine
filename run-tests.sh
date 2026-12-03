#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p lib out
jar=lib/disruptor-4.0.0.jar
if [[ ! -f "$jar" ]]; then
  curl -fsSL https://repo.maven.apache.org/maven2/com/lmax/disruptor/4.0.0/disruptor-4.0.0.jar -o "$jar"
fi
java -m jdk.compiler/com.sun.tools.javac.Main -cp "$jar" -d out $(find src -name '*.java')
java -cp "out:$jar" oms.ingestion.IngestionTest
