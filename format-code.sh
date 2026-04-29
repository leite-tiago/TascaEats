set -e

GOOGLE_JAVA_FORMAT_VERSION="1.29.0"
GOOGLE_JAVA_FORMAT_JAR="google-java-format-${GOOGLE_JAVA_FORMAT_VERSION}-all-deps.jar"

# Ensure the .cache directory exists and download google-java-format if needed.
mkdir -p .cache
cd .cache
if [ ! -f "$GOOGLE_JAVA_FORMAT_JAR" ]; then
    echo "Downloading google-java-format..."
  curl -LJO "https://github.com/google/google-java-format/releases/download/v${GOOGLE_JAVA_FORMAT_VERSION}/${GOOGLE_JAVA_FORMAT_JAR}"
  chmod 755 "$GOOGLE_JAVA_FORMAT_JAR"
fi
cd ..

# Get the list of staged Java files.
changed_java_files=$(git diff --cached --name-only --diff-filter=ACMR | grep "\.java$")
if [ -z "$changed_java_files" ]; then
  echo "No Java files staged for formatting."
  exit 0
fi

echo "Formatting Java files: $changed_java_files"
java -jar ".cache/${GOOGLE_JAVA_FORMAT_JAR}" --replace $changed_java_files
