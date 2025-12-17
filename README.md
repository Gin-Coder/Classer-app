# Classer DJing App

Application mobile Android développée en Kotlin pour organiser automatiquement vos fichiers musicaux par tags.

## Fonctionnalités

- **Analyse automatique** : Scanne tout le stockage du téléphone pour trouver les fichiers musicaux avec des tags
- **Organisation intelligente** : Déplace automatiquement les fichiers dans des dossiers organisés par tag dans `/Music/`
- **Suppression de tags** : Retire automatiquement le tag du nom de fichier après le classement
- **Gestion des tags** : Ajoutez ou supprimez des tags personnalisés facilement
- **Tags par défaut** : `dril_`, `reggae_`, `mashup_`, `afro_`, `trap_`

## Comment ça fonctionne

1. Appuyez sur le bouton "Lancer l'analyse"
2. L'application scanne tout le stockage à la recherche de fichiers commençant par un tag (ex: `dril_mysong.mp3`)
3. Les fichiers sont automatiquement déplacés vers `/Music/[nom_du_tag]/` (ex: `/Music/dril/`)
4. Le tag est retiré du nom de fichier (ex: `mysong.mp3`)

## Prérequis

- Android Studio Hedgehog (2023.1.1) ou plus récent
- JDK 17 ou plus récent
- Android SDK (API 34)
- Gradle 8.2+
- Appareil Android avec version 7.0 (API 24) ou supérieure

## Structure du projet

```
classer-djing/
├── app/
│   ├── src/main/
│   │   ├── java/com/classer/djing/
│   │   │   ├── MainActivity.kt          # Point d'entrée principal
│   │   │   ├── data/
│   │   │   │   ├── TagManager.kt        # Gestion des tags (DataStore)
│   │   │   │   └── FileAnalyzer.kt      # Analyse et organisation des fichiers
│   │   │   ├── ui/
│   │   │   │   ├── screen/
│   │   │   │   │   └── MainScreen.kt    # Interface utilisateur
│   │   │   │   ├── viewmodel/
│   │   │   │   │   └── MainViewModel.kt # Logique métier
│   │   │   │   └── theme/               # Thème Material Design 3
│   │   │   └── res/
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## Configuration

- **Package**: `com.classer.djing`
- **minSdk**: 24 (Android 7.0)
- **targetSdk**: 34 (Android 14)
- **CompileSdk**: 34
- **Kotlin**: 1.9.20
- **Jetpack Compose**: Activé

## Technologies utilisées

- **Kotlin** : Langage de programmation
- **Jetpack Compose** : Framework UI moderne et déclaratif
- **Material Design 3** : Design system moderne et élégant
- **ViewModel** : Architecture MVVM
- **DataStore** : Stockage des préférences (tags)
- **Coroutines** : Programmation asynchrone
- **AndroidX** : Bibliothèques Android modernes

## Permissions

L'application demande les permissions suivantes :
- **READ_EXTERNAL_STORAGE** (Android 12 et inférieur)
- **READ_MEDIA_AUDIO** (Android 13+)
- **WRITE_EXTERNAL_STORAGE** (Android 10 et inférieur)

## Démarrage

1. Ouvrir le projet dans Android Studio
2. Attendre la synchronisation Gradle
3. Connecter un appareil Android ou lancer un émulateur
4. Exécuter l'application (Shift+F10)

## Utilisation

1. Au premier lancement, les tags par défaut sont automatiquement chargés
2. Cliquez sur "Lancer l'analyse" pour scanner et organiser vos fichiers
3. Utilisez le bouton "+" pour ajouter de nouveaux tags personnalisés
4. Les fichiers sont organisés dans `/Music/[tag]/` sans le préfixe du tag

## Développement

### Architecture

Le projet suit l'architecture MVVM :
- **Model** : `TagManager`, `FileAnalyzer`
- **View** : `MainScreen` (Compose)
- **ViewModel** : `MainViewModel`

### Ajouter de nouvelles fonctionnalités

1. Créer de nouveaux composables dans `ui/screen/`
2. Ajouter la logique métier dans `MainViewModel`
3. Mettre à jour les dépendances dans `app/build.gradle.kts` si nécessaire

