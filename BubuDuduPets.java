name: Compilar mod de Minecraft

on:
  workflow_dispatch:
  push:
    branches: [ "main", "master" ]

permissions:
  contents: read

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
      - name: Descargar proyecto
        uses: actions/checkout@v4

      - name: Configurar Java 17
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'

      - name: Descargar Gradle Wrapper de Forge
        shell: bash
        run: |
          set -e
          FORGE_VERSION="1.20.1-47.4.20"
          curl -L             "https://maven.minecraftforge.net/net/minecraftforge/forge/${FORGE_VERSION}/forge-${FORGE_VERSION}-mdk.zip"             -o forge-mdk.zip
          unzip -q forge-mdk.zip -d forge-mdk
          cp forge-mdk/gradlew .
          cp forge-mdk/gradlew.bat .
          cp -R forge-mdk/gradle .
          chmod +x gradlew

      - name: Configurar Gradle
        uses: gradle/actions/setup-gradle@v4

      - name: Compilar mod
        run: ./gradlew --no-daemon clean build

      - name: Preparar archivo JAR
        shell: bash
        run: |
          mkdir -p resultado
          find build/libs -maxdepth 1 -type f -name "*.jar"             ! -name "*-sources.jar"             ! -name "*-dev.jar"             -exec cp {} resultado/ \;
          ls -la resultado

      - name: Subir mod compilado
        uses: actions/upload-artifact@v4
        with:
          name: BubuDuduPets-JAR
          path: resultado/*.jar
          if-no-files-found: error
