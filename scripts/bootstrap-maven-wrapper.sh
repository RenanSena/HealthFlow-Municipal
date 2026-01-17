#!/usr/bin/env bash
set -euo pipefail

WRAPPER_VERSION="3.3.2"
MAVEN_VERSION="3.9.12"

ZIP_URL="https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper-distribution/${WRAPPER_VERSION}/maven-wrapper-distribution-${WRAPPER_VERSION}-bin.zip"
TMP_ZIP=".maven-wrapper-distribution.zip"

echo "Downloading Maven Wrapper Distribution..."
curl -fsSL "$ZIP_URL" -o "$TMP_ZIP"

echo "Extracting wrapper files..."
unzip -o -q "$TMP_ZIP"
rm -f "$TMP_ZIP"

chmod +x mvnw || true

mkdir -p .mvn/wrapper
cat > .mvn/wrapper/maven-wrapper.properties <<EOF
distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/${MAVEN_VERSION}/apache-maven-${MAVEN_VERSION}-bin.zip
wrapperUrl=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/${WRAPPER_VERSION}/maven-wrapper-${WRAPPER_VERSION}.jar
EOF

echo "Maven Wrapper ready."
