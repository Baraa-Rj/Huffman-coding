#!/bin/bash

# Create tmp dir for library paths
JAVA_TMP_DIR="/tmp/javafx-libs"
mkdir -p "$JAVA_TMP_DIR"

# Try to find all possible JavaFX jar locations
echo "Finding JavaFX libraries..."
POSSIBLE_PATHS=(
    "/usr/share/openjfx/lib"
    "/usr/lib/jvm/java-11-openjdk-amd64/lib"
    "/usr/share/java/openjfx"
)

# Find JavaFX modules
JAVAFX_PATH=""
for path in "${POSSIBLE_PATHS[@]}"; do
    if [ -d "$path" ]; then
        JAVAFX_PATH="$path"
        echo "Found JavaFX at: $JAVAFX_PATH"
        break
    fi
done

# Link all JavaFX jars to the temp directory
if [ -d "$JAVAFX_PATH" ]; then
    for jar in "$JAVAFX_PATH"/*.jar; do
        if [ -f "$jar" ]; then
            ln -sf "$jar" "$JAVA_TMP_DIR/$(basename "$jar")"
            echo "Linked: $jar"
        fi
    done
    JAVAFX_PATH="$JAVA_TMP_DIR"
else
    # Look for individual jar files
    for jar in /usr/share/java/openjfx/*.jar; do
        if [ -f "$jar" ]; then
            ln -sf "$jar" "$JAVA_TMP_DIR/$(basename "$jar")"
            echo "Linked individual jar: $jar"
        fi
    done
    JAVAFX_PATH="$JAVA_TMP_DIR"
fi

# Add native libraries path for JFXMEDIA
JAVA_OPTS=""
for path in /usr/lib/x86_64-linux-gnu/openjfx/lib /usr/lib/jni; do
    if [ -d "$path" ]; then
        JAVA_OPTS="$JAVA_OPTS -Djava.library.path=$path"
        echo "Added native library path: $path"
    fi
done

# Create necessary directories
mkdir -p target/classes
mkdir -p src/main/resources/view

# Verify JavaFX path exists
if [ -z "$(ls -A "$JAVAFX_PATH" 2>/dev/null)" ]; then
    echo "No JavaFX JARs found. Please install JavaFX."
    echo "Try: sudo apt-get install openjfx"
    exit 1
fi

echo "Using JavaFX modules from: $JAVAFX_PATH"
ls -l "$JAVAFX_PATH"

# Recompile if needed
echo "Compiling Java files..."
javac -d target/classes -cp "$JAVAFX_PATH/*" --module-path "$JAVAFX_PATH" --add-modules=javafx.controls,javafx.fxml,javafx.media src/main/java/com/yourcompany/huffman/**/*.java

# Run with debug flags for JavaFX Media
echo "Running application with verbose media logging..."
java -Dprism.verbose=true \
     -Djavafx.verbose=true \
     -Dcom.sun.media.jmc.trace=true \
     -Djava.util.logging.config.file=logging.properties \
     $JAVA_OPTS \
     --module-path "$JAVAFX_PATH" \
     --add-modules=javafx.controls,javafx.fxml,javafx.media \
     -cp "target/classes:$JAVAFX_PATH/*" \
     com.yourcompany.huffman.MainApp 