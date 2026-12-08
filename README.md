# Mijote

Carnet de recettes personnel pour Android : 100 % hors ligne, sans compte, Material 3 Expressive. Import depuis le web, mode cuisine avec minuteurs, planning de repas, liste de courses et envoi en un geste vers **Mago**.

La v2 est une application native (Kotlin + Jetpack Compose) qui s'installe en mise à jour par-dessus la v1 Capacitor/React (même identifiant `com.karelisio.mijote`, même clé de signature) et reprend toutes ses données. Le code de la v1 n'est plus dans l'arbre : il reste dans l'historique git et sous le tag `v1.2.0`.

## Fonctionnalités

- **Recettes** : photo, portions, temps, difficulté, catégorie, tags, source, notes, ingrédients par sections, étapes, note sur 5, favoris, compteur « cuisinée X fois ». Portions recalculées avec arrondis intelligents (330 g, 1 ½ c. à soupe…).
- **Import** : lien web (JSON-LD schema.org, microdata, heuristiques Marmiton / 750g / CuisineAZ / blogs), navigateur intégré avec bouton « Importer cette recette », « Partager vers Mijote » depuis une autre appli, texte collé, photo d'une recette (OCR hors ligne). Écran de vérification avant l'enregistrement, photo téléchargée et compressée localement.
- **Mode cuisine** : plein écran, écran allumé, étapes au swipe, ingrédients cochables, lecture des étapes à voix haute, page « Bon appétit ! ».
- **Minuteurs** : détectés dans les étapes (« cuire 20 min » → bouton), plusieurs à la fois, pause / +1 min, sonnerie même appli fermée (alarme exacte), notification Live Update sur Android 16, pilule « minuteurs » dans toute l'appli.
- **Commandes vocales** : « suivant », « précédent », « répète », « minuteur » (FR et EN).
- **Organisation et recherche** : recherche plein texte insensible aux accents, filtres, tri, grille/liste, recette au hasard, « Qu'est-ce que je peux cuisiner ? ».
- **Planning** : semaine, trois repas par jour, réordonnancement, génération des courses de la semaine.
- **Courses** : liste générée depuis une recette ou le planning, quantités fusionnées et converties, regroupées par rayon, Annuler, badge des articles restants.
- **Rappels de préparation** : « Sortir la viande du congélo » la veille, proposés pour les recettes à décongeler, mariner, tremper.
- **Mago** : « Envoyer dans Mago » (recette, planning, liste) par le lien `mago://import`, repli en partage texte si Mago est absent.
- **Partage** : texte formaté ou carte image.
- **Sauvegardes** : export/import `.zip` (JSON + photos, compatible v1), sauvegarde automatique quotidienne (5 dernières conservées), restauration et partage des sauvegardes locales.
- **Widget « Repas du jour »**, **tuile « Liste de courses »**, **raccourcis d'appli** (Nouvelle recette, Courses).
- **Réglages** : thème clair/sombre/système, couleurs dynamiques ou couleur de base, langue FR/EN, retour haptique, autorisations, recettes d'exemple, sauvegardes, mises à jour.
- **Mises à jour in-app** : depuis les GitHub Releases, téléchargement vérifié puis installeur Android.
- **Accueil et autorisations** : pages de présentation (ou résumé de la migration v1), puis une page par autorisation manquante (notifications, alarmes exactes, batterie, Honor/MagicOS).
- **Animations et haptique** : transitions Material, éléments partagés, splash animé, marmite fumante des états vides ; vibrations selon le geste ; « Supprimer les animations » du système respecté.

## Migration depuis la v1

Au premier lancement après la mise à jour, avant tout écran, la v2 reprend les données de la v1 sans jamais les perdre.

- **Repris** : la base `mijoteSQLite.db` (`user_version` 1 à 3 ; toutes les tables : recettes, ingrédients, étapes, tags, collections, planning, courses… avec ids, positions, horodatages, `quantity`/`quantity_max`, `recipe_titles`), les photos `filesDir/images/*.jpg` (laissées en place, chemins relatifs inchangés), les réglages (SharedPreferences `CapacitorStorage`, clé `mijote.settings`) vers DataStore, les sauvegardes `filesDir/backups/*.zip` (conservées et restaurables).
- **Comment** : l'ancienne base est ouverte en lecture seule et copiée dans Room en **une seule transaction**, avec comptage par table avant le commit ; `INSERT OR REPLACE` rend la copie idempotente. L'index FTS5 de la v1 est ignoré et reconstruit.
- **Après le commit** : l'ancien fichier est renommé `mijoteSQLite.db.bak` (jamais supprimé automatiquement), puis le drapeau « migré » est écrit en dernier dans DataStore. L'accueil affiche le nombre d'éléments repris.
- **En cas d'échec** : rien n'est effacé ; un écran propose « Réessayer » ou « Exporter mes données » (zip au format v1 construit depuis l'ancienne base).
- **Sans base v1** : nouvelle installation, recettes d'exemple.
- **Sauvegardes zip** : `BACKUP_FORMAT = 1`, lisibles par la v1 et la v2 dans les deux sens.
- **Non repris** : les minuteurs en cours dans la v1 et l'état de ses mises à jour in-app.

## Intégration Mago

Mijote ouvre `mago://import?data=<payload>` où `payload` est du JSON encodé en **base64url** (UTF-8, sans padding). Le payload est inchangé depuis la v1 :

```json
{
  "version": 1,
  "source": "Mijote",
  "listName": "Courses",
  "items": [
    {
      "name": "Farine",
      "quantity": 450,
      "unit": "g",
      "category": "Pantry",
      "note": "",
      "recipeTitle": "Crêpes, Quiche"
    }
  ]
}
```

- `listName` est omis si aucune liste par défaut n'est réglée dans Mijote (valeur vide). Dans le JSON réellement émis, octet pour octet celui de la v1, `listName` vient après `items`.
- `quantity` peut être `null` (« sel »), `unit` est un libellé lisible (« g », « c. à soupe »).
- Correspondance rayons → catégories Mago : `MAGO_CATEGORY_BY_AISLE` dans `domain/Mago.kt`.
- Côté Mago, déclarer un intent-filter `VIEW` sur le schéma `mago` / hôte `import` et décoder `data`.

## Stack et architecture

Kotlin · Jetpack Compose · Material 3 Expressive · Room 3 (pilote SQLite embarqué, FTS4) · DataStore · WorkManager · Glance · OkHttp · Jsoup · ML Kit (OCR) · kotlinx.serialization. Dépendances déclarées dans `gradle/libs.versions.toml`.

```
app/src/main/java/com/karelisio/mijote/
  data/      Room (entités, DAO, dépôts), legacy/ (migration v1), backup/ (zip), settings/ (DataStore), update/
  domain/    logique pure sans Android : import, ingrédients, durées, portions, minuteurs, fusion des courses,
             rayons, payload Mago, rappels, mises à jour (testée en JVM)
  ui/        thème, composants, écrans par fonctionnalité, navigation Compose type-safe
  platform/  minuteurs (service, alarmes, notifications), rappels, widget, tuile, OCR, voix, partage, installeur
  AppContainer.kt (DI manuelle, créé dans MijoteApp)
app/schemas/ schémas Room exportés
assets/      sources SVG de l'icône et du splash
```

## Développement

Prérequis : JDK 21, Android SDK (compileSdk 37, targetSdk 37, minSdk 24).

```bash
./gradlew assembleRelease lint testDebugUnitTest      # build complet, comme la CI
./gradlew testDebugUnitTest --tests '*MigrationTest*' # un test
```

Les tests JVM (Robolectric pour Room et Compose) sont portés des tests de la v1 ; leurs fixtures sont dans `app/src/test/resources` (pages HTML, base `mijoteSQLite.db` et zip de la v1).

## Versions et releases

- Le fichier `VERSION` contient `X.Y.Z` ou `X.Y.Z-rc.N`. `versionCode = X·10000 + Y·100 + Z`, et pour une rc `… − 100 + N` (`2.0.0-rc.1` = 19901 < `2.0.0` = 20000).
- Le workflow `.github/workflows/android.yml` lance `assembleRelease lint testDebugUnitTest` à chaque push et PR.
- Push sur `main` avec `VERSION` = `X.Y.Z` (ou sur `natif` avec `X.Y.Z-rc.N`) : si le tag `v$VERSION` n'existe pas, l'APK est signé, son certificat est comparé à celui de `mijote-v1.2.0.apk` (échec s'il diffère), puis la GitHub Release est créée (prerelease sur `natif`) avec le changelog des commits et **un seul** fichier `mijote-vX.Y.Z.apk`. Si le tag existe, simple build de vérification.
- Pas de Play Store ni d'AAB, une seule variante.

Secrets GitHub requis (Settings → Secrets and variables → Actions), ceux de la clé de la v1 :

| Secret                      | Valeur                         |
| --------------------------- | ------------------------------ |
| `ANDROID_KEYSTORE_BASE64`   | keystore encodé en base64      |
| `ANDROID_KEYSTORE_PASSWORD` | mot de passe du keystore       |
| `ANDROID_KEY_ALIAS`         | alias de la clé (`mijote`)     |
| `ANDROID_KEY_PASSWORD`      | mot de passe de la clé         |

Le keystore et ses mots de passe restent hors du dépôt : sans eux, impossible de publier une mise à jour.

## Étapes manuelles

- Installer la dernière rc par-dessus la v1.2.0 sur un vrai téléphone et vérifier : recettes, photos, planning, courses, réglages et sauvegardes repris ; `mijoteSQLite.db.bak` présent ; aucun écran d'échec.
- Sur Honor/MagicOS : autoriser les notifications, les alarmes exactes, l'absence d'optimisation de batterie et le « Lancement des applis » (gestion manuelle), sinon les minuteurs et rappels peuvent être retardés.
- Ajouter le widget « Repas du jour » sur l'écran d'accueil et la tuile « Liste de courses » dans les réglages rapides.

## Choix de la v2

### Données et migration

- Room 3 (`androidx.room3` 3.0.3) avec le pilote SQLite embarqué ; fichier `mijote.db`, schéma v1 colonne pour colonne, exporté dans `app/schemas/`. Seules différences imposées par Room : clés primaires `NOT NULL`, `UNIQUE` des tags en index unique `idx_tags_name` (même collation NOCASE).
- Recherche : FTS4 (unicode61, `remove_diacritics=2`) sur le texte normalisé, requête `mot1* mot2*` ; classement bm25 de la v1 (poids 10/3/5) recalculé à partir de `matchinfo`. L'index n'est jamais migré, il est reconstruit.
- La transaction de copie écrit aussi `legacyMigratedAt` dans `app_meta` : si l'appli est tuée avant le drapeau, la copie n'est jamais refaite (des données modifiées depuis ne sont pas écrasées par l'ancien fichier).
- Clés étrangères désactivées pendant la copie (copie exacte, même avec une ligne orpheline) ; `sqlite_sequence` non copiée (recalculée par SQLite).
- `user_version` 0 ou supérieur à 3 : échec explicite. Si un `.bak` existe déjà, le fichier devient `.bak.1`, `.bak.2`…
- Échec de migration : l'export s'appelle `mijote-export-AAAA-MM-JJ.zip`.
- Rappels de préparation : table `prep_reminders` (base Room version 2, `AutoMigration` 1→2, tables v1 inchangées, clé étrangère vers `meal_plan` en cascade).

### Sauvegardes

- Les zips v2 portent `schemaVersion` 3 (lisibles par la v1) ; à la lecture, un champ absent prend sa valeur par défaut ; à la restauration, un article de courses en double remplace le précédent (la v1 échouait).
- Les rappels de préparation ne sont pas exportés (format zip v1 intact).
- Sauvegarde auto : WorkManager 2.12.0, travail périodique d'un jour (stockage non saturé), lancé une fois le démarrage terminé ; il attend la migration v1 avant `runAutoBackupIfDue()` (la v1 la faisait au lancement).
- Écran « Sauvegardes » (Réglages) : export SAF `mijote-AAAA-MM-JJ.zip`, import SAF avec confirmation et copie de sécurité, sauvegarde immédiate, restauration et partage (copie dans `cache/share/`) des sauvegardes locales, v1 comprises.

### Réglages, langue, première installation

- Couleur de base par défaut `#9A4A1C` pour une nouvelle installation ; une valeur migrée de v1 est gardée (y compris l'ancien défaut `#B5562A`). Un champ illisible prend sa valeur par défaut, les autres sont gardés.
- Pastilles : `#9A4A1C` puis les 6 de la v1, proposées quand les couleurs dynamiques sont coupées ou absentes (< Android 12). « Recettes d'exemple » ajoute les 3 recettes à chaque appui ; « Code source » ouvre le dépôt GitHub.
- Première installation : recettes d'exemple créées au démarrage si `seeded` est absent (échec non bloquant, comme v1) ; photos en JPEG 800×600 pré-rendus dans les assets.
- Langue : `AppCompatDelegate.setApplicationLocales` (AppCompat 1.8.0 ; `MainActivity` étend `AppCompatActivity`, thèmes `Theme.AppCompat.*`, `AppLocalesMetadataHolderService` avant Android 13) et `locales_config.xml` (fr, en). La langue du système fait foi, sauf au lancement qui a migré la v1 (langue v1 appliquée). Avant Android 13, notifications et widget restent dans la langue du téléphone.
- Textes : unités, rayons (emojis `AISLE_EMOJI`) et catégories Mago restent des tables du domaine ; libellés des rayons dans les ressources `aisle_*` ; libellés du partage texte (`recipeToText`, `draftsToText`) passés depuis `strings.xml`, d'où le test v1 des pluriels reporté aux écrans.

### Logique métier et import

- Portage Kotlin pur de la logique v1 (import, config, parties pures des features, `lib`, `deepLink`) ; sorties identiques à la v1 sur ses cas de test et sur ~12 000 entrées comparées (lignes d'ingrédients, minuteurs, durées, rayons, portions, textes, pages HTML).
- Jsoup (1.24.1) remplace `DOMParser` : `textContent` du DOM reproduit (pas `text()`, qui normalise), `[itemprop~="x"]` en test de mot (le `~=` de Jsoup est une regex), sélections sur les descendants seulement. Regex en sémantique JS (`\s`, `\d`, `\b`, `.`, `$`) quel que soit le moteur (ICU).
- URL relatives résolues par `java.net.URL` (pas l'URL WHATWG) : une espace n'est pas encodée, un hôte nu ne reçoit pas de « / » final.
- Réseau : interface `PageFetcher` dans le domaine (en-têtes et délais v1 : connexion 15 s, lecture 20 s), `importFromUrl` (https d'abord), charset (BOM, `Content-Type`, `<meta charset>`, sinon UTF-8), tri lien/texte d'un partage. `OkHttpPageFetcher` (OkHttp 5.5.1) testé avec MockWebServer (3 tests v1 de `fetchText`). Limites ajoutées : 10 Mo par page, 20 Mo par photo, au-delà « Impossible de charger la page ».
- Écran d'import : onglets v1 Parcourir / Lien / Texte, plus Photo ; le texte lu sur une photo passe dans l'onglet Texte.
- Navigateur intégré : écran Compose (WebView) ; barre titre + domaine (sans saisie d'adresse), retour/suivant/recharger en bas ; « Importer cette recette » toujours disponible, déplié si la page déclare une recette. http rouvert en https ; JavaScript activé, aucun pont JS ni accès fichiers/contenus ; après rotation, la page courante est rechargée (historique perdu).
- OCR : ML Kit `text-recognition` 16.0.1 (modèle latin embarqué, sans Play Services), image réduite à 2048 px, une ligne par ligne reconnue dans l'ordre de ML Kit.
- Vérification : photo de la page (og:image / JSON-LD) téléchargée en https seulement, supprimée si on quitte sans enregistrer (la v1 attendait le nettoyage des orphelines).
- Partage entrant et liens `mijote://` : attendus dans `PendingImport` jusqu'à la fin du démarrage (et de l'accueil) ; un chemin inconnu ouvre les recettes.
- Mises à jour : `compareVersions` classe une prerelease avant sa version (`2.0.0-rc.1` < `2.0.0`), la v1 les jugeait égales.

### Écrans recettes

- Un ViewModel par écran, état en `StateFlow` relu dans Room à chaque modification (`InvalidationTracker.createFlow`) ; DI par `AppContainer`.
- Liste : tri ajouté (plus récentes — ordre v1 —, titre, note, temps), non mémorisé ; « Plus récentes » garde la pertinence pendant une recherche. Recherche, filtres et portée vivent le temps de l'écran.
- Photos : JPEG 1600 px max, qualité 82, orientation EXIF appliquée, `filesDir/images/<uuid>.jpg` en chemin relatif. Photo remplacée supprimée si aucune autre recette ne l'utilise ; celle d'une recette supprimée l'est après le délai « Annuler » ; orphelines de plus de 24 h nettoyées au démarrage.
- Éditeur : réordonnancement par boutons Monter/Descendre de 48 dp (le glisser-déposer v1 des étapes n'est pas repris) ; recliquer la difficulté la retire ; suggestions de tags = tags existants commençant par le mot en cours.
- « Qu'est-ce que je peux cuisiner ? » : ingrédients gardés jusqu'à la fermeture de l'appli.
- Icônes : Material Symbols Rounded en vecteurs (`res/drawable/ic_*.xml`), icônes de catégorie revues.
- Carte image : port Canvas de `shareCard.ts` (1080×1350, polices système, couleurs du thème), PNG dans `cache/share/` partagé par FileProvider.

### Minuteurs, mode cuisine, voix

- Modèle pur `domain/Timers.kt` sur l'horloge murale, enregistré à chaque changement dans `filesDir/timers.json` (écriture atomique, lecture synchrone au démarrage du processus, plutôt que DataStore). Libellé « Étape N · durée » + recette ; ids jamais réutilisés ; « +1 min » sur un minuteur terminé le relance pour 1 minute.
- Service de premier plan `specialUse` tant qu'un minuteur tourne, est en pause ou sonne ; une notification par minuteur ; `START_NOT_STICKY` : les alarmes et la reprise au démarrage (`MijoteApp`, `BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`) font foi.
- Alarme exacte (`setAlarmClock`) si autorisée, sinon `setAndAllowWhileIdle` ; pas d'invite dans le mode cuisine. Un minuteur trouvé terminé plus de 30 min après sa fin ne sonne plus.
- Sonnerie : son d'alarme par défaut (repli sonnerie puis notification), en boucle, 2 min au plus ; vibration si « Retour haptique » est actif ; canaux silencieux. Ensuite le minuteur reste « terminé » jusqu'à « Arrêter » ou balayage. Plein écran : activité dédiée au-dessus de l'écran verrouillé, sinon notification prioritaire.
- Live Update (Android 16+) : `ProgressStyle` promue, chronomètre décompte, texte court en minutes rafraîchi chaque minute ; avant, notification chronomètre classique.
- Permission de notifications demandée au premier minuteur ; refusée, les minuteurs sonnent quand même mais ne s'affichent pas.
- Pilule « minuteurs » partout sauf en mode cuisine ; elle ouvre une feuille, un minuteur ouvre le mode cuisine de sa recette (aussi `mijote://recipes/<id>/cook` depuis la notification).
- Mode cuisine : ingrédients cochés et micro gardés pendant la session et à la rotation (pas après la mort du processus) ; haptique au changement de page.
- Voix : mots FR et EN quelle que soit la langue (« suivant/next », « précédent/previous/back/retour », « répète/répéter/repeat/again », « minuteur/timer »), premier mot de commande de la phrase. Écoute relancée après chaque résultat ; erreurs : attente 0,5 s doublée jusqu'à 8 s ; la lecture TTS suspend l'écoute. Le bip de certains moteurs n'est pas masqué.

### Planning, courses, rappels, Mago

- Planning : trois repas v1 gardés ; ordre changé par « Monter / Descendre » ; bouton « Générer les courses » ; semaine gardée tant que l'onglet vit. Un jour = date ISO `AAAA-MM-JJ`, formatée par `SimpleDateFormat` (sans desugaring).
- Courses : comme la v1 (`ShoppingMerge`, rayons, cochés en bas, Annuler) ; la ligne entière coche, le crayon édite.
- Rappels : défaut la veille à 20 h (heure pleine suivante si passée) ; texte selon l'étape détectée ; suggestion par snackbar après planification. Effacés par une restauration ou la suppression de la recette ou du repas (l'Annuler d'un repas le rétablit, pas celui d'une recette). `setExactAndAllowWhileIdle` si autorisé, sinon `setAndAllowWhileIdle` ; canal dédié ; tap → la recette ou le planning ; reprogrammés au démarrage et après une mise à jour (un rappel manqué sonne aussitôt).
- Mago : `<queries>` pour le schéma `mago` ; sans appli, dialogue v1 « Mago n'est pas installé » avec partage texte. Depuis une recette : portions affichées, liste « Courses – <recette> ».

### Widget, tuile, raccourcis, mises à jour

- Widget (Glance 1.2.0) : déjeuner jusqu'à 15 h puis dîner (dîner dès le matin sans déjeuner) ; sinon recette au hasard et « Une autre » ; tap → recette, planning ou nouvelle recette. Redessiné à chaque changement, à 15 h et minuit (alarme inexacte) et chaque jour par le système. Couleurs dynamiques (12+), sinon de la marque.
- Tuile : sous-titre « N articles restants » (Android 10+ ; avant « Courses (N) »), rafraîchie à chaque changement ; tap → la liste.
- Raccourcis statiques (`res/xml/shortcuts.xml`) : `mijote://recipes/new`, `mijote://shopping`.
- Mises à jour in-app : au lancement au plus toutes les 6 h (jamais en debug), muette en cas d'échec ; « Plus tard » mémorisé par tag, « Rechercher une mise à jour » rouvre la feuille ; feuille non fermable pendant le téléchargement. Téléchargement depuis github.com et ses hôtes d'assets (redirections vérifiées), SHA-256 du champ `digest` vérifié s'il est publié, APK dans `cache/updates/` supprimé après remise à PackageInstaller. Autorisation d'installer manquante : écran système, reprise au retour.

### Accueil et autorisations

- Deux clés DataStore : `pendingMigration` (résumé de la migration, écrit avec le drapeau « migré », effacé en fin d'accueil) et `introDone`. Migrés : « Mijote passe en natif » (compteurs) puis autorisations ; nouvelle installation : 4 pages puis autorisations ; une préversion sans `introDone` voit l'accueil une fois.
- Une page par autorisation refusée (les autres sont sautées) ; accordée, elle montre sa coche puis passe. Appareil photo jamais demandé (`TakePicture`), d'où « Rien à autoriser ». Une permission déjà refusée ouvre ensuite les réglages de l'appli. Honor/MagicOS : bouton « Lancement des applis » (repli : détails de l'appli).

### Animations et haptique

- Haptique (`ui/common/Haptics.kt`) par `View.performHapticFeedback`, car `HapticFeedbackType` de Compose laisse muet un Android trop ancien : tick = `SEGMENT_TICK` (14+) sinon `CLOCK_TICK` ; bascule = `TOGGLE_ON/OFF` (14+) sinon `CONTEXT_CLICK` ; validation = `CONFIRM` (11+) sinon `LONG_PRESS` ; erreur = `REJECT` (11+) sinon deux `VIRTUAL_KEY` à 110 ms.
- Règles : tick aux onglets, pages de l'accueil, étapes, semaines et déplacements du planning, choix des Réglages ; clic aux cases, favoris, interrupteurs ; validation à l'enregistrement, aux ajouts, à l'envoi Mago, au minuteur lancé, à « Cuisinée » ; double vibration aux échecs (import, collage, enregistrement refusé, ajout vide). Fin de minuteur : vibration d'alarme selon le même réglage.
- « Supprimer les animations » = `ANIMATOR_DURATION_SCALE` à 0 ou `areAnimatorsEnabled()` faux, relu au retour au premier plan (`LocalReduceMotion`) : boucles arrêtées, compteurs, rebonds et transitions instantanés, éléments partagés désactivés. Seules boucles infinies (vapeur, bulles, forme des états vides) en `rememberInfiniteTransition` ; l'accueil n'en a aucune.
- États vides : marmite fumante (recettes, planning, courses, « Avec ce que j'ai », page « Bon appétit ! » où sa forme morphe quand la recette est comptée) ; loupe barrée pour les recherches vides et recettes introuvables.
- Minuteurs : bulles suivant la progression même en pause ; décompte chiffre par chiffre.
- Splash : icône animée (900 ms) à partir d'Android 12, statique avant, plus claire la nuit ; sortie en fondu de 280 ms dès l'appli prête ; reste affiché pendant la migration.
- Transitions : fondu enchaîné entre onglets, axe partagé horizontal ailleurs, suivi par le geste retour prédictif (sauf éditeur modifié, qui garde son `BackHandler`). Éléments partagés : photo et titre carte → détail, titre détail → mode cuisine. Cascade sur les 8 premières cartes au premier affichage.

### APK

- Taille 16,7 Mo → 34,6 Mo, surtout l'OCR natif ; bibliothèques natives compressées (`useLegacyPackaging`, sinon 61 Mo).
- ARM seulement (arm64-v8a, armeabi-v7a) : l'OCR x86 ne servait qu'aux émulateurs.
