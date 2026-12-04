#!/usr/bin/env bash
# Runs every Java file's self-tests (needs Java 17+). Usage: bash run_all_java_tests.sh
set -e
for d in 23_DSA_Solved_Java 24_LLD_Solved_Java 25_Design_Patterns_Java 26_Concurrency_Java 27_Java_DataStructures_Advanced; do
  for f in "$d"/*.java; do
    echo ">> $f"; (cd "$d" && java -ea "$(basename "$f")")
  done
done
echo "ALL JAVA TESTS PASSED"
