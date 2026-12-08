# Graph Report - Mijote  (2026-12-08)

## Corpus Check
- 312 files · ~159,171 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 107 file(s) not represented in the graph (top: .xml 97, (none) 3, .properties 2)
- WARNING: 107 of 454 files seen (24%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 3427 nodes · 10337 edges · 177 communities (102 shown, 75 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 526 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `19690870`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- ShoppingPage.tsx
- App.tsx
- backup.ts
- wasm.ts
- package.json
- ImportViewModel.kt
- dependencies
- MijoteNavHost.kt
- seed.ts
- ShoppingRepository
- PortionsTest
- compilerOptions
- store/recipes.ts
- RecipeDetailPage.tsx
- main.tsx
- heuristics.ts
- Components.kt
- CookWithScreen.kt
- jsonld.ts
- microdata.ts
- import/index.ts
- update.ts
- gen-icons.mjs
- MijoteDao
- RecipeRepository
- AppContainer.kt
- Theme.kt
- SettingsPage.tsx
- BrowserScreen.kt
- compilerOptions
- ShoppingScreen.kt
- ShoppingDraft
- textParser.ts
- scripts
- release
- IngredientParserTest
- RecipeEditorScreen.kt
- ImportFromUrlTest
- BackupData.kt
- env
- RecipesScreen.kt
- MijoteNativePlugin
- with
- VoiceListener
- steps
- LegacyMigrationTest.kt
- android.yml
- on
- assertequals
- OkHttpPageFetcherTest.kt
- .prettierrc.json
- RecipeDetailScreen.kt
- tsconfig.json
- CookingScreen.kt
- ImportEndToEndTest.kt
- LegacyMigrationTest
- LegacyMigrator.kt
- sampleRecipes
- OkHttpPageFetcher
- Test
- PlanRepository
- ImageStore
- BackupTest
- CookingPage.tsx
- RecipeEditorScreen.kt
- MainActivity.kt
- RoomMigrationTest.kt
- TimerController
- SettingsPage.tsx
- MijoteDatabase
- sendToMago.ts
- parseRecipeText
- openNativeDb
- DurationTest
- vitest
- Heuristics.kt
- newId
- ImportPage.tsx
- PrepKind
- defaultReminderAt
- RecipesViewModelTest.kt
- ViewModelTest
- cooking/Timers.kt
- RecipeCard.kt
- jsRegex
- ShoppingMerge.kt
- Releases.kt
- selectOrphanImages
- TimerReceiver.kt
- HtmlUtil.kt
- normalizeText
- RecipeEditorViewModelTest.kt
- JsonLd.kt
- PlannerViewModel.kt
- createDriver
- Js.kt
- duration.ts
- SettingsTest.kt
- ShoppingTileService.kt
- Mijote — consignes Claude Code
- TimerServiceTest.kt
- RecipeSort
- images.ts
- RecipeEditorViewModel
- TimerService.kt
- BackupsViewModel.kt
- PrepReminderAlarms
- ImportViewModelTest.kt
- PlanShoppingTest
- PrepReminderTest.kt
- Code
- AlarmRinger.kt
- TimerState
- Choix de la v2
- editorModel.ts
- BackupWorker.kt
- PendingImport
- IncomingIntentTest.kt
- Units.kt
- ShoppingDraftsTest
- TimersTest
- WebViewClient
- formatAmount
- Model.kt
- ImportError
- TimerAlarms.kt
- IngredientData
- safeHttpUrl
- ImportMode
- Family
- Test
- @capacitor/cli
- .`counts added lines and saves merged recipe titles`
- samplePhotos.ts
- Factory

## God Nodes (most connected - your core abstractions)
1. `MijoteDao` - 85 edges
2. `MIcon()` - 73 edges
3. `useT()` - 56 edges
4. `t()` - 52 edges
5. `IngredientParserTest` - 49 edges
6. `Icon()` - 49 edges
7. `react` - 45 edges
8. `RecipeEditorViewModel` - 44 edges
9. `RecipeRepository` - 42 edges
10. `HtmlImportTest` - 42 edges

## Surprising Connections (you probably didn't know these)
- `Architecture (`app/src/main/java/com/karelisio/mijote/`)` --references--> `AppContainer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/mijote/AppContainer.kt
- `Choix de la v2` --references--> `AppContainer`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/AppContainer.kt
- `Choix de la v2` --references--> `TimerRestoreReceiver`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/platform/TimerReceiver.kt
- `Choix de la v2` --references--> `ImageStore`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/data/ImageStore.kt
- `Choix de la v2` --references--> `OkHttpPageFetcher`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/data/OkHttpPageFetcher.kt

## Import Cycles
- None detected.

## Communities (177 total, 75 thin omitted)

### Community 0 - "ShoppingPage.tsx"
Cohesion: 0.07
Nodes (46): @capacitor/haptics, framer-motion, react, react-dom, AISLE_LABELS, createCollection(), deleteCollection(), renameCollection() (+38 more)

### Community 1 - "App.tsx"
Cohesion: 0.12
Nodes (26): App(), CookingPage, CookWithPage, ImportPage, ImportReviewPage, PageFallback(), PlannerPage, RecipeEditorPage (+18 more)

### Community 2 - "backup.ts"
Cohesion: 0.14
Nodes (26): jszip, listFullRecipes(), backupNow(), base64ToBytes(), createZip(), exportBackup(), importBackupFile(), listBackups() (+18 more)

### Community 3 - "wasm.ts"
Cohesion: 0.11
Nodes (8): open(), Row, SqlValue, loadModule(), OoDb, openWasmDb(), Sqlite3, WasmOptions

### Community 4 - "package.json"
Cohesion: 0.07
Nodes (39): description, devDependencies, @capacitor/assets@^3.0.5, eslint@^9.39.5, @eslint/js@^9.39.5, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.7, globals@^17.12.0 (+31 more)

### Community 5 - "ImportViewModel.kt"
Cohesion: 0.14
Nodes (11): asHtml(), classifyShare(), importFromUrl(), normalizeUrl(), PageFetcher, SharedImport, Link, TextPanel() (+3 more)

### Community 6 - "dependencies"
Cohesion: 0.07
Nodes (28): dependencies, @capacitor/android@^8.5.2, @capacitor/app-launcher@^8.0.1, @capacitor/camera@^8.2.4, @capacitor/clipboard@^8.0.1, @capacitor-community/keep-awake@^8.0.1, @capacitor-community/sqlite@^8.1.1, @capacitor/filesystem@^8.1.3 (+20 more)

### Community 7 - "MijoteNavHost.kt"
Cohesion: 0.05
Nodes (23): appContainer(), AppSnackbar, categoryIcon(), categoryLabel(), containerViewModel(), difficultyLabel(), SharedElement(), undoDelete() (+15 more)

### Community 8 - "seed.ts"
Cohesion: 0.23
Nodes (13): init(), DbDriver, getMeta(), setMeta(), EN, FR, I, sampleRecipes() (+5 more)

### Community 9 - "ShoppingRepository"
Cohesion: 0.13
Nodes (5): ShoppingRepository, toDraft(), AisleGroup, ShoppingUiState, ShoppingViewModel

### Community 10 - "PortionsTest"
Cohesion: 0.17
Nodes (8): clean(), formatQuantity(), metricDisplayUnit(), metricStep(), roundSmart(), scaleIngredient(), scaleQuantity(), PortionsTest

### Community 11 - "compilerOptions"
Cohesion: 0.08
Nodes (23): compilerOptions, allowImportingTsExtensions, baseUrl, jsx, lib, module, moduleDetection, moduleResolution (+15 more)

### Community 12 - "store/recipes.ts"
Cohesion: 0.11
Nodes (33): react-router-dom, collectionMembership(), listCollections(), SeedRecipe, CATEGORIES, Category, Collection, DIFFICULTIES (+25 more)

### Community 13 - "RecipeDetailPage.tsx"
Cohesion: 0.08
Nodes (60): collectionIdsForRecipe(), setRecipeCollections(), listMeals(), map(), removeMeal(), restoreMeal(), Row, updateMeal() (+52 more)

### Community 14 - "main.tsx"
Cohesion: 0.15
Nodes (9): @capacitor/splash-screen@^8.0.2, @capacitor/splash-screen, ErrorBoundary, StartupError(), resetDb(), boot(), hideSplash(), root (+1 more)

### Community 15 - "heuristics.ts"
Cohesion: 0.27
Nodes (19): addToSection(), cleanSubName(), contentRoot(), emptyRecipe(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics() (+11 more)

### Community 16 - "Components.kt"
Cohesion: 0.14
Nodes (6): categoryColors(), CategoryPlaceholder(), categoryShape(), RatingStars(), RecipeImage(), Stepper()

### Community 17 - "CookWithScreen.kt"
Cohesion: 0.11
Nodes (12): Text, photoKey(), titleKey(), EmptyState(), CookWithScreen(), CookWithUiState, CookWithViewModel, MatchRow() (+4 more)

### Community 18 - "jsonld.ts"
Cohesion: 0.25
Nodes (17): extractDurations(), extractImageUrl(), extractIngredientLines(), extractServings(), extractSteps(), findRecipeNode(), JsonRecord, mapNode() (+9 more)

### Community 19 - "microdata.ts"
Cohesion: 0.22
Nodes (13): ImportedRecipe, PendingImportState, mapCategory(), mergeImported(), parseRecipeHtml(), extractJsonLd(), belongsToScope(), extractMicrodata() (+5 more)

### Community 20 - "import/index.ts"
Cohesion: 0.17
Nodes (17): @capacitor/core@^8.5.2, @capacitor/core, abortError(), base64ToBlob(), fetchBinary(), FetchOptions, fetchText(), isSuccess() (+9 more)

### Community 21 - "update.ts"
Cohesion: 0.21
Nodes (15): @capacitor/app@^8.1.1, @capacitor/preferences@^8.0.1, @capacitor/app, @capacitor/preferences, cleanNotes(), compareVersions(), GithubAsset, isGithubDownloadUrl() (+7 more)

### Community 22 - "gen-icons.mjs"
Cohesion: 0.12
Nodes (10): @vitejs/plugin-react@^6.1.1, @vitejs/plugin-react, base, body, NAMES, out, require, appVersion (+2 more)

### Community 24 - "RecipeRepository"
Cohesion: 0.08
Nodes (4): RecipeRepository, Collection, RecipeDetailUiState, RecipeDetailViewModel

### Community 25 - "AppContainer.kt"
Cohesion: 0.09
Nodes (9): AppContainer, StartupState, Failed, Migrating, Ready, resolveLang(), MlKitTextRecognizer, TextRecognizer (+1 more)

### Community 26 - "Theme.kt"
Cohesion: 0.14
Nodes (6): ThemeMode, Dark, Light, System, MijoteTheme(), seedColorScheme()

### Community 27 - "SettingsPage.tsx"
Cohesion: 0.12
Nodes (54): addMeal(), MealSlot, AddMealSheet(), add(), AddToPlanSheet(), label(), PlannerPage(), SLOTS (+46 more)

### Community 29 - "compilerOptions"
Cohesion: 0.13
Nodes (14): compilerOptions, allowImportingTsExtensions, lib, module, moduleDetection, moduleResolution, noEmit, skipLibCheck (+6 more)

### Community 30 - "ShoppingScreen.kt"
Cohesion: 0.11
Nodes (18): draftsToText(), shareText(), countText(), currentLang(), ConfirmDialog(), TextPromptDialog(), rememberHaptics(), rememberSendToMago() (+10 more)

### Community 31 - "ShoppingDraft"
Cohesion: 0.20
Nodes (11): buildMagoPayload(), buildMagoUrl(), decodeBase64Url(), encodeBase64Url(), MagoItem, MagoPayload, ShoppingDraft, openMago() (+3 more)

### Community 32 - "textParser.ts"
Cohesion: 0.19
Nodes (13): CATEGORY_KEYWORDS, TITLE_KEYWORDS, addToSection(), cleanSectionName(), DURATION_WORDS, INGREDIENT_START_RE, isHeading(), looksLikeIngredientStart() (+5 more)

### Community 33 - "scripts"
Cohesion: 0.15
Nodes (13): scripts, assets, build, cap:sync, dev, format, format:check, icons:gen (+5 more)

### Community 34 - "release"
Cohesion: 0.18
Nodes (12): name, permissions, runs-on, jobs, build, release, contents, if (+4 more)

### Community 36 - "RecipeEditorScreen.kt"
Cohesion: 0.21
Nodes (19): MIcon(), SheetItem(), BrowsePanel(), ErrorMessage(), ImportScreen(), PhotoPanel(), ShapedIcon(), Text (+11 more)

### Community 37 - "ImportFromUrlTest"
Cohesion: 0.29
Nodes (3): decodeHtml(), ImportFromUrlTest, FakeFetcher

### Community 38 - "BackupData.kt"
Cohesion: 0.13
Nodes (14): BackupArchive, BackupCollection, BackupData, BackupError, collectBackupData(), isJsonNumber(), isJsonString(), isoDate() (+6 more)

### Community 39 - "env"
Cohesion: 0.22
Nodes (9): ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, BRANCH, GH_TOKEN, PREV, TAG (+1 more)

### Community 40 - "RecipesScreen.kt"
Cohesion: 0.08
Nodes (6): SwipeToDelete(), fullLine(), header(), RecipesScreen(), SearchField(), SortButton()

### Community 42 - "with"
Cohesion: 0.25
Nodes (8): with, cache-read-only, distribution, fetch-depth, if-no-files-found, java-version, name, path

### Community 43 - "VoiceListener"
Cohesion: 0.06
Nodes (13): listenBackoffMs(), parseVoiceCommand(), VoiceCommand, Next, Previous, Repeat, Timer, speechRecognitionAvailable() (+5 more)

### Community 44 - "steps"
Cohesion: 0.43
Nodes (7): steps, steps, id, if, name, run, uses

### Community 45 - "LegacyMigrationTest.kt"
Cohesion: 0.08
Nodes (8): Seeder, DataTest, dump(), exec(), LegacyDb, Rows, V1Schema, StartupTest

### Community 46 - "android.yml"
Cohesion: 0.33
Nodes (5): concurrency, cancel-in-progress, group, name, permissions

### Community 47 - "on"
Cohesion: 0.33
Nodes (6): on, pull_request, push, workflow_dispatch, branches, tags-ignore

### Community 48 - "assertequals"
Cohesion: 0.09
Nodes (5): Ingredient, IngredientSection, Step, MainActivityTest, CookingViewModelTest

### Community 51 - ".prettierrc.json"
Cohesion: 0.50
Nodes (3): printWidth, singleQuote, trailingComma

### Community 52 - "RecipeDetailScreen.kt"
Cohesion: 0.08
Nodes (10): DayCard(), entry(), MealMenu(), MealRow(), formatReminder(), slotLabel(), BarButton(), Hero() (+2 more)

### Community 54 - "CookingScreen.kt"
Cohesion: 0.08
Nodes (11): Haptics, BottomNav(), CookingContent(), CookingScreen(), FinishedPage(), Immersive(), IngredientsChecklist(), Message() (+3 more)

### Community 60 - "LegacyMigrator.kt"
Cohesion: 0.07
Nodes (11): bindValue(), copyInto(), LegacyMigrationException, LegacyMigrator, LanguagePref, En, Fr, System (+3 more)

### Community 61 - "sampleRecipes"
Cohesion: 0.12
Nodes (11): parseTitles(), titlesJson(), toDomain(), toEntity(), toSummary(), ShoppingItem, I, sampleRecipes() (+3 more)

### Community 62 - "OkHttpPageFetcher"
Cohesion: 0.17
Nodes (3): OkHttpPageFetcher, Callback, ImportException

### Community 64 - "Test"
Cohesion: 0.06
Nodes (5): fixture(), GenericBlogHeuristicsTest, HtmlImportTest, JsonLdTest, s()

### Community 68 - "CookingPage.tsx"
Cohesion: 0.07
Nodes (51): @capacitor/local-notifications, ActiveTimersPill(), CookingPage(), go(), onSwipe(), TimerCard(), useImmersive(), canScheduleExactAlarms() (+43 more)

### Community 70 - "MainActivity.kt"
Cohesion: 0.09
Nodes (3): AlarmActivity, TimerRing(), parseSeedColor()

### Community 71 - "RoomMigrationTest.kt"
Cohesion: 0.11
Nodes (4): RoomMigrationTest, long(), BackupWorkerTest, RecipeCardTest

### Community 72 - "TimerController"
Cohesion: 0.08
Nodes (6): TimerStore, shouldRing(), TimerController, CookingUiState, CookingViewModel, TimersSheet()

### Community 73 - "SettingsPage.tsx"
Cohesion: 0.07
Nodes (32): zustand, State, startup(), getDb(), listPhotoPaths(), en, fr, DeepWiden (+24 more)

### Community 74 - "MijoteDatabase"
Cohesion: 0.16
Nodes (21): restoreBackupData(), AppMetaEntity, CollectionEntity, CollectionMember, CollectionRecipeEntity, IngredientEntity, MealPlanEntity, PrepReminderEntity (+13 more)

### Community 75 - "sendToMago.ts"
Cohesion: 0.07
Nodes (50): Aisle, AISLES, compiled, guessAisle(), RULES, MAGO_CATEGORY_BY_AISLE, MAGO_DEFAULT_CATEGORY, MAGO_IMPORT_URL (+42 more)

### Community 76 - "parseRecipeText"
Cohesion: 0.18
Nodes (9): ImportedSection, addToSection(), cleanSectionName(), isHeading(), looksLikeIngredientStart(), matchDurationLabel(), matchSubsectionHeader(), parseRecipeText() (+1 more)

### Community 78 - "DurationTest"
Cohesion: 0.20
Nodes (6): num(), parseDuration(), parseHumanDuration(), parseIsoDuration(), jsRound(), DurationTest

### Community 79 - "vitest"
Cohesion: 0.26
Nodes (10): Sql, getUserVersion(), LATEST_VERSION, migrate(), Migration, MigrationResult, MIGRATIONS, dbPromise (+2 more)

### Community 80 - "Heuristics.kt"
Cohesion: 0.33
Nodes (18): contentRoot(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics(), extractMarmiton(), extractOgImage(), extractTitle() (+10 more)

### Community 81 - "newId"
Cohesion: 0.21
Nodes (13): duplicateRecipe(), EditIngredient, EditSection, EditState, emptyState(), ingredientFromText(), recipeFromState(), stateFromImported() (+5 more)

### Community 85 - "ImportPage.tsx"
Cohesion: 0.19
Nodes (15): DEFAULT_SITE, RECIPE_SITES, RecipeSite, siteHost(), BrowsePanel(), ImportPage(), analyzeText(), analyzeUrl() (+7 more)

### Community 86 - "PrepKind"
Cohesion: 0.16
Nodes (12): PrepKind, MARINATE, OVERNIGHT, SOAK, THAW, suggestPrep(), AddMealSheet(), AddToPlanSheet() (+4 more)

### Community 91 - "ViewModelTest"
Cohesion: 0.08
Nodes (3): PlannerViewModelTest, ViewModelTest, ShoppingViewModelTest

### Community 93 - "cooking/Timers.kt"
Cohesion: 0.11
Nodes (5): formatClock(), ActiveTimersPill(), rememberNotificationPermissionRequest(), rememberNow(), TimerCard()

### Community 94 - "RecipeCard.kt"
Cohesion: 0.10
Nodes (12): DetectedTimer, detectTimers(), extraSeconds(), formatDuration(), unitSeconds(), CardColors, decodePhoto(), drawPot() (+4 more)

### Community 95 - "jsRegex"
Cohesion: 0.20
Nodes (12): AisleLabel, guessCategoryFromTitle(), mapCategory(), mergeImported(), parseRecipeHtml(), resolveUrl(), jsRegex(), belongsToScope() (+4 more)

### Community 96 - "ShoppingMerge.kt"
Cohesion: 0.18
Nodes (15): addDrafts(), addQuantities(), Amount, compatible(), DraftsAdded, FamilyOf, familyOf(), itemKey() (+7 more)

### Community 97 - "Releases.kt"
Cohesion: 0.21
Nodes (9): cleanNotes(), comparePrerelease(), compareVersions(), isGithubDownloadUrl(), parseRelease(), parseSha256Digest(), parseVersion(), ReleaseInfo (+1 more)

### Community 98 - "selectOrphanImages"
Cohesion: 0.27
Nodes (3): selectOrphanImages(), StoredImage, ImagesTest

### Community 99 - "TimerReceiver.kt"
Cohesion: 0.20
Nodes (5): PrepReminderNotifications, PrepReminderReceiver, restorePrepReminders(), TimerReceiver, TimerRestoreReceiver

### Community 100 - "HtmlUtil.kt"
Cohesion: 0.17
Nodes (9): allStrings(), closestMatching(), containsNode(), descendants(), firstString(), hostOf(), invoke(), metaProperty() (+1 more)

### Community 101 - "normalizeText"
Cohesion: 0.20
Nodes (5): FtsMatch, bm25(), ftsRow(), buildFtsQuery(), normalizeText()

### Community 103 - "JsonLd.kt"
Cohesion: 0.29
Nodes (12): decodeEntities(), stripHtml(), extractDurations(), extractImageUrl(), extractJsonLd(), extractServings(), extractSteps(), findRecipeNode() (+4 more)

### Community 104 - "PlannerViewModel.kt"
Cohesion: 0.15
Nodes (12): addDays(), epochDay(), epochDayOf(), formatDay(), isoOf(), startOfWeek(), toIsoDate(), weekDays() (+4 more)

### Community 105 - "createDriver"
Cohesion: 0.26
Nodes (4): createDriver(), enqueue(), written(), RawDb

### Community 106 - "Js.kt"
Cohesion: 0.20
Nodes (7): encodeUriComponent(), isJsSpace(), jsInt(), jsTrim(), RecipeSite, siteHost(), matchServings()

### Community 107 - "duration.ts"
Cohesion: 0.26
Nodes (9): HOUR_RE, ISO_NUM, ISO_RE, MINUTE_RE, parseDuration(), parseHumanDuration(), parseIsoDuration(), toNumber() (+1 more)

### Community 111 - "Mijote — consignes Claude Code"
Cohesion: 0.17
Nodes (9): MijoteApp, Architecture (`app/src/main/java/com/karelisio/mijote/`), Commandes, Contrat de migration v1 → v2 (ne jamais perdre de données), graphify (graphe du code, `pip install graphifyy` si absent), Mijote — consignes Claude Code, Releases, Sous-agents (orchestration) (+1 more)

### Community 113 - "RecipeSort"
Cohesion: 0.06
Nodes (26): RecipeView, Grid, List, CookMatch, frequentIngredients(), matches(), matchRecipes(), deepLinkToPath() (+18 more)

### Community 114 - "images.ts"
Cohesion: 0.19
Nodes (13): @capacitor/filesystem, blobToBase64(), collectOrphanImages(), deleteImage(), IMAGE_DIR, listImages(), ORPHAN_GRACE_MS, selectOrphanImages() (+5 more)

### Community 115 - "RecipeEditorViewModel"
Cohesion: 0.15
Nodes (3): SectionEditor(), moved(), RecipeEditorViewModel

### Community 117 - "BackupsViewModel.kt"
Cohesion: 0.11
Nodes (5): BackupManager, LocalBackup, BackupsUiState, BackupsViewModel, BackupsScreen()

### Community 121 - "PrepReminderAlarms"
Cohesion: 0.20
Nodes (3): ReminderAlarms, PrepReminderAlarms, FakeAlarms

### Community 138 - "Code"
Cohesion: 0.40
Nodes (5): Code, Corrupted, Invalid, Newer, SafetyFailed

### Community 140 - "TimerState"
Cohesion: 0.14
Nodes (3): CookTimer, TimerState, TimerNotifications

### Community 141 - "Choix de la v2"
Cohesion: 0.14
Nodes (13): textContent(), 1. Clé de signature (une seule fois), 2. Secrets GitHub (Settings → Secrets and variables → Actions), 3. Publier, Choix de la v2, Développement, Fonctionnalités, Intégration Mago (+5 more)

### Community 142 - "editorModel.ts"
Cohesion: 0.06
Nodes (60): vitest, aliasMap, byKey, formatUnit(), getUnit(), resolveUnit(), UNIT_ALIASES_LONGEST_FIRST, UnitDef (+52 more)

### Community 147 - "PendingImport"
Cohesion: 0.25
Nodes (7): Incoming, Link, SharedImage, SharedText, incomingOf(), PendingImport, IncomingTest

### Community 149 - "Units.kt"
Cohesion: 0.23
Nodes (11): getUnit(), Rounding, METRIC, SPOON, WHOLE, unit(), UnitDef, UnitKind (+3 more)

### Community 150 - "ShoppingDraftsTest"
Cohesion: 0.24
Nodes (5): guessAisle(), manualDraft(), parseItemAmount(), resolveUnit(), ShoppingDraftsTest

### Community 153 - "formatAmount"
Cohesion: 0.27
Nodes (6): formatAmount(), formatIngredientLine(), formatMegabytes(), recipeToText(), ShareLabels, FormatTest

### Community 159 - "ImportError"
Cohesion: 0.29
Nodes (7): ImportError, Empty, Insecure, Network, NoRecipe, NoText, Timeout

### Community 161 - "IngredientData"
Cohesion: 0.19
Nodes (9): data(), IngredientData, Leading, matchUnit(), parseIngredientLine(), parseLeadingNumber(), UnitMatch, formatUnit() (+1 more)

### Community 162 - "safeHttpUrl"
Cohesion: 0.35
Nodes (3): normalizeSourceUrl(), safeHttpUrl(), UrlTest

### Community 163 - "ImportMode"
Cohesion: 0.40
Nodes (4): ImportMode, Browse, Photo, Url

### Community 164 - "Family"
Cohesion: 0.50
Nodes (4): Family, MASS, METRIC_VOLUME, SPOON

### Community 167 - "@capacitor/cli"
Cohesion: 0.50
Nodes (3): config, @capacitor/cli@^8.5.2, @capacitor/cli

### Community 169 - "samplePhotos.ts"
Cohesion: 0.67
Nodes (3): createSamplePhotos(), rasterize(), SVGS

## Knowledge Gaps
- **46 isolated node(s):** `Migrating`, `THAW`, `MARINATE`, `SOAK`, `OVERNIGHT` (+41 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 669 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **75 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Choix de la v2` connect `Choix de la v2` to `ImageStore`, `TimerReceiver.kt`, `ImportViewModel.kt`, `Mijote — consignes Claude Code`, `PendingImport`, `BackupsViewModel.kt`, `RecipeRepository`, `AppContainer.kt`, `OkHttpPageFetcher`?**
  _High betweenness centrality (0.381) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `MIcon()` (e.g. with `rememberSendToMago()` and `SwipeToDelete()`) actually correct?**
  _`MIcon()` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Migrating`, `THAW`, `MARINATE` to the rest of the system?**
  _46 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ShoppingPage.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.07289002557544758 - nodes in this community are weakly interconnected._
- **Why does `compressImage()` connect `Choix de la v2` to `App.tsx`, `images.ts`?**
  _High betweenness centrality (0.376) - this node is a cross-community bridge._
- **Should `App.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.11764705882352941 - nodes in this community are weakly interconnected._
- **Why does `RecipeRepository` connect `RecipeRepository` to `ImageStore`, `selectOrphanImages`, `RecipeEditorScreen.kt`, `PlanShoppingTest`, `TimerController`, `PlannerViewModel.kt`, `MijoteDatabase`, `Choix de la v2`, `RecipeSort`, `CookWithScreen.kt`, `newId`, `RecipeEditorViewModel`, `BackupsViewModel.kt`, `AppContainer.kt`, `ViewModelTest`?**
  _High betweenness centrality (0.152) - this node is a cross-community bridge._