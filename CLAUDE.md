# Mijote — consignes Claude Code

Carnet de recettes Android hors ligne, sans compte. v2 Kotlin + Compose, mise à jour par-dessus la v1
Capacitor (même `com.karelisio.mijote`, même keystore). Code v1 hors de l'arbre : référence = tag
`v1.2.0` (`git show v1.2.0:src/…`) et fixtures `app/src/test/resources/` (base et zip v1, pages HTML).

## Commandes
- `./gradlew assembleRelease lint testDebugUnitTest` (un test : `--tests '*MigrationTest*'`)
- Version : fichier `VERSION` (X.Y.Z ou X.Y.Z-rc.N) ; versionCode = X·10000+Y·100+Z (rc : −100+N).

## Standards
- Kotlin, Compose Material 3 Expressive, dépendances uniquement via `gradle/libs.versions.toml`.
- Code minimal : faire ce qui est demandé, l'option la plus simple ; ambiguïtés notées dans README.
- Logique métier pure dans `domain/` (sans Android), testée en JVM ; tests portés de la v1 (tag `v1.2.0`).
- Textes UI dans `res/values{,-en}/strings.xml` (FR par défaut), jamais en dur.
- Rien de sensible commité ; une seule variante, APK release signé en CI (env), ni Play Store ni AAB.
- Commits en anglais, style conventionnel (`feat(scope): …`).

## Orchestration (qualité d'abord)
- Modèle : Opus pour tout sous-agent qui écrit du code, UI comprise ; Sonnet seulement recherche en
  lecture seule et mécanique sans logique (traductions, assets, renommages). Jamais max.
- Effort : low recherche lecture seule, medium mécanique, high par défaut pour toute implémentation,
  xhigh migration mijoteSQLite.db, zip, parseurs d'import, bug non résolu en high. Modèle + effort dans
  chaque brief ; résultat insuffisant → refaire avec un effort supérieur, pas de retouche à la marge.
- Collecte avant délégation, en parallèle : `haiku-collecte` (texte de pages web, recherches simples),
  `sonnet-recherche` (extraits de code, recherches croisées) ; Explore seulement pour situer un fichier ;
  détail ponctuel → soi-même. Matériaux dans le brief ; le sous-agent cherche seul un détail manquant.
- Réfléchir, résumer, comparer, décider, coder : sur Opus (sous-agents Opus relus). Leur collecte est un
  matériau brut, jamais la réponse : vérifier les chiffres importants. En cas de doute, garder la tâche.

## Architecture (`app/src/main/java/com/karelisio/mijote/`)
- `data/` : Room (driver `BundledSQLiteDriver`, FTS4 unicode61 remove_diacritics=2), DAO, dépôts,
  `legacy/` (migration v1), `backup/` (zip), DataStore réglages.
- `domain/` : import (JSON-LD, microdata, heuristiques, texte, ingrédients, durées, catégorie),
  portions, minuteurs détectés, fusion/conversion des quantités, rayons, payload Mago.
- `ui/` : thème, composants, écrans ; navigation type-safe. DI manuelle : `AppContainer` (`MijoteApp`).
- `platform/` : services (minuteurs), receivers (alarmes, boot), widget Glance, tuile, MAJ in-app.

## Contrat de migration v1 → v2 (ne jamais perdre de données)
- Source : `getDatabasePath("mijoteSQLite.db")` (user_version 1–3, schéma `git show v1.2.0:src/db/
  migrations.ts` ≡ `app/schemas/`, FTS5 ignorée), photos `filesDir/images/*.jpg` (chemins relatifs dans
  `recipes.photo`, laissés en place), SharedPreferences `CapacitorStorage` clé `mijote.settings` (JSON
  zustand `{state:{…},version}`) → DataStore, sauvegardes `filesDir/backups/*.zip` conservées.
- Lecture seule ; toutes les tables copiées dans Room en UNE transaction (ids, positions, timestamps,
  quantity/quantity_max, recipe_titles JSON), comptage par table avant commit ; `INSERT OR REPLACE` → idempotent.
- Après commit : ancien fichier → `mijoteSQLite.db.bak` (jamais supprimé), drapeau DataStore en dernier.
- Échec : écran « Réessayer » / « Exporter mes données » (zip v1 depuis l'ancienne base), rien effacé.
  Pas de base v1 → données d'exemple. Zip `BACKUP_FORMAT = 1` (JSON + photos), compatible v1.
- Mago : `mago://import?data=<base64url JSON>`, payload inchangé (README) : `{version:1, source:"Mijote",
listName?, items:[{name, quantity, unit, category, note, recipeTitle}]}` ; repli partage texte.

## Releases
- `main` : tag `v$VERSION` absent → APK signé, tag, Release avec un seul `mijote-vX.Y.Z.apk` ; `natif` :
  prereleases `vX.Y.Z-rc.N`. Certificat identique à celui de `mijote-v1.2.0.apk` (vérifié en CI).

## graphify (graphe du code, `pip install graphifyy` si absent)
- Avant toute recherche dans le code : `graphify def|callers|callees|importers|outline|tests NAME`,
  `graphify query "<question>"` ; GRAPH_REPORT.md seulement pour l'architecture ; mettre cette règle
  dans chaque brief de sous-agent qui explore le code. Après modification : `graphify update .`.
