#!/bin/sh
# Maven Wrapper Start Script

# Resolve links
PRG="$0"
while [ -h "$PRG" ]; do
  ls=`ls -ld "$PRG"`
  link=`expr "$ls" : '.*-> \(.*\)$'`
  if expr "$link" : '/.*' > /dev/null; then
    PRG="$link"
  else
    PRG="`dirname "$PRG"`/$link"
  fi
done

# Set project dir
SAVED="`pwd`"
cd "`dirname "$PRG"`" >/dev/null
APP_HOME="`pwd -P`"
cd "$SAVED" >/dev/null

# Find Java (honor JAVA_HOME, then PATH)
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
  JAVACMD="$JAVA_HOME/bin/java"
elif [ -x "/d/jdk24/bin/java" ]; then
  JAVACMD="/d/jdk24/bin/java"
else
  JAVACMD="java"
fi

if [ ! -x "$(command -v "$JAVACMD")" ] && [ ! -f "$JAVACMD" ]; then
  echo "ERROR: Java not found. Set JAVA_HOME or install JDK 17+." >&2
  exit 1
fi

MAVEN_OPTS="${MAVEN_OPTS:--Xmx512m}"
export MAVEN_OPTS

exec "$JAVACMD" \
  $MAVEN_OPTS \
  -Dmaven.multiModuleProjectDirectory="$APP_HOME" \
  -classpath "$APP_HOME/.mvn/wrapper/maven-wrapper.jar" \
  org.apache.maven.wrapper.MavenWrapperMain \
  "$@"
