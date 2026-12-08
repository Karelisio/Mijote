# Mijote

Carnet de recettes personnel pour Android : 100 % hors ligne, Material You, import depuis le web, mode cuisine, planning de repas, liste de courses et envoi en un geste vers **Mago**.

## Fonctionnalités

- **Recettes** : photo, portions, temps, difficulté, catégorie, tags, source, notes, ingrédients structurés par sections, étapes avec minuteurs détectés automatiquement (« cuire 20 min » → bouton), note sur 5, favoris, compteur « cuisinée X fois ».
- **Portions** : recalcul avec arrondis intelligents (330 g, 1 ½ c. à soupe, 2 ½ œufs…).
- **Import** : lien web (JSON-LD schema.org, microdata, heuristiques Marmiton / 750g / CuisineAZ / blogs), « Partager vers Mijote » depuis le navigateur, texte collé. Écran de vérification, photo téléchargée et compressée localement.
- **Mode cuisine** : plein écran, écran allumé, gros texte, étapes au swipe, ingrédients cochables, commandes vocales (« suivant », « précédent », « répète », « minuteur »), minuteurs multiples qui sonnent même appli fermée (alarme exacte, notification Live Update sur Android 16).
- **Organisation** : recherche plein texte (SQLite FTS5, insensible aux accents), filtres, collections, grille/liste, recette au hasard, « Qu'est-ce que je peux cuisiner ? ».
- **Planning & courses** : planning hebdo, liste générée depuis une recette ou la semaine, quantités fusionnées et converties, regroupées par rayon.
- **Mago** : bouton « Envoyer dans Mago » (recette, planning, liste) via deep link `mago://import`, fusion des doublons, correspondance des catégories, liste cible par défaut, repli en partage texte si Mago est absent.
- **Partage & sauvegarde** : texte formaté ou jolie carte image, export/import `.zip` (JSON + photos), sauvegarde automatique quotidienne (5 dernières conservées).
- **UI** : Material 3, couleurs dynamiques Android 12+ (repli sur couleur de base), thème clair/sombre/système, edge-to-edge, FR/EN, raccourcis d'app (Nouvelle recette, Liste de courses).

## Stack

Vite · React 18 · TypeScript strict · Capacitor 8 (Android) · SQLite (`@capacitor-community/sqlite`, FTS5) · Zustand · React Router · Framer Motion · Vitest.

```
src/
  db/          drivers SQLite (natif + wasm), migrations versionnées, dépôts, données d'exemple
  import/      parseurs d'import (JSON-LD, microdata, heuristiques, texte, lignes d'ingrédients)
  features/    recipes · cooking · planner · shopping · mago · import · backup · settings
  ui/          composants Material 3
  theme/       palette dynamique + styles globaux
  i18n/        fr / en (clés typées)
  config/      unités, rayons, correspondance catégories Mijote → Mago
  platform/    pont natif, images, partage, bouton retour
android/       projet natif (plugin MijoteNative, manifest, raccourcis, signature)
assets/        sources SVG de l'icône et du splash
```

## Développement

Prérequis : Node 22+, JDK 21, Android SDK (API 36) pour le natif.

```bash
npm install
npm run dev            # app dans le navigateur (SQLite wasm, proxy d'import en dev)
npm test               # Vitest
npm run lint && npm run typecheck
```

Sur Android :

```bash
npm run cap:sync       # build web + cap sync android
npx cap open android   # ou : npx cap run android --flavor github
```

Régénérer icônes et splash après modification de `assets/*.svg` :

```bash
npm run assets
```

## Variantes et mises à jour in-app

| Variante | Artefact                 | Mises à jour                                                                                                                                                          |
| -------- | ------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `github` | APK de la GitHub Release | intégrées : au lancement (toutes les 12 h max) et depuis Réglages → Mises à jour, Mijote consulte la dernière release, télécharge l'APK et ouvre l'installeur Android |
| `play`   | AAB pour Google Play     | gérées par le Play Store (pas de permission `REQUEST_INSTALL_PACKAGES`)                                                                                               |

Au premier update, Android demande d'autoriser Mijote à « installer des applications inconnues » ; l'app y renvoie puis reprend l'installation. L'APK est signé avec la même clé à chaque release, condition pour qu'Android accepte la mise à jour.

## Intégration Mago

Mijote ouvre `mago://import?data=<payload>` où `payload` est du JSON encodé en **base64url** (UTF-8, sans padding) :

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

- `listName` est omis si aucune liste par défaut n'est réglée dans Mijote.
- `quantity` peut être `null` (« sel »), `unit` est un libellé lisible (« g », « c. à soupe »).
- Correspondance rayons → catégories Mago : `src/config/magoCategories.ts`.
- Côté Mago, déclarer un intent-filter `VIEW` sur le schéma `mago` / hôte `import` et décoder `data`.

## Release

La version (`versionName` / `versionCode`) est dérivée du tag git `vX.Y.Z` (`1.2.3` → `10203`).

### 1. Clé de signature (une seule fois)

```bash
keytool -genkeypair -v -keystore mijote-release.jks -alias mijote \
  -keyalg RSA -keysize 4096 -validity 10000
base64 -w0 mijote-release.jks > mijote-release.jks.b64   # macOS : base64 -i mijote-release.jks
```

Conservez le `.jks` et ses mots de passe en lieu sûr (hors du dépôt) : sans eux, impossible de publier une mise à jour.

### 2. Secrets GitHub (Settings → Secrets and variables → Actions)

| Secret                      | Valeur                              |
| --------------------------- | ----------------------------------- |
| `ANDROID_KEYSTORE_BASE64`   | contenu de `mijote-release.jks.b64` |
| `ANDROID_KEYSTORE_PASSWORD` | mot de passe du keystore            |
| `ANDROID_KEY_ALIAS`         | `mijote`                            |
| `ANDROID_KEY_PASSWORD`      | mot de passe de la clé              |

### 3. Publier

```bash
git tag v1.0.0 && git push --tags
```

Le workflow `release.yml` lance lint, format et tests, construit l'APK et l'AAB signés et crée la GitHub Release avec le changelog des commits depuis la version précédente. Il peut aussi être lancé manuellement (Actions → Release → Run workflow) avec une version `vX.Y.Z` obligatoire : si le tag existe, c'est ce tag qui est reconstruit ; sinon la branche choisie est construite et le tag est créé sur ce commit par la release (pas besoin de pousser le tag). Les fichiers d'une release déjà publiée ne sont jamais remplacés.

`ci.yml` tourne sur chaque push/PR : lint, format, typecheck, tests, build web et build Android debug.

## Choix de la v2

- Base Room : Room 3 (`androidx.room3` 3.0.3, dernière stable) avec le pilote SQLite embarqué ; fichier `mijote.db`, schéma v1 colonne pour colonne (exporté dans `app/schemas/`). Seules différences imposées par Room : clés primaires `NOT NULL` et `UNIQUE` des tags sous forme d'index unique nommé `idx_tags_name` (même collation NOCASE).
- Recherche : FTS4 (unicode61, `remove_diacritics=2`) sur le texte normalisé, requête `mot1* mot2*` ; le classement bm25 de v1 (poids 10/3/5) est recalculé à partir de `matchinfo`. L'index n'est jamais migré, il est reconstruit.
- Migration v1 : la transaction de copie écrit aussi `legacyMigratedAt` dans `app_meta` ; si l'appli est tuée avant le drapeau, la copie n'est jamais refaite (des données modifiées depuis ne peuvent pas être écrasées par l'ancien fichier).
- Migration v1 : les clés étrangères sont désactivées pendant la copie (copie exacte, même avec une ligne orpheline) ; `sqlite_sequence` n'est pas copiée (SQLite la recalcule à l'insertion).
- Migration v1 : `user_version` 0 ou supérieur à 3 est un échec explicite ; si un `.bak` existe déjà, le fichier est renommé `.bak.1`, `.bak.2`…
- Réglages : couleur de base par défaut `#9A4A1C` pour une nouvelle installation ; une valeur migrée de v1 est gardée telle quelle (y compris l'ancien défaut `#B5562A`). Un champ illisible prend sa valeur par défaut, les autres sont gardés.
- Première installation : les recettes d'exemple sont créées au démarrage si `seeded` est absent (échec non bloquant, comme v1) ; leurs photos sont des JPEG 800×600 pré-rendus dans les assets.
- Échec de migration : l'export s'appelle `mijote-export-AAAA-MM-JJ.zip`.
- Sauvegardes : les zips v2 portent `schemaVersion` 3 (lisibles par v1) ; à la lecture, un champ absent prend sa valeur par défaut ; à la restauration, un article de courses en double remplace le précédent (v1 échouait).
- Logique métier (jalon 3) : portage Kotlin pur de `src/import`, `src/config`, des parties pures de `src/features` et de `src/lib`, `src/app/deepLink.ts` ; sorties vérifiées identiques à la v1 sur les cas de test et sur ~12 000 entrées comparées (lignes d'ingrédients, minuteurs, durées, rayons, portions, textes, pages HTML).
- Import HTML : Jsoup (1.24.1) remplace `DOMParser` ; `textContent` du DOM est reproduit (pas `text()` de Jsoup, qui normalise), `[itemprop~="x"]` est un test de mot (le `~=` de Jsoup est une regex) et les sélections ne portent que sur les descendants, comme `querySelectorAll`. Les regex suivent la sémantique JS (`\s`, `\d`, `\b`, `.`, `$`) quel que soit le moteur (ICU sur Android).
- URL relatives résolues avec `java.net.URL` (et non l'URL WHATWG) : seules différences, une espace n'est pas encodée et un hôte nu ne reçoit pas de « / » final.
- Mises à jour : `compareVersions` classe une prerelease avant sa version (`2.0.0-rc.1` < `2.0.0`), la v1 les jugeait égales.
- Mago : le JSON est octet pour octet celui de la v1 ; `listName`, ajouté après coup par la v1, y vient en dernier (après `items`).
- Réseau d'import (jalon 5) : le domaine fournit l'interface `PageFetcher` (en-têtes et délais de la v1), `importFromUrl` (https d'abord), le décodage du charset (BOM, puis `Content-Type`, puis `<meta charset>`, sinon UTF-8) et le tri lien/texte d'un partage ; les 3 tests v1 de `fetchText` (client HTTP) sont portés sur `OkHttpPageFetcher` (MockWebServer).
- Textes : unités, rayons et catégories Mago restent des tables FR/EN du domaine ; les libellés d'UI du partage texte (`recipeToText`, `draftsToText`) sont passés en paramètre depuis `strings.xml`, d'où le test v1 des pluriels reporté aux écrans. Planning : un jour est sa date ISO `AAAA-MM-JJ` ; `formatDay` (formatage localisé) viendra avec l'écran.
- Écrans recettes (jalon 4) : un ViewModel par écran, état en `StateFlow` relu dans Room à chaque modification des tables concernées (`InvalidationTracker.createFlow`) ; DI par `AppContainer` (`RecipeRepository`, `ImageStore`).
- Liste : tri ajouté (plus récentes — ordre v1 —, titre, note, temps), non mémorisé ; « Plus récentes » garde l'ordre de pertinence pendant une recherche. Le reste (recherche, filtres, portée) vit le temps de l'écran, comme en v1.
- Photos : JPEG 1600 px max, qualité 82 (`compressImage` v1), orientation EXIF appliquée, `filesDir/images/<uuid>.jpg` en chemin relatif. La photo remplacée est supprimée à l'enregistrement si aucune autre recette (doublon) ne l'utilise ; celle d'une recette supprimée l'est quand le délai « Annuler » est écoulé ; les orphelines de plus de 24 h sont nettoyées au démarrage comme en v1.
- Éditeur : réordonnancement des ingrédients (dans leur section) et des étapes par boutons Monter/Descendre (le glisser-déposer v1 des étapes n'est pas repris) ; un nouveau clic sur la difficulté sélectionnée la retire ; suggestions de tags = tags existants commençant par le mot en cours.
- « Qu'est-ce que je peux cuisiner ? » : ingrédients saisis gardés jusqu'à la fermeture de l'appli, comme v1. Icônes : Material Symbols Rounded en vecteurs (`res/drawable/ic_*.xml`), icônes de catégorie revues (gâteau, œuf, pain…).
- Import (jalon 5) : `OkHttpPageFetcher` (OkHttp 5.5.1) avec les en-têtes et délais v1 (connexion 15 s, lecture 20 s) ; limite ajoutée (la v1 n'en avait pas) : 10 Mo par page, 20 Mo par photo, au-delà « Impossible de charger la page ». L'écran garde les onglets v1 Parcourir / Lien / Texte et ajoute Photo ; le texte lu sur une photo passe dans l'onglet Texte puis est analysé comme un texte collé.
- Navigateur intégré : écran Compose (WebView) au lieu d'une activité ; barre du haut titre + domaine (comme v1, sans saisie d'adresse), retour/suivant/recharger en bas ; bouton « Importer cette recette » toujours disponible, déplié quand la page déclare une recette (détection v1). Un lien http est rouvert en https ; JavaScript activé pour les sites mais aucun pont JS, ni accès fichiers/contenus. Après rotation, la page courante est rechargée (l'historique du WebView n'est pas conservé).
- OCR : ML Kit `text-recognition` 16.0.1 (modèle latin embarqué, hors ligne, sans Play Services) ; image réduite à 2048 px avant lecture ; blocs et lignes dans l'ordre rendu par ML Kit, une ligne par ligne reconnue.
- Vérification : la photo de la page (og:image / image JSON-LD) n'est téléchargée qu'en https ; elle est supprimée si la vérification est quittée sans l'enregistrer (la v1 la laissait au nettoyage des orphelines). Partage entrant et liens mijote:// : attendus dans `PendingImport` tant que le démarrage (et, au premier lancement, l'accueil) n'est pas terminé ; un lien d'un chemin inconnu ouvre les recettes.
- Taille de l'APK : 16,7 Mo → 34,6 Mo, surtout la bibliothèque native d'OCR (~17 Mo compressée pour les 4 ABI) ; les bibliothèques natives sont désormais compressées dans l'APK (`useLegacyPackaging`, sinon 61 Mo).
- APK limité aux architectures ARM (arm64-v8a, armeabi-v7a) : la bibliothèque OCR x86 alourdissait l'APK pour les seuls émulateurs.
- Minuteurs (jalon 6) : modèle pur `domain/Timers.kt` sur l'horloge murale (`currentTimeMillis`, comme v1 et `setAlarmClock`), enregistré à chaque changement dans `filesDir/timers.json` (fichier JSON écrit atomiquement, lu de façon synchrone au démarrage du processus — une alarme ou un redémarrage peut en être le premier point d'entrée —, plutôt que DataStore). Libellé = « Étape N · durée » + titre de la recette ; ids jamais réutilisés ; « +1 min » sur un minuteur terminé le relance pour 1 minute (v1 : durée cumulée).
- Service de premier plan `specialUse` actif tant qu'un minuteur tourne **ou est en pause** (sa notification garde les actions Reprendre/+1 min/Arrêter) ou qu'une alarme sonne ; une notification par minuteur (pas de résumé groupé). Le service n'est pas redémarré par le système (`START_NOT_STICKY`) : ce sont les alarmes et la reprise au démarrage du processus (`MijoteApp`, `BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`) qui font foi.
- Alarme : exacte (`setAlarmClock`, icône réveil dans la barre d'état) si les alarmes exactes sont autorisées, sinon `setAndAllowWhileIdle` (quelques minutes de retard possibles en veille) ; pas d'invite dans le mode cuisine (page « Alarmes exactes » de l'accueil et Réglages → Autorisations). Un minuteur trouvé terminé plus de 30 min après sa fin (téléphone éteint) ne sonne plus, il est seulement marqué terminé.
- Sonnerie : son d'alarme par défaut (repli sonnerie puis notification) sur le flux alarme, en boucle, 2 min au plus ; vibration en boucle si « Retour haptique » est activé. Les canaux de notification sont silencieux (le son vient du lecteur). Après 2 min, le minuteur reste « terminé » dans la liste et la notification reste affichée ; « Arrêter » (ou balayer la notification) le ferme. Plein écran : petite activité dédiée au-dessus de l'écran verrouillé (bouton Arrêter seul), sinon notification prioritaire.
- Live Update (Android 16+) : `NotificationCompat.ProgressStyle` (core 1.19.1) promue, chronomètre décompte, texte court = minutes restantes (« 12 min », « <1 min », l'horloge en pause) rafraîchi à chaque minute avec la barre de progression ; avant Android 16, notification chronomètre décompte classique.
- Permission de notifications demandée au premier minuteur lancé (une fois par lancement) ; refusée, les minuteurs sonnent quand même (lecteur + alarme) mais ne s'affichent pas.
- Pilule « minuteurs » : en bas à gauche dans toute l'appli sauf en mode cuisine ; elle ouvre la liste des minuteurs (feuille), un appui sur un minuteur ouvre le mode cuisine de sa recette (v1 : ouverture directe du mode cuisine). Le lien `mijote://recipes/<id>/cook` (notification) ouvre aussi le mode cuisine, aux portions de la recette.
- Mode cuisine : une page « Bon appétit ! » après la dernière étape (comme v1) ; ingrédients cochés et micro gardés pendant la session et à la rotation (pas après la mort du processus) ; haptique au changement de page si le réglage est actif.
- Commandes vocales : mots reconnus en français et en anglais quelle que soit la langue de l'appli (« suivant/next », « précédent/previous/back/retour », « répète/répéter/repeat/again », « minuteur/timer »), premier mot de commande de la phrase. Écoute redémarrée après chaque résultat ; silence = relance immédiate, autres erreurs = attente 0,5 s doublée jusqu'à 8 s. La lecture d'une étape (TTS) suspend l'écoute. Le bip de début d'écoute de certains moteurs n'est pas masqué.
- Planning (jalon 7) : les trois repas de la v1 (petit-déjeuner, déjeuner, dîner) sont gardés, les données v1 en contiennent ; ordre d'un même jour et repas changé par « Monter / Descendre » (menu du repas, nouveau) ; bouton flottant « Générer les courses » (libellé v1) ; semaine affichée gardée tant que l'onglet vit. Jours formatés avec `SimpleDateFormat` (`formatDay`), sans desugaring de `java.time`.
- Courses : comme la v1 (fusion et conversion `ShoppingMerge`, rayons, cochés en bas, Annuler) ; badge du nombre d'articles restants sur l'onglet ; la ligne entière coche, le crayon ouvre l'édition.
- Mago : `<queries>` pour le schéma `mago` ; le lien `mago://import?data=` est ouvert s'il a une appli, sinon le dialogue v1 « Mago n'est pas installé » propose le partage texte. Depuis une recette : bouton « Mago » (portions affichées), titre « Courses – <recette> ».
- Carte image : port Canvas Android de `shareCard.ts` (1080×1350, polices système serif/sans, couleurs du thème courant), PNG dans `cache/share/` partagé par FileProvider.
- Sauvegarde auto : WorkManager 2.12.0, travail périodique d'un jour (contrainte : stockage non saturé), lancé une fois le démarrage terminé ; le travail attend la migration v1 avant `runAutoBackupIfDue()` (la v1 la faisait au lancement). Écran « Sauvegardes » (Réglages) : export SAF `mijote-AAAA-MM-JJ.zip`, import SAF avec confirmation et copie de sécurité, sauvegarde immédiate, restauration et partage (copie dans `cache/share/`) des sauvegardes locales, v1 comprises.
- Rappels de préparation (nouveau) : table Room `prep_reminders` (base Room version 2, `AutoMigration` 1→2, tables v1 inchangées, clé étrangère vers `meal_plan` en cascade). Ils ne sont pas exportés (format zip v1 intact) : une restauration, la suppression d'une recette ou de son repas les efface (l'Annuler d'un repas retiré le rétablit avec son rappel, pas celui d'une recette). Défaut : la veille à 20 h (heure pleine suivante si c'est passé) ; texte selon l'étape détectée (décongeler → « Sortir la viande du congélo », mariner, tremper, une nuit / la veille) ; suggestion par snackbar après avoir planifié une telle recette (depuis la recette : un geste programme le rappel par défaut). Alarme `setExactAndAllowWhileIdle` si autorisée, sinon `setAndAllowWhileIdle` ; notification sur un canal dédié, tap → la recette (`mijote://recipes/<id>`) ou le planning ; un rappel affiché est supprimé ; reprogrammés par `TimerRestoreReceiver` au démarrage du téléphone et après une mise à jour (un rappel manqué sonne alors aussitôt).
- Tuile « Liste de courses » : tuile active, sous-titre « N articles restants » (Android 10+ ; avant, libellé « Courses (N) »), rafraîchie à chaque changement de la liste ; tap → la liste.
- Haptique (jalon 9) : `ui/common/Haptics.kt` passe par `View.performHapticFeedback` (constantes `HapticFeedbackConstants`), car le `HapticFeedbackType` de Compose transmet la constante telle quelle (un Android trop ancien reste muet) : tick = `SEGMENT_TICK` (14+) sinon `CLOCK_TICK` ; bascule = `TOGGLE_ON/OFF` (14+) sinon `CONTEXT_CLICK` ; validation = `CONFIRM` (11+) sinon `LONG_PRESS` ; erreur = `REJECT` (11+) sinon deux `VIRTUAL_KEY` espacés de 110 ms. Règles : tick au changement d'onglet (barre de navigation, onglets de l'import), de page (accueil) et d'étape (mode cuisine), aux semaines et déplacements du planning et aux choix des Réglages ; clic net aux cases (ingrédients en cuisine, courses), favoris et interrupteurs ; validation à l'enregistrement d'une recette (import compris), aux ajouts, à l'envoi Mago, au minuteur lancé, à « Cuisinée » ; double vibration à l'import échoué, au collage impossible, à l'enregistrement refusé (titre manquant ou erreur) et aux ajouts vides. Fin de minuteur : vibration d'alarme existante (`AlarmRinger`), selon le même réglage.
- Animations (jalon 9) : « Supprimer les animations » = `ANIMATOR_DURATION_SCALE` à 0 ou `ValueAnimator.areAnimatorsEnabled()` faux (économiseur d'énergie), relu à chaque retour au premier plan ; fourni par le thème (`LocalReduceMotion`). Alors : boucles arrêtées (vapeur, bulles, forme des états vides), compteurs, traits barrés, rebonds et transitions de navigation instantanés, éléments partagés désactivés. Les seules boucles infinies (vapeur, bulles, rotation lente de la forme des états vides) utilisent `rememberInfiniteTransition`, que les tests Compose suspendent.
- États vides : la marmite fumante remplace l'icône pour les recettes, le planning, les courses et « Avec ce que j'ai » ; la loupe barrée reste pour les recherches sans résultat et les recettes introuvables. La page « Bon appétit ! » du mode cuisine montre aussi la marmite (sa forme morphe de cookie en soleil quand la recette est comptée).
- Minuteurs : les bulles suivent la progression même quand le minuteur est en pause (l'anneau ne connaît que la progression, signature inchangée) ; le décompte défile chiffre par chiffre.
- Splash : icône animée (`splash_animated.xml`, 900 ms) à partir d'Android 12 seulement (`values-v31`) ; avant, l'icône statique `splash_icon.xml` (la v1 n'animait rien), toutes deux aux couleurs plus claires la nuit (`values-night/colors.xml`). Sortie : fondu de 280 ms et léger grossissement de l'icône, aussitôt l'appli prête (on n'attend pas la fin de l'animation de l'icône) ; pendant la migration v1 le splash reste affiché comme avant.
- Transitions : entre onglets un fondu enchaîné (fade through), ailleurs un axe partagé horizontal (glissement d'un huitième d'écran + fondu), inversé au retour et suivi par le geste retour prédictif (transitions pop du NavHost) ; l'éditeur avec des modifications garde son `BackHandler` (le geste n'anime pas alors). Éléments partagés : photo (coins de la carte → plein écran) et titre carte → détail, titre détail → mode cuisine. Cascade d'apparition sur les 8 premières cartes, au premier affichage de la liste seulement.
- Libellés des rayons : passés du domaine (`AISLE_LABELS` FR/EN) aux ressources `aisle_*` ; le domaine garde les emojis (`AISLE_EMOJI`). Boutons Monter/Descendre de l'éditeur : 48 dp (lignes d'ingrédients plus hautes).
- Accueil (jalon 8) : deux clés DataStore, `pendingMigration` (résumé de la migration v1, écrit avec le drapeau « migré », effacé à la fin de l'accueil) et `introDone`. Migrés : écran « Mijote passe en natif » (compteurs) puis autorisations ; nouvelle installation : 4 pages (recettes, import, mode cuisine, planning/courses/Mago) puis autorisations. Une préversion v2 antérieure (sans `introDone`) voit l'accueil une fois. Animations toutes finies (aucune boucle infinie).
- Autorisations : une page par autorisation refusée au début de l'accueil (les autres sont sautées) ; accordée, la page montre sa coche puis passe seule. Appareil photo jamais demandé : Mijote passe par l'appli Appareil photo (`TakePicture`), sans permission CAMERA, d'où « Rien à autoriser » dans Réglages. Une permission d'exécution déjà demandée une fois depuis l'écran ouvre ensuite les réglages de l'appli (le système ne montre plus son dialogue après deux refus). Honor/MagicOS : texte et bouton « Lancement des applis » (repli : détails de l'appli).
- Langue : `AppCompatDelegate.setApplicationLocales` (AppCompat 1.8.0 ; `MainActivity` étend `AppCompatActivity`, thèmes `Theme.AppCompat.*`, `AppLocalesMetadataHolderService` avant Android 13) et `locales_config.xml` (fr, en) pour le réglage système d'Android 13+. La langue du système fait foi : le réglage la suit à chaque lancement, sauf au lancement qui a migré la v1 (la langue v1 est appliquée). Avant Android 13, les textes produits hors activité (notifications, widget) restent dans la langue du téléphone.
- Réglages : couleur de base = `#9A4A1C` puis les 6 pastilles v1, proposées quand les couleurs dynamiques sont coupées ou absentes (< Android 12) ; « Recettes d'exemple » (v1) ajoute les 3 recettes à chaque appui ; « Code source » ouvre le dépôt GitHub.
- Mises à jour in-app : vérification au lancement au plus toutes les 6 h (jamais en build debug), muette en cas d'échec ; « Rechercher une mise à jour » ouvre la feuille même après « Plus tard ». « Plus tard » (ou feuille balayée) est mémorisé par tag ; feuille non fermable pendant le téléchargement. Téléchargement depuis github.com puis les hôtes d'assets GitHub (chaque redirection vérifiée), SHA-256 du champ `digest` vérifié quand GitHub le publie, APK dans `cache/updates/` supprimé après remise à PackageInstaller (session complète, confirmation système). Autorisation d'installer manquante : écran système, reprise à ON_RESUME.
- Widget « Repas du jour » (Glance 1.2.0) : déjeuner jusqu'à 15 h puis dîner (le dîner dès le matin sans déjeuner prévu) ; sinon une recette au hasard et « Une autre » (choix gardé par widget) ; tap → la recette, le planning (repas libre) ou une nouvelle recette. Redessiné à chaque changement du planning ou des recettes, à 15 h et à minuit (alarme inexacte, sans permission) et chaque jour par le système. Couleurs dynamiques (12+), sinon celles de la marque.
- Raccourcis d'appli statiques (`res/xml/shortcuts.xml`) : Nouvelle recette → `mijote://recipes/new`, Courses → `mijote://shopping`.
