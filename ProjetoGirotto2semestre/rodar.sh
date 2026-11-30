#!/usr/bin/env bash
set -e

DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JFX="$DIR/lib/javafx-sdk-linux"

if [ ! -d "$JFX/lib" ]; then
    echo "[ERRO] JavaFX nao encontrado em: $JFX"
    exit 1
fi

mkdir -p "$DIR/out"

echo "Compilando o projeto..."
javac --module-path "$JFX/lib" --add-modules javafx.controls,javafx.fxml -d "$DIR/out" "$DIR/src/"*.java "$DIR/src/ui/"*.java

echo "Iniciando o programa..."
java --module-path "$JFX/lib" --add-modules javafx.controls,javafx.fxml -cp "$DIR/out:$DIR/resources" MainApp
java --module-path "$JFX/lib" --add-modules javafx.controls,javafx.fxml -cp "$DIR/out:$DIR/resources" MainApp