#!/usr/bin/env bash
# Compile the Java projects into build/<project>/ with a current JDK.
# twitter_friend_feed is left out: it needs Eclipse RCP.
set -euo pipefail
cd "$(dirname "$0")"

jars() { ls "$@" 2>/dev/null | tr '\n' ':'; }

compile() {
  local name=$1 cp=$2; shift 2
  local out=build/$name
  rm -rf "$out"; mkdir -p "$out"
  echo "== $name"
  javac -nowarn -encoding ISO-8859-1 -cp "$cp" -d "$out" "$@"
}

compile assn2_rcat_rcatd "" assn2_rcat_rcatd/src/*.java
compile assn3_rcatd_advanced "$(jars assn3_rcatd_advanced/*.jar)" assn3_rcatd_advanced/src/*.java
cp assn3_rcatd_advanced/src/log4j.properties build/assn3_rcatd_advanced/
compile dnsjava_test "$(jars dnsjava_test/*.jar)" dnsjava_test/src/*.java
compile EmailServer "$(jars EmailServer/*.jar)" EmailServer/src/*.java
cp EmailServer/src/log4j.properties build/EmailServer/
compile EmailClient "$(jars EmailClient/dist/lib/*.jar)" EmailClient/src/emailClient/*.java
cp -R EmailClient/src/emailClient/resources build/EmailClient/emailClient/
cp -R EmailClient/src/META-INF EmailClient/src/emailClient/log4j.properties build/EmailClient/
compile echo_server "" echo_server/src/*.java
compile social_aggregator "$(jars social_aggregator/*.jar)" social_aggregator/src/*.java
cp social_aggregator/src/*.png build/social_aggregator/

echo "Done. Classes are in build/."
