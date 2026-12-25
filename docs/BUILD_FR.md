# Compiler TripFoodDex (FR)

## Option A : Android Studio

1. Installer Android Studio stable et JDK 17.
2. Ouvrir le dossier `TripFoodDex` (celui qui contient `settings.gradle.kts`).
3. Laisser Android Studio synchroniser Gradle.
4. Installer Android SDK Platform 35 et Build Tools 35.0.0 depuis SDK Manager.
5. Lancer `app` sur un téléphone ou un émulateur.
6. Pour générer l'APK : **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

L'APK debug est généré dans `app/build/outputs/apk/debug/`.

## Option B : ligne de commande

Prérequis : JDK 17, Gradle 8.9, Android SDK 35.

```bash
export ANDROID_HOME="$HOME/Android/Sdk"  # adapter le chemin
sdkmanager 'platform-tools' 'platforms;android-35' 'build-tools;35.0.0'
./scripts/build-apk.sh
```

## Option C : GitHub Actions

Pousser le contenu du projet dans un dépôt GitHub, puis lancer le workflow **Build Android APK** depuis l'onglet Actions. L'artefact `TripFoodDex-debug-apk` contiendra l'APK debug après réussite des tests et de la compilation.

## Release signée

Aucune clé de signature n'est incluse. Pour une publication, créer une clé privée, la conserver hors du dépôt et configurer la signature release via secrets GitHub ou `keystore.properties` local non versionné. Ne jamais committer une clé ou un mot de passe.
