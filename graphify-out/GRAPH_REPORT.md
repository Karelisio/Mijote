# Graph Report - Mijote  (2026-12-08)

## Corpus Check
- 191 files · ~92,929 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 29 file(s) not represented in the graph (top: .xml 19, (none) 3, .properties 2)

## Summary
- 1582 nodes · 4704 edges · 93 communities (66 shown, 27 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 86 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b6f643e1`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PlannerPage.tsx
- App.tsx
- backup.ts
- wasm.ts
- devDependencies
- editorModel.ts
- dependencies
- MijoteNavHost.kt
- seed.ts
- sendToMago.ts
- actions.ts
- compilerOptions
- store/recipes.ts
- repos/recipes.ts
- i18n/index.ts
- heuristics.ts
- main.tsx
- merge.ts
- jsonld.ts
- microdata.ts
- import/index.ts
- update.ts
- gen-icons.mjs
- MijoteDao
- format.ts
- AppContainer.kt
- Theme.kt
- Icon
- ImportReviewPage.tsx
- compilerOptions
- store.ts
- timerDetect.ts
- textParser.ts
- scripts
- release
- BackupTest.kt
- MainActivity.kt
- Mijote
- BackupData.kt
- env
- shareCard.ts
- MijoteNativePlugin
- with
- TopLevel
- steps
- vitest
- android.yml
- on
- Recipes.kt
- @capacitor/cli
- .prettierrc.json
- tsconfig.json
- RecipeDetailPage.tsx
- LegacyMigrationTest
- Settings.kt
- sampleRecipes
- SettingsPage.tsx
- LegacyMigrationTest.kt
- react
- LegacyMigrator.kt
- CookingPage.tsx
- BackupTest
- timers.ts
- images.ts
- StartupTest.kt
- package.json
- startup.ts
- useNativeIntegration
- eslint.config.js
- BrowsePanel.tsx
- openNativeDb
- settings.ts
- share.ts
- saveImage
- Text.kt

## God Nodes (most connected - your core abstractions)
1. `MijoteDao` - 73 edges
2. `useT()` - 56 edges
3. `t()` - 52 edges
4. `Icon()` - 49 edges
5. `react` - 45 edges
6. `RecipeDetailPage()` - 42 edges
7. `Button()` - 40 edges
8. `db()` - 40 edges
9. `snackbar()` - 35 edges
10. `SettingsPage()` - 33 edges

## Surprising Connections (you probably didn't know these)
- `Architecture (`app/src/main/java/com/karelisio/mijote/`)` --references--> `AppContainer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/mijote/AppContainer.kt
- `Architecture (`app/src/main/java/com/karelisio/mijote/`)` --references--> `MijoteApp`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/mijote/MijoteApp.kt
- `copyInto()` --calls--> `List`  [INFERRED]
  app/src/main/java/com/karelisio/mijote/data/legacy/LegacyMigrator.kt → app/src/main/java/com/karelisio/mijote/data/settings/Settings.kt
- `populatedDb()` --calls--> `mergeDrafts()`  [EXTRACTED]
  tests/features/backup.test.ts → src/features/shopping/merge.ts
- `populatedDb()` --calls--> `seedSampleRecipes()`  [EXTRACTED]
  tests/features/backup.test.ts → src/db/seed.ts

## Import Cycles
- None detected.

## Communities (93 total, 27 thin omitted)

### Community 0 - "PlannerPage.tsx"
Cohesion: 0.16
Nodes (28): framer-motion, MealSlot, AddToPlanSheet(), label(), PlannerPage(), SLOTS, CookWithPage(), add() (+20 more)

### Community 1 - "App.tsx"
Cohesion: 0.11
Nodes (33): react-router-dom, App(), CookingPage, CookWithPage, ImportPage, ImportReviewPage, PageFallback(), PlannerPage (+25 more)

### Community 2 - "backup.ts"
Cohesion: 0.13
Nodes (27): jszip, MealPlanEntry, backupNow(), base64ToBytes(), createZip(), exportBackup(), importBackupFile(), listBackups() (+19 more)

### Community 3 - "wasm.ts"
Cohesion: 0.09
Nodes (12): open(), createDriver(), enqueue(), written(), RawDb, Row, SqlValue, loadModule() (+4 more)

### Community 4 - "devDependencies"
Cohesion: 0.09
Nodes (22): devDependencies, @capacitor/assets@^3.0.5, eslint@^9.39.5, jsdom@^30.1.1, @material-symbols/svg-400@^0.47.5, prettier@^3.9.9, @types/node@^22.20.4, @types/react-dom@^18.3.7 (+14 more)

### Community 5 - "editorModel.ts"
Cohesion: 0.17
Nodes (17): Ingredient, IngredientData, Recipe, EditIngredient, EditSection, emptyState(), ingredientFromText(), recipeFromState() (+9 more)

### Community 6 - "dependencies"
Cohesion: 0.08
Nodes (25): dependencies, @capacitor/android@^8.5.2, @capacitor/app@^8.1.1, @capacitor/camera@^8.2.4, @capacitor-community/sqlite@^8.1.1, @capacitor/core@^8.5.2, @capacitor/haptics@^8.0.2, @capacitor/local-notifications@^8.3.1 (+17 more)

### Community 8 - "seed.ts"
Cohesion: 0.15
Nodes (21): init(), DbDriver, Sql, getMeta(), setMeta(), getUserVersion(), LATEST_VERSION, migrate() (+13 more)

### Community 9 - "sendToMago.ts"
Cohesion: 0.17
Nodes (16): Aisle, AISLES, compiled, RULES, MAGO_CATEGORY_BY_AISLE, MAGO_DEFAULT_CATEGORY, MAGO_IMPORT_URL, MAGO_PACKAGE (+8 more)

### Community 10 - "actions.ts"
Cohesion: 0.14
Nodes (22): collectionIdsForRecipe(), listMeals(), map(), removeMeal(), restoreMeal(), Row, updateMeal(), markCooked() (+14 more)

### Community 11 - "compilerOptions"
Cohesion: 0.08
Nodes (23): compilerOptions, allowImportingTsExtensions, baseUrl, jsx, lib, module, moduleDetection, moduleResolution (+15 more)

### Community 12 - "store/recipes.ts"
Cohesion: 0.13
Nodes (22): collectionMembership(), deleteCollection(), listCollections(), renameCollection(), SeedRecipe, Category, Collection, DIFFICULTIES (+14 more)

### Community 13 - "repos/recipes.ts"
Cohesion: 0.14
Nodes (22): createCollection(), setRecipeCollections(), addMeal(), assembleRecipe(), buildFtsQuery(), CHILD_QUERIES, deleteRecipe(), hasFts() (+14 more)

### Community 14 - "i18n/index.ts"
Cohesion: 0.15
Nodes (12): State, en, fr, DeepWiden, Dict, DICTS, Leaf, Paths (+4 more)

### Community 15 - "heuristics.ts"
Cohesion: 0.27
Nodes (19): addToSection(), cleanSubName(), contentRoot(), emptyRecipe(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics() (+11 more)

### Community 16 - "main.tsx"
Cohesion: 0.17
Nodes (7): ErrorBoundary, StartupError(), resetDb(), boot(), hideSplash(), root, installRipple()

### Community 17 - "merge.ts"
Cohesion: 0.22
Nodes (15): guessAisle(), CookMatch, frequentIngredients(), matches(), matchRecipes(), STAPLES, addQuantities(), compatible() (+7 more)

### Community 18 - "jsonld.ts"
Cohesion: 0.24
Nodes (18): extractDurations(), extractImageUrl(), extractIngredientLines(), extractServings(), extractSteps(), findRecipeNode(), JsonRecord, mapNode() (+10 more)

### Community 19 - "microdata.ts"
Cohesion: 0.25
Nodes (11): normalizeText(), CATEGORY_KEYWORDS, guessCategoryFromTitle(), mapCategory(), TITLE_KEYWORDS, belongsToScope(), extractMicrodata(), extractServingsFromText() (+3 more)

### Community 20 - "import/index.ts"
Cohesion: 0.20
Nodes (13): abortError(), base64ToBlob(), fetchBinary(), FetchOptions, fetchText(), isSuccess(), isTimeout(), proxiedUrl() (+5 more)

### Community 21 - "update.ts"
Cohesion: 0.20
Nodes (16): @capacitor/preferences@^8.0.1, zustand@^5.0.15, @capacitor/preferences, zustand, cleanNotes(), compareVersions(), GithubAsset, isGithubDownloadUrl() (+8 more)

### Community 22 - "gen-icons.mjs"
Cohesion: 0.12
Nodes (8): base, body, NAMES, out, require, appVersion, devFetchProxy(), pkg

### Community 23 - "MijoteDao"
Cohesion: 0.05
Nodes (22): collectBackupData(), restoreBackupData(), AppMetaEntity, CollectionEntity, CollectionMember, CollectionRecipeEntity, IngredientEntity, MealPlanEntity (+14 more)

### Community 24 - "format.ts"
Cohesion: 0.34
Nodes (11): getUnit(), recipeToText(), clean(), formatQuantity(), FRACTIONS, metricDisplayUnit(), metricStep(), roundSmart() (+3 more)

### Community 25 - "AppContainer.kt"
Cohesion: 0.07
Nodes (14): AppContainer, StartupState, Failed, Migrating, Ready, MijoteApp, Architecture (`app/src/main/java/com/karelisio/mijote/`), Commandes (+6 more)

### Community 26 - "Theme.kt"
Cohesion: 0.14
Nodes (3): MijoteTheme(), parseSeedColor(), seedColorScheme()

### Community 27 - "Icon"
Cohesion: 0.21
Nodes (16): AddMealSheet(), add(), EditState, totalMinutes(), RecipeCard, heroFor(), Props, RecipeForm() (+8 more)

### Community 28 - "ImportReviewPage.tsx"
Cohesion: 0.23
Nodes (15): ImportedRecipe, ImportPage(), analyzeText(), analyzeUrl(), browse(), done(), paste(), stillHere() (+7 more)

### Community 29 - "compilerOptions"
Cohesion: 0.13
Nodes (14): compilerOptions, allowImportingTsExtensions, lib, module, moduleDetection, moduleResolution, noEmit, skipLibCheck (+6 more)

### Community 30 - "store.ts"
Cohesion: 0.25
Nodes (15): deleteShoppingItems(), listShopping(), map(), parseTitles(), replaceShopping(), Row, setChecked(), upsertShoppingItems() (+7 more)

### Community 31 - "timerDetect.ts"
Cohesion: 0.20
Nodes (12): DetectedTimer, detectTimers(), EXTRA_RE, extraSeconds(), HOURS, MAIN_RE, MINUTES, NOT_A_WORD (+4 more)

### Community 32 - "textParser.ts"
Cohesion: 0.14
Nodes (20): HOUR_RE, ISO_NUM, ISO_RE, MINUTE_RE, parseDuration(), parseHumanDuration(), parseIsoDuration(), toNumber() (+12 more)

### Community 33 - "scripts"
Cohesion: 0.15
Nodes (13): scripts, assets, build, cap:sync, dev, format, format:check, icons:gen (+5 more)

### Community 34 - "release"
Cohesion: 0.18
Nodes (12): name, permissions, runs-on, jobs, build, release, contents, if (+4 more)

### Community 35 - "BackupTest.kt"
Cohesion: 0.13
Nodes (3): parseLegacySettings(), SettingsTest, MainActivityTest

### Community 37 - "Mijote"
Cohesion: 0.17
Nodes (11): 1. Clé de signature (une seule fois), 2. Secrets GitHub (Settings → Secrets and variables → Actions), 3. Publier, Choix de la v2, Développement, Fonctionnalités, Intégration Mago, Mijote (+3 more)

### Community 38 - "BackupData.kt"
Cohesion: 0.06
Nodes (18): BackupArchive, BackupCollection, BackupError, Code, Corrupted, Invalid, Newer, SafetyFailed (+10 more)

### Community 39 - "env"
Cohesion: 0.22
Nodes (9): ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, BRANCH, GH_TOKEN, PREV, TAG (+1 more)

### Community 40 - "shareCard.ts"
Cohesion: 0.27
Nodes (10): tr(), cssVar(), drawPot(), loadImage(), renderRecipeCard(), tr(), roundRect(), wrap() (+2 more)

### Community 42 - "with"
Cohesion: 0.25
Nodes (8): with, cache-read-only, distribution, fetch-depth, if-no-files-found, java-version, name, path

### Community 43 - "TopLevel"
Cohesion: 0.29
Nodes (5): TopLevel, Planning, Recipes, Settings, Shopping

### Community 44 - "steps"
Cohesion: 0.43
Nodes (7): steps, steps, id, if, name, run, uses

### Community 45 - "vitest"
Cohesion: 0.11
Nodes (19): vitest, aliasMap, byKey, resolveUnit(), UNIT_ALIASES_LONGEST_FIRST, UnitDef, UnitKind, UNITS (+11 more)

### Community 46 - "android.yml"
Cohesion: 0.33
Nodes (5): concurrency, cancel-in-progress, group, name, permissions

### Community 47 - "on"
Cohesion: 0.33
Nodes (6): on, pull_request, push, workflow_dispatch, branches, tags-ignore

### Community 48 - "Recipes.kt"
Cohesion: 0.09
Nodes (18): BackupData, bm25(), ftsRow(), parseTitles(), titlesJson(), toDomain(), toEntity(), Collection (+10 more)

### Community 49 - "@capacitor/cli"
Cohesion: 0.50
Nodes (3): config, @capacitor/cli@^8.5.2, @capacitor/cli

### Community 51 - ".prettierrc.json"
Cohesion: 0.50
Nodes (3): printWidth, singleQuote, trailingComma

### Community 58 - "RecipeDetailPage.tsx"
Cohesion: 0.15
Nodes (35): AISLE_LABELS, getRecipe(), CookingPage(), go(), onSwipe(), startStepTimer(), draftsToText(), MagoDialogState (+27 more)

### Community 60 - "Settings.kt"
Cohesion: 0.09
Nodes (13): LanguagePref, En, Fr, System, RecipeView, Grid, List, Settings (+5 more)

### Community 61 - "sampleRecipes"
Cohesion: 0.13
Nodes (7): I, newId(), sampleRecipes(), SeedRecipe, SeedSection, MijoteDaoTest, TextTest

### Community 62 - "SettingsPage.tsx"
Cohesion: 0.16
Nodes (21): CATEGORIES, CollectionsSheet(), RecipeCollectionsSheet(), filterRecipes(), FiltersSheet(), TIMES, BACKUP_ERRORS, pickZip() (+13 more)

### Community 63 - "LegacyMigrationTest.kt"
Cohesion: 0.10
Nodes (5): DataTest, dump(), long(), Rows, V1Schema

### Community 64 - "react"
Cohesion: 0.15
Nodes (19): react, react-dom, Handler, stack, useBackHandler(), Props, ButtonProps, ButtonVariant (+11 more)

### Community 65 - "LegacyMigrator.kt"
Cohesion: 0.12
Nodes (4): bindValue(), copyInto(), LegacyMigrationException, LegacyMigrator

### Community 66 - "CookingPage.tsx"
Cohesion: 0.13
Nodes (19): @capacitor/core, @capacitor/haptics, @capacitor/local-notifications, useImmersive(), useExactAlarmAccess(), Timer, choosePhoto(), pickFileFromBrowser() (+11 more)

### Community 68 - "timers.ts"
Cohesion: 0.24
Nodes (15): ActiveTimersPill(), TimerCard(), canScheduleExactAlarms(), cancel(), chime(), ensureChannel(), nextId(), remainingMs() (+7 more)

### Community 70 - "images.ts"
Cohesion: 0.18
Nodes (14): base64ToBlob(), collectOrphanImages(), deleteImage(), IMAGE_DIR, imageUrl(), listImages(), ORPHAN_GRACE_MS, selectOrphanImages() (+6 more)

### Community 72 - "package.json"
Cohesion: 0.12
Nodes (15): @capacitor/app-launcher@^8.0.1, @capacitor/clipboard@^8.0.1, @capacitor-community/keep-awake@^8.0.1, description, @types/react@^18.3.31, engines, node, name (+7 more)

### Community 73 - "startup.ts"
Cohesion: 0.24
Nodes (13): startup(), getDb(), listPhotoPaths(), getDynamicSeed(), settingsHydrated(), applyPalette(), DEFAULT_SEED, Palette (+5 more)

### Community 74 - "useNativeIntegration"
Cohesion: 0.24
Nodes (8): useNativeIntegration(), deepLinkToPath(), takeLaunchPath(), Blocker, guardExternalNavigation(), setExternalNavBlocker(), popBack(), freshTakeLaunchPath()

### Community 75 - "eslint.config.js"
Cohesion: 0.18
Nodes (10): @eslint/js@^9.39.5, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.7, globals@^17.12.0, typescript-eslint@^8.70.1, @eslint/js, eslint-plugin-react-hooks, eslint-plugin-react-refresh (+2 more)

### Community 76 - "BrowsePanel.tsx"
Cohesion: 0.42
Nodes (5): DEFAULT_SITE, RECIPE_SITES, RecipeSite, siteHost(), BrowsePanel()

### Community 78 - "settings.ts"
Cohesion: 0.29
Nodes (6): hydrated, markHydrated(), preferencesStorage, SettingsState, ThemeMode, loadSettings()

### Community 79 - "share.ts"
Cohesion: 0.40
Nodes (5): @capacitor/filesystem@^8.1.3, @capacitor/filesystem, shareImage(), blobToBase64(), shareFile()

### Community 80 - "saveImage"
Cohesion: 0.47
Nodes (5): createSamplePhotos(), rasterize(), SVGS, compressImage(), saveImage()

## Knowledge Gaps
- **16 isolated node(s):** `Migrating`, `Corrupted`, `Invalid`, `Newer`, `SafetyFailed` (+11 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 405 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **27 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `vitest` connect `vitest` to `devDependencies`, `editorModel.ts`, `seed.ts`, `sendToMago.ts`, `store/recipes.ts`, `repos/recipes.ts`, `merge.ts`, `microdata.ts`, `import/index.ts`, `update.ts`, `gen-icons.mjs`, `format.ts`, `store.ts`, `timerDetect.ts`, `textParser.ts`, `shareCard.ts`, `images.ts`, `package.json`, `useNativeIntegration`, `BrowsePanel.tsx`, `settings.ts`?**
  _High betweenness centrality (0.027) - this node is a cross-community bridge._
- **What connects `Migrating`, `Corrupted`, `Invalid` to the rest of the system?**
  _16 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `App.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.10520487264673312 - nodes in this community are weakly interconnected._
- **Why does `MijoteDatabase` connect `MijoteDao` to `LegacyMigrator.kt`, `BackupTest`, `BackupData.kt`, `AppContainer.kt`, `LegacyMigrationTest`, `LegacyMigrationTest.kt`?**
  _High betweenness centrality (0.026) - this node is a cross-community bridge._
- **Should `backup.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.13333333333333333 - nodes in this community are weakly interconnected._
- **Why does `react` connect `react` to `PlannerPage.tsx`, `App.tsx`, `CookingPage.tsx`, `timers.ts`, `dependencies`, `images.ts`, `package.json`, `startup.ts`, `BrowsePanel.tsx`, `i18n/index.ts`, `main.tsx`, `RecipeDetailPage.tsx`, `Icon`, `SettingsPage.tsx`?**
  _High betweenness centrality (0.023) - this node is a cross-community bridge._
- **Should `wasm.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.08558558558558559 - nodes in this community are weakly interconnected._