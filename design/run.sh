#!/usr/bin/env bash
# Usage: ./run.sh            -> compile + run ALL demos
#        ./run.sh com.sd.hld.algo.ConsistentHashing   -> run one demo
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac -d out $(find src/main/java -name '*.java')
if [ -n "$1" ]; then java -cp out "$1"; else java -cp out com.sd.AllDemos; fi
