#!/bin/bash

# Configuration
PROJECT_NAME="MandresyFramework"
JAR_NAME="${PROJECT_NAME}.jar"
SRC_DIR="src"
OUT_DIR="bin"
LIB_DIR="lib"

# Destination 1 : Les sources de l'application de test (pour Maven)
TARGET_DIR="../test/src/main/webapp/WEB-INF/lib"

# Destination 2 : Le dossier déjà compilé par Maven (pour mise à jour à chaud)
TARGET_WAR_DIR="../test/target/test-MandresyFramework/WEB-INF/lib"

echo "=== Début de la construction du framework $PROJECT_NAME ==="

# 1. Nettoyer et créer le répertoire de sortie de la compilation (.class)
rm -rf $OUT_DIR
mkdir -p $OUT_DIR

# 2. Construire le classpath avec les fichiers dans lib/ (comme servlet-api.jar)
CLASSPATH=""
if [ -d "$LIB_DIR" ]; then
    for jar in $LIB_DIR/*.jar; do
        if [ "$CLASSPATH" != "" ]; then
            CLASSPATH="$CLASSPATH:"
        fi
        CLASSPATH="$CLASSPATH$jar"
    done
fi # <-- Le "fi" qui manquait dans votre message est corrigé ici !

# 3. Récupérer tous les fichiers sources Java
SOURCES=$(find $SRC_DIR -name "*.java")
if [ -z "$SOURCES" ]; then
    echo "❌ Aucun fichier .java trouvé dans $SRC_DIR"
    exit 1
fi

# 4. Compiler les classes
echo "🔨 Compilation des fichiers sources..."
if [ -n "$CLASSPATH" ]; then
    javac -d $OUT_DIR -cp "$CLASSPATH" $SOURCES
else
    javac -d $OUT_DIR $SOURCES
fi

if [ $? -ne 0 ]; then
    echo "❌ Erreur de compilation."
    exit 1
fi

# 5. Créer l'archive JAR
echo "📦 Création du fichier $JAR_NAME..."
jar cf $JAR_NAME -C $OUT_DIR .

if [ $? -ne 0 ]; then
    echo "❌ Erreur lors de la création du JAR."
    exit 1
fi

# 6. Supprimer l'ancienne version et copier le JAR vers le projet de test (Sources)
echo "🚚 Nettoyage et copie vers le dossier source : $TARGET_DIR..."
rm -f "$TARGET_DIR/$JAR_NAME"
mkdir -p $TARGET_DIR
cp $JAR_NAME "$TARGET_DIR/"

if [ $? -ne 0 ]; then
    echo "❌ Erreur lors de la copie vers le dossier source."
    exit 1
fi

# 7. Supprimer l'ancienne version et copier le JAR directement dans le target (Mise à jour à chaud)
if [ -d "../test/target/test-MandresyFramework" ]; then
    echo "⚡ Dossier target détecté ! Nettoyage et copie directe vers : $TARGET_WAR_DIR..."
    rm -f "$TARGET_WAR_DIR/$JAR_NAME"
    mkdir -p $TARGET_WAR_DIR
    cp $JAR_NAME "$TARGET_WAR_DIR/"
    
    if [ $? -eq 0 ]; then
        echo "✅ Fichier copié à chaud avec succès dans l'environnement de test !"
    else
        echo "❌ Erreur lors de la copie directe à chaud."
    fi
else
    echo "ℹ️ Le dossier target du projet de test n'existe pas encore. Ignoré pour l'instant."
fi

echo "=== Fin de l'exécution avec succès ==="