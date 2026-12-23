#!/usr/bin/env bash
# Run a Java demo of the lab without the IDE:
#   ./run-java.sh NPlusOneDemo
#   ./run-java.sh BatchInsertDemo
set -euo pipefail
case "${1:-}" in
  NPlusOneDemo)    class=com.conduct.interview._12_db.sql.performance._03_n_plus_1.NPlusOneDemo ;;
  BatchInsertDemo) class=com.conduct.interview._12_db.sql.performance._08_batch_writes.BatchInsertDemo ;;
  *) echo "usage: ./run-java.sh NPlusOneDemo | BatchInsertDemo"; exit 1 ;;
esac
project="$(cd "$(dirname "$0")" && git rev-parse --show-toplevel)"
init="$(mktemp --suffix=.gradle)"
trap 'rm -f "$init"' EXIT
echo 'allprojects { tasks.register("printCp") { doLast { println(project.sourceSets.main.runtimeClasspath.asPath) } } }' > "$init"
cd "$project"
./gradlew -q compileJava
cp="$(./gradlew -q -I "$init" :printCp | tail -1)"
java -cp "$cp" "$class"
