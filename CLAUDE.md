# Mijote — consignes Claude Code

Carnet de recettes Android 100 % hors ligne, sans compte. v2 = Kotlin + Jetpack Compose, installée en
mise à jour par-dessus la v1 Capacitor (même `com.karelisio.mijote`, même keystore). Le code web
(`src/`, `tests/`, `package.json`) est la référence de la v1 à porter ; il est retiré au jalon final.

## Commandes
- `./gradlew assembleRelease lint testDebugUnitTest` (un test : `--tests '*MigrationTest*'`)
- Version : fichier `VERSION` (X.Y.Z ou X.Y.Z-rc.N) ; versionCode = X·10000+Y·100+Z (rc : −100+N).

## Standards
- Kotlin, Compose Material 3 Expressive, dépendances uniquement via `gradle/libs.versions.toml`.
- Code minimal : faire ce qui est demandé, l'option la plus simple ; ambiguïtés notées dans README.
- Logique métier pure dans `domain/` (sans Android), testée en JVM ; tests portés depuis `tests/`.
- Textes UI dans `res/values{,-en}/strings.xml` (FR par défaut), jamais en dur.
- Rien de sensible commité (keystore, mots de passe) ; signature uniquement par variables d'env CI.
- Une seule variante, APK release signé par GitHub Actions ; pas de Play Store, pas d'AAB.
- Commits en anglais, style conventionnel (`feat(scope): …`).

## Sous-agents (orchestration)
- Effort : low = recherche/mécanique (traductions, assets, renommages) ; medium = implémentation
  standard ; high = parseurs d'import, minuteurs, bugs difficiles ; xhigh = migration mijoteSQLite.db,
  compatibilité zip, bug non résolu en high. Jamais max.
- Modèle : Sonnet = recherche, mécanique (traductions, assets, renommages) ; Opus = tout le reste
  (écrans, animations, migration, parseurs, architecture, bugs) pour ne pas dégrader la qualité.
  L'orchestrateur garde son modèle, relit chaque diff ; effort + modèle dans chaque brief.

## Architecture (`app/src/main/java/com/karelisio/mijote/`)
- `data/` : Room (driver `BundledSQLiteDriver`, FTS4 unicode61 remove_diacritics=2), DAO, dépôts,
  `legacy/` (migration v1), `backup/` (zip), DataStore réglages.
- `domain/` : import (JSON-LD, microdata, heuristiques, texte, ingrédients, durées, catégorie),
  portions, minuteurs détectés, fusion/conversion des quantités, rayons, payload Mago.
- `ui/` : thème, composants, écrans par fonctionnalité ; navigation Compose type-safe.
- `platform/` : services (minuteurs), receivers (alarmes, boot), widget Glance, tuile, MAJ in-app.
- DI manuelle : `AppContainer` créé dans `MijoteApp`.

## Contrat de migration v1 → v2 (ne jamais perdre de données)
- Source : `getDatabasePath("mijoteSQLite.db")` (user_version 1–3, schéma `src/db/migrations.ts`,
  `recipes_fts` FTS5 ignorée), photos `filesDir/images/*.jpg` (chemins relatifs dans `recipes.photo`,
  laissés en place), SharedPreferences `CapacitorStorage` clé `mijote.settings` (JSON zustand
  `{state:{…},version}`) → DataStore, sauvegardes `filesDir/backups/*.zip` conservées.
- Ouverture de la source en lecture seule ; copie de toutes les tables dans Room en UNE transaction
  (ids, positions, timestamps, quantity/quantity_max, recipe_titles JSON), comptage par table avant
  commit ; `INSERT OR REPLACE` → idempotent.
- Après commit : l'ancien fichier devient `mijoteSQLite.db.bak` (jamais supprimé automatiquement),
  puis drapeau « migré » dans DataStore en dernier.
- Échec : écran « Réessayer » / « Exporter mes données » (zip v1 depuis l'ancienne base), rien effacé.
- Pas de base v1 → données d'exemple. Zip `BACKUP_FORMAT = 1` (JSON + photos), compatible v1.
- Mago : `mago://import?data=<base64url JSON>`, payload inchangé (README) : `{version:1, source:"Mijote",
listName?, items:[{name, quantity, unit, category, note, recipeTitle}]}` ; repli partage texte.

## Releases
- Push sur `main` : si le tag `v$VERSION` n'existe pas → APK signé, tag, Release avec un seul
  `mijote-vX.Y.Z.apk`. Branche `natif` : prereleases `vX.Y.Z-rc.N`.
- Le certificat de l'APK doit être identique à celui de `mijote-v1.2.0.apk` (vérifié en CI).

## graphify (graphe du code, `pip install graphifyy` si absent)
- Avant toute recherche dans le code : `graphify def|callers|callees|importers|outline|tests NAME`,
  `graphify query "<question>"` ; GRAPH_REPORT.md seulement pour l'architecture ; mettre cette règle
  dans chaque brief de sous-agent qui explore le code. Après modification : `graphify update .`.
