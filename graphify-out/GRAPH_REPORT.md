# Graph Report - Mijote  (2026-12-08)

## Corpus Check
- 342 files · ~174,839 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 133 file(s) not represented in the graph (top: .xml 123, (none) 3, .properties 2)
- WARNING: 133 of 510 files seen (26%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 3884 nodes · 11840 edges · 200 communities (111 shown, 89 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 556 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `5d856f34`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- useT
- App.tsx
- images.ts
- driver.ts
- package.json
- platform/PrepReminders.kt
- dependencies
- MijoteNavHost.kt
- AppPermission
- ShoppingRepository
- PortionsTest
- compilerOptions
- editorModel.ts
- RecipeDetailPage.tsx
- platform/MealWidget.kt
- heuristics.ts
- IntroScreen.kt
- Common.kt
- jsonld.ts
- LegacyMigrator.kt
- import/index.ts
- update.ts
- gen-icons.mjs
- MijoteDao
- RecipeRepository
- AppContainer.kt
- Theme.kt
- IntroFlowTest.kt
- UpdateManager
- compilerOptions
- MIcon
- ShoppingDraft
- textParser.ts
- scripts
- release
- IngredientParserTest
- ImportViewModel.kt
- ImportFromUrlTest
- BackupData.kt
- env
- CookingScreen.kt
- MijoteNativePlugin
- with
- VoiceListener
- steps
- LegacyMigrationTest.kt
- android.yml
- on
- assertequals
- OkHttpPageFetcher
- .prettierrc.json
- RecipeDetailScreen.kt
- tsconfig.json
- CookingContent
- ImportEndToEndTest
- SettingsScreenTest.kt
- LegacyMigrationTest
- sampleRecipes
- mealWidgetContent
- Test
- PlanRepository
- ImageStore
- vitest
- CookingPage.tsx
- SettingsScreen
- SettingsPage.tsx
- TimerRing.kt
- TimerController
- i18n/index.ts
- MijoteDatabase
- store/recipes.ts
- parseRecipeText
- RecipesScreen.kt
- DurationTest
- MainActivity
- Heuristics.kt
- RecipeEditorViewModel
- Context
- PlannerViewModel.kt
- defaultReminderAt
- backup.ts
- repos/recipes.ts
- ViewModelTest
- MotionTest.kt
- IntroScreen.kt
- RecipeCard.kt
- jsRegex
- Settings
- Releases.kt
- selectOrphanImages
- CookWithScreen.kt
- HtmlUtil.kt
- normalizeText
- RecipeEditorViewModelTest.kt
- JsonLd.kt
- seed.ts
- ReleaseInfo
- Js.kt
- duration.ts
- BackupWorkerTest.kt
- parseVoiceCommand
- Mijote — consignes Claude Code
- TimerServiceTest.kt
- RecipeSort
- PermissionsViewModelTest.kt
- TimerCard
- TimerService.kt
- BackupsViewModel.kt
- import/index.ts
- ImportViewModelTest.kt
- Haptics
- PrepReminderTest.kt
- LaunchLink
- AlarmRinger.kt
- TimerState
- Choix de la v2
- editorModel.ts
- BackupWorker.kt
- PendingImport
- IncomingIntentTest.kt
- Units.kt
- .`counts added lines and saves merged recipe titles`
- TimerState
- WebViewClient
- Recipe
- OkHttpPageFetcherTest
- TimerAlarms.kt
- IngredientData
- markdownLines
- createDriver
- ShoppingMerge.kt
- TimerDetectTest
- microdata.ts
- @capacitor/cli
- ApkInstaller.kt
- UpdateStatus
- ShoppingTileService.kt
- Sql
- ImportPage
- recipeToText
- Factory
- AndroidPermissions
- TimersTest
- shopping.ts
- openNativeDb
- detectTimers
- SampleRecipes.kt
- Context
- mealWidgetContent

## God Nodes (most connected - your core abstractions)
1. `MIcon()` - 88 edges
2. `MijoteDao` - 85 edges
3. `useT()` - 56 edges
4. `t()` - 52 edges
5. `IngredientParserTest` - 49 edges
6. `Icon()` - 49 edges
7. `react` - 45 edges
8. `RecipeEditorViewModel` - 44 edges
9. `RecipeRepository` - 42 edges
10. `HtmlImportTest` - 42 edges

## Surprising Connections (you probably didn't know these)
- `Choix de la v2` --references--> `MainActivity`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/MainActivity.kt
- `Choix de la v2` --references--> `AppContainer`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/AppContainer.kt
- `Choix de la v2` --references--> `ImageStore`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/data/ImageStore.kt
- `Choix de la v2` --references--> `OkHttpPageFetcher`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/data/OkHttpPageFetcher.kt
- `Choix de la v2` --references--> `RecipeRepository`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/data/RecipeRepository.kt

## Import Cycles
- None detected.

## Communities (200 total, 89 thin omitted)

### Community 0 - "useT"
Cohesion: 0.08
Nodes (58): framer-motion, react, react-router-dom, DEFAULT_SITE, RECIPE_SITES, RecipeSite, siteHost(), BrowsePanel() (+50 more)

### Community 1 - "App.tsx"
Cohesion: 0.10
Nodes (29): App(), CookingPage, CookWithPage, ImportPage, ImportReviewPage, PageFallback(), PlannerPage, RecipeEditorPage (+21 more)

### Community 2 - "images.ts"
Cohesion: 0.11
Nodes (23): createSamplePhotos(), rasterize(), SVGS, MagoDialogHost(), useMagoDialog, shareImage(), base64ToBlob(), blobToBase64() (+15 more)

### Community 3 - "driver.ts"
Cohesion: 0.11
Nodes (8): open(), Row, SqlValue, loadModule(), OoDb, openWasmDb(), Sqlite3, WasmOptions

### Community 4 - "package.json"
Cohesion: 0.06
Nodes (43): @capacitor/splash-screen@^8.0.2, description, devDependencies, @capacitor/assets@^3.0.5, eslint@^9.39.5, @eslint/js@^9.39.5, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.7 (+35 more)

### Community 5 - "platform/PrepReminders.kt"
Cohesion: 0.16
Nodes (3): PrepReminderNotifications, PrepReminderReceiver, restorePrepReminders()

### Community 6 - "dependencies"
Cohesion: 0.07
Nodes (29): dependencies, @capacitor/android@^8.5.2, @capacitor/app-launcher@^8.0.1, @capacitor/camera@^8.2.4, @capacitor/clipboard@^8.0.1, @capacitor-community/keep-awake@^8.0.1, @capacitor-community/sqlite@^8.1.1, @capacitor/filesystem@^8.1.3 (+21 more)

### Community 7 - "MijoteNavHost.kt"
Cohesion: 0.05
Nodes (18): AppSnackbar, BrowserScreen(), host(), BrowserRoute, CookingRoute, enterFor(), exitFor(), fixedRoute() (+10 more)

### Community 8 - "AppPermission"
Cohesion: 0.14
Nodes (14): AppPermission, Battery, Camera, ExactAlarms, InstallPackages, Microphone, Notifications, PermissionSource (+6 more)

### Community 9 - "ShoppingRepository"
Cohesion: 0.15
Nodes (4): ShoppingRepository, AisleGroup, ShoppingUiState, ShoppingViewModel

### Community 10 - "PortionsTest"
Cohesion: 0.17
Nodes (8): clean(), formatQuantity(), metricDisplayUnit(), metricStep(), roundSmart(), scaleIngredient(), scaleQuantity(), PortionsTest

### Community 11 - "compilerOptions"
Cohesion: 0.08
Nodes (23): compilerOptions, allowImportingTsExtensions, baseUrl, jsx, lib, module, moduleDetection, moduleResolution (+15 more)

### Community 12 - "editorModel.ts"
Cohesion: 0.17
Nodes (19): SeedRecipe, Category, Difficulty, Ingredient, IngredientData, EditIngredient, EditSection, EditState (+11 more)

### Community 13 - "RecipeDetailPage.tsx"
Cohesion: 0.10
Nodes (52): collectionIdsForRecipe(), addMeal(), listMeals(), map(), removeMeal(), restoreMeal(), Row, updateMeal() (+44 more)

### Community 15 - "heuristics.ts"
Cohesion: 0.26
Nodes (17): addToSection(), cleanSubName(), contentRoot(), emptyRecipe(), extract750g(), extractCuisineAz(), extractGeneric(), extractMarmiton() (+9 more)

### Community 16 - "IntroScreen.kt"
Cohesion: 0.06
Nodes (14): appear(), morphBackground(), rememberAppear(), scaledBy(), BottomNav(), MorphingHero(), PopHero(), Counter (+6 more)

### Community 17 - "Common.kt"
Cohesion: 0.09
Nodes (14): categoryLabel(), difficultyLabel(), lazyCorner(), CornerSize, listPadding(), photoKey(), SharedElement(), titleKey() (+6 more)

### Community 18 - "jsonld.ts"
Cohesion: 0.25
Nodes (17): extractDurations(), extractImageUrl(), extractIngredientLines(), extractServings(), extractSteps(), findRecipeNode(), JsonRecord, mapNode() (+9 more)

### Community 19 - "LegacyMigrator.kt"
Cohesion: 0.12
Nodes (6): bindValue(), copyInto(), LegacyMigrationException, LegacyMigrator, MigrationResult, List

### Community 20 - "import/index.ts"
Cohesion: 0.20
Nodes (13): abortError(), base64ToBlob(), fetchBinary(), FetchOptions, fetchText(), isSuccess(), isTimeout(), proxiedUrl() (+5 more)

### Community 21 - "update.ts"
Cohesion: 0.21
Nodes (15): @capacitor/app@^8.1.1, @capacitor/preferences@^8.0.1, @capacitor/app, @capacitor/preferences, cleanNotes(), compareVersions(), GithubAsset, isGithubDownloadUrl() (+7 more)

### Community 22 - "gen-icons.mjs"
Cohesion: 0.13
Nodes (8): base, body, NAMES, out, require, appVersion, devFetchProxy(), pkg

### Community 24 - "RecipeRepository"
Cohesion: 0.07
Nodes (4): DeletedRecipe, RecipeRepository, RecipeDetailUiState, RecipeDetailViewModel

### Community 25 - "AppContainer.kt"
Cohesion: 0.09
Nodes (10): AppContainer, StartupState, Failed, Migrating, Ready, resolveLang(), ApkInstaller, MlKitTextRecognizer (+2 more)

### Community 26 - "Theme.kt"
Cohesion: 0.13
Nodes (4): AlarmActivity, MijoteTheme(), parseSeedColor(), seedColorScheme()

### Community 28 - "UpdateManager"
Cohesion: 0.13
Nodes (5): ApkInstall, UpdateManager, UpdateState, FakeInstaller, UpdateManagerTest

### Community 29 - "compilerOptions"
Cohesion: 0.13
Nodes (14): compilerOptions, allowImportingTsExtensions, lib, module, moduleDetection, moduleResolution, noEmit, skipLibCheck (+6 more)

### Community 30 - "MIcon"
Cohesion: 0.08
Nodes (34): formatAmount(), draftsToText(), shareText(), countText(), currentLang(), categoryColors(), CategoryPlaceholder(), categoryShape() (+26 more)

### Community 31 - "ShoppingDraft"
Cohesion: 0.10
Nodes (15): buildMagoPayload(), buildMagoUrl(), decodeBase64Url(), encodeBase64Url(), MagoItem, MagoPayload, manualDraft(), recipeToDrafts() (+7 more)

### Community 32 - "textParser.ts"
Cohesion: 0.24
Nodes (12): addToSection(), cleanSectionName(), DURATION_WORDS, INGREDIENT_START_RE, isHeading(), looksLikeIngredientStart(), matchDurationLabel(), matchServings() (+4 more)

### Community 33 - "scripts"
Cohesion: 0.15
Nodes (13): scripts, assets, build, cap:sync, dev, format, format:check, icons:gen (+5 more)

### Community 34 - "release"
Cohesion: 0.18
Nodes (12): name, permissions, runs-on, jobs, build, release, contents, if (+4 more)

### Community 36 - "ImportViewModel.kt"
Cohesion: 0.10
Nodes (21): BrowsePanel(), ErrorMessage(), ImportScreen(), PhotoPanel(), ShapedIcon(), TextPanel(), UrlPanel(), ImportError (+13 more)

### Community 37 - "ImportFromUrlTest"
Cohesion: 0.17
Nodes (11): asHtml(), classifyShare(), decodeHtml(), importFromUrl(), normalizeUrl(), PageFetcher, SharedImport, Link (+3 more)

### Community 38 - "BackupData.kt"
Cohesion: 0.11
Nodes (15): BackupArchive, BackupCollection, BackupError, Code, Corrupted, Invalid, Newer, SafetyFailed (+7 more)

### Community 39 - "env"
Cohesion: 0.22
Nodes (9): ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, BRANCH, GH_TOKEN, PREV, TAG (+1 more)

### Community 42 - "with"
Cohesion: 0.25
Nodes (8): with, cache-read-only, distribution, fetch-depth, if-no-files-found, java-version, name, path

### Community 43 - "VoiceListener"
Cohesion: 0.09
Nodes (5): speechRecognitionAvailable(), StepSpeaker, UtteranceProgressListener, VoiceListener, VoiceCommands()

### Community 44 - "steps"
Cohesion: 0.43
Nodes (7): steps, steps, id, if, name, run, uses

### Community 45 - "LegacyMigrationTest.kt"
Cohesion: 0.08
Nodes (9): RoomMigrationTest, DataTest, dump(), exec(), LegacyDb, long(), Rows, V1Schema (+1 more)

### Community 46 - "android.yml"
Cohesion: 0.33
Nodes (5): concurrency, cancel-in-progress, group, name, permissions

### Community 47 - "on"
Cohesion: 0.33
Nodes (6): on, pull_request, push, workflow_dispatch, branches, tags-ignore

### Community 49 - "OkHttpPageFetcher"
Cohesion: 0.17
Nodes (3): OkHttpPageFetcher, Callback, ImportException

### Community 51 - ".prettierrc.json"
Cohesion: 0.50
Nodes (3): printWidth, singleQuote, trailingComma

### Community 52 - "RecipeDetailScreen.kt"
Cohesion: 0.06
Nodes (21): formatDay(), CardColors, shareFile(), Stepper(), rememberNotificationPermissionRequest(), DayCard(), entry(), MealMenu() (+13 more)

### Community 54 - "CookingContent"
Cohesion: 0.15
Nodes (9): CookingContent(), CookingScreen(), FinishedPage(), Immersive(), Message(), StepPage(), StepProgress(), CookingUiState (+1 more)

### Community 61 - "sampleRecipes"
Cohesion: 0.09
Nodes (8): Seeder, duplicateRecipe(), recipeFromState(), newId(), Collection, sampleRecipes(), MijoteDaoTest, RecipeCardTest

### Community 64 - "Test"
Cohesion: 0.06
Nodes (5): fixture(), GenericBlogHeuristicsTest, HtmlImportTest, JsonLdTest, s()

### Community 65 - "PlanRepository"
Cohesion: 0.15
Nodes (4): PlanRepository, ReminderAlarms, RemovedMeal, FakeAlarms

### Community 67 - "vitest"
Cohesion: 0.08
Nodes (45): vitest, aliasMap, byKey, formatUnit(), getUnit(), UNIT_ALIASES_LONGEST_FIRST, UnitDef, UnitKind (+37 more)

### Community 68 - "CookingPage.tsx"
Cohesion: 0.11
Nodes (34): @capacitor/haptics, @capacitor/local-notifications, ActiveTimersPill(), CookingPage(), go(), onSwipe(), TimerCard(), useImmersive() (+26 more)

### Community 69 - "SettingsScreen"
Cohesion: 0.46
Nodes (6): ChoiceRow(), ColorSwatches(), formatDateTime(), SectionTitle(), SettingsScreen(), SwitchRow()

### Community 70 - "SettingsPage.tsx"
Cohesion: 0.09
Nodes (37): @capacitor/core@^8.5.2, @capacitor/core, startup(), getDb(), listPhotoPaths(), backupNow(), exportBackup(), listBackups() (+29 more)

### Community 71 - "TimerRing.kt"
Cohesion: 0.10
Nodes (7): drawSteam(), path(), PotPaths, SteamPot(), Bubble, drawBubbles(), TimerRing()

### Community 72 - "TimerController"
Cohesion: 0.13
Nodes (3): TimerStore, shouldRing(), TimerController

### Community 73 - "i18n/index.ts"
Cohesion: 0.08
Nodes (19): ErrorBoundary, State, StartupError(), resetDb(), en, fr, DeepWiden, Dict (+11 more)

### Community 74 - "MijoteDatabase"
Cohesion: 0.21
Nodes (19): restoreBackupData(), AppMetaEntity, CollectionEntity, CollectionMember, CollectionRecipeEntity, IngredientEntity, MealPlanEntity, PrepReminderEntity (+11 more)

### Community 75 - "store/recipes.ts"
Cohesion: 0.12
Nodes (32): react-dom, collectionMembership(), createCollection(), deleteCollection(), listCollections(), renameCollection(), setRecipeCollections(), CATEGORIES (+24 more)

### Community 76 - "parseRecipeText"
Cohesion: 0.19
Nodes (8): addToSection(), cleanSectionName(), isHeading(), looksLikeIngredientStart(), matchDurationLabel(), matchSubsectionHeader(), parseRecipeText(), TextParserTest

### Community 77 - "RecipesScreen.kt"
Cohesion: 0.10
Nodes (6): SwipeToDelete(), fullLine(), header(), RecipesScreen(), SearchField(), SortButton()

### Community 78 - "DurationTest"
Cohesion: 0.20
Nodes (6): num(), parseDuration(), parseHumanDuration(), parseIsoDuration(), jsRound(), DurationTest

### Community 79 - "MainActivity"
Cohesion: 0.11
Nodes (7): LanguagePref, En, Fr, System, MainActivity, AppLanguage, StartupFailedScreen()

### Community 80 - "Heuristics.kt"
Cohesion: 0.33
Nodes (18): contentRoot(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics(), extractMarmiton(), extractOgImage(), extractTitle() (+10 more)

### Community 81 - "RecipeEditorViewModel"
Cohesion: 0.06
Nodes (27): guessCategoryFromTitle(), EditIngredient, EditSection, EditState, emptyState(), ingredientFromText(), stateFromImported(), stateFromRecipe() (+19 more)

### Community 86 - "PlannerViewModel.kt"
Cohesion: 0.07
Nodes (19): addDays(), epochDay(), epochDayOf(), isoOf(), startOfWeek(), toIsoDate(), weekDays(), defaultReminderAt() (+11 more)

### Community 88 - "backup.ts"
Cohesion: 0.18
Nodes (22): jszip, saveRecipeTx(), base64ToBytes(), createZip(), importBackupFile(), LocalBackup, restoreLocalBackup(), restoreZip() (+14 more)

### Community 90 - "repos/recipes.ts"
Cohesion: 0.13
Nodes (18): assembleRecipe(), buildFtsQuery(), CHILD_QUERIES, hasFts(), IngredientRow, insertFtsRow(), listFullRecipes(), listRecipeSummaries() (+10 more)

### Community 91 - "ViewModelTest"
Cohesion: 0.09
Nodes (3): PlannerViewModelTest, ViewModelTest, ShoppingViewModelTest

### Community 92 - "MotionTest.kt"
Cohesion: 0.15
Nodes (3): reduceMotion(), rememberReduceMotion(), MotionTest

### Community 93 - "IntroScreen.kt"
Cohesion: 0.08
Nodes (15): formatMegabytes(), appContainer(), containerViewModel(), undoDelete(), rememberHaptics(), PermissionPage(), PermissionRow(), permissionShape() (+7 more)

### Community 94 - "RecipeCard.kt"
Cohesion: 0.20
Nodes (6): formatDuration(), decodePhoto(), drawPot(), drawPotShape(), renderRecipeCard(), wrap()

### Community 95 - "jsRegex"
Cohesion: 0.26
Nodes (10): mapCategory(), mergeImported(), parseRecipeHtml(), resolveUrl(), jsRegex(), belongsToScope(), extractMicrodata(), extractSteps() (+2 more)

### Community 96 - "Settings"
Cohesion: 0.10
Nodes (8): parseLegacySettings(), Settings, SettingsRepository, ThemeMode, Dark, Light, System, UpdateCheckState

### Community 97 - "Releases.kt"
Cohesion: 0.22
Nodes (8): cleanNotes(), comparePrerelease(), compareVersions(), isGithubDownloadUrl(), parseRelease(), parseSha256Digest(), parseVersion(), ReleasesTest

### Community 98 - "selectOrphanImages"
Cohesion: 0.25
Nodes (3): selectOrphanImages(), StoredImage, ImagesTest

### Community 99 - "CookWithScreen.kt"
Cohesion: 0.16
Nodes (4): CookWithScreen(), CookWithUiState, CookWithViewModel, MatchRow()

### Community 100 - "HtmlUtil.kt"
Cohesion: 0.17
Nodes (9): allStrings(), closestMatching(), containsNode(), descendants(), firstString(), hostOf(), invoke(), metaProperty() (+1 more)

### Community 101 - "normalizeText"
Cohesion: 0.14
Nodes (6): FtsMatch, bm25(), ftsRow(), buildFtsQuery(), normalizeText(), TextTest

### Community 103 - "JsonLd.kt"
Cohesion: 0.29
Nodes (12): decodeEntities(), stripHtml(), extractDurations(), extractImageUrl(), extractJsonLd(), extractServings(), extractSteps(), findRecipeNode() (+4 more)

### Community 104 - "seed.ts"
Cohesion: 0.23
Nodes (13): init(), DbDriver, getMeta(), setMeta(), EN, FR, I, sampleRecipes() (+5 more)

### Community 105 - "ReleaseInfo"
Cohesion: 0.12
Nodes (10): UpdateClient, UpdateException, ReleaseInfo, decideUpdate(), isAllowedDownloadHost(), isAutoCheckDue(), UpdateDecision, Available (+2 more)

### Community 106 - "Js.kt"
Cohesion: 0.15
Nodes (8): encodeUriComponent(), isJsSpace(), jsInt(), jsTrim(), RecipeSite, siteHost(), matchServings(), RecipeSitesTest

### Community 107 - "duration.ts"
Cohesion: 0.29
Nodes (8): HOUR_RE, ISO_NUM, ISO_RE, MINUTE_RE, parseDuration(), parseHumanDuration(), parseIsoDuration(), toNumber()

### Community 110 - "parseVoiceCommand"
Cohesion: 0.21
Nodes (8): listenBackoffMs(), parseVoiceCommand(), VoiceCommand, Next, Previous, Repeat, Timer, VoiceCommandsTest

### Community 111 - "Mijote — consignes Claude Code"
Cohesion: 0.17
Nodes (9): MijoteApp, Architecture (`app/src/main/java/com/karelisio/mijote/`), Commandes, Contrat de migration v1 → v2 (ne jamais perdre de données), graphify (graphe du code, `pip install graphifyy` si absent), Mijote — consignes Claude Code, Orchestration (qualité d'abord), Releases (+1 more)

### Community 113 - "RecipeSort"
Cohesion: 0.06
Nodes (24): toSummary(), RecipeView, Grid, CookMatch, frequentIngredients(), matches(), matchRecipes(), RecipeSummary (+16 more)

### Community 115 - "TimerCard"
Cohesion: 0.60
Nodes (4): ActiveTimersPill(), rememberNow(), TimerCard(), TimersSheet()

### Community 117 - "BackupsViewModel.kt"
Cohesion: 0.09
Nodes (6): BackupManager, LocalBackup, BackupsUiState, BackupsViewModel, BackupsScreen(), BackupTest

### Community 121 - "import/index.ts"
Cohesion: 0.35
Nodes (8): ImportedRecipe, PendingImportState, extractHeuristics(), mergeImported(), parseRecipeHtml(), extractJsonLd(), asHtml(), importFromUrl()

### Community 130 - "Haptics"
Cohesion: 0.22
Nodes (3): Haptics, HapticSink, HapticsTest

### Community 138 - "LaunchLink"
Cohesion: 0.23
Nodes (3): deepLinkToPath(), LaunchLink, DeepLinkTest

### Community 141 - "Choix de la v2"
Cohesion: 0.12
Nodes (15): textContent(), TimerReceiver, TimerRestoreReceiver, 1. Clé de signature (une seule fois), 2. Secrets GitHub (Settings → Secrets and variables → Actions), 3. Publier, Choix de la v2, Développement (+7 more)

### Community 142 - "editorModel.ts"
Cohesion: 0.05
Nodes (72): zustand, Aisle, AISLE_LABELS, AISLES, compiled, guessAisle(), RULES, MAGO_CATEGORY_BY_AISLE (+64 more)

### Community 147 - "PendingImport"
Cohesion: 0.16
Nodes (8): Incoming, Link, SharedImage, SharedText, incomingOf(), PendingImport, IncomingTest, ShortcutsTest

### Community 149 - "Units.kt"
Cohesion: 0.14
Nodes (12): formatUnit(), Rounding, METRIC, SPOON, WHOLE, unit(), UnitDef, UnitKind (+4 more)

### Community 154 - "Recipe"
Cohesion: 0.11
Nodes (13): BackupData, parseTitles(), titlesJson(), toDomain(), toEntity(), Ingredient, IngredientSection, JsNumberSerializer (+5 more)

### Community 161 - "IngredientData"
Cohesion: 0.31
Nodes (9): data(), IngredientData, Leading, matchUnit(), parseIngredientLine(), parseLeadingNumber(), UnitMatch, parseItemAmount() (+1 more)

### Community 162 - "markdownLines"
Cohesion: 0.45
Nodes (5): inlineSpans(), markdownLines(), MdLine, MdSpan, MarkdownTest

### Community 163 - "createDriver"
Cohesion: 0.26
Nodes (4): createDriver(), enqueue(), written(), RawDb

### Community 164 - "ShoppingMerge.kt"
Cohesion: 0.13
Nodes (21): guessAisle(), addDrafts(), addQuantities(), Amount, compatible(), DraftsAdded, Family, MASS (+13 more)

### Community 166 - "microdata.ts"
Cohesion: 0.31
Nodes (11): CATEGORY_KEYWORDS, mapCategory(), TITLE_KEYWORDS, belongsToScope(), extractMicrodata(), extractServingsFromText(), extractSteps(), getProp() (+3 more)

### Community 167 - "@capacitor/cli"
Cohesion: 0.50
Nodes (3): config, @capacitor/cli@^8.5.2, @capacitor/cli

### Community 169 - "UpdateStatus"
Cohesion: 0.25
Nodes (8): UpdateStatus, Available, Checking, Downloading, Error, Idle, Installing, UpToDate

### Community 171 - "Sql"
Cohesion: 0.35
Nodes (8): Sql, getUserVersion(), LATEST_VERSION, migrate(), Migration, MigrationResult, MIGRATIONS, memoryDb()

### Community 177 - "ImportPage"
Cohesion: 0.27
Nodes (11): ImportPage(), analyzeText(), analyzeUrl(), browse(), done(), stillHere(), normalizeUrl(), MijoteNative (+3 more)

### Community 178 - "recipeToText"
Cohesion: 0.31
Nodes (4): formatIngredientLine(), recipeToText(), ShareLabels, FormatTest

### Community 183 - "shopping.ts"
Cohesion: 0.29
Nodes (8): listShopping(), map(), parseTitles(), Row, upsertShoppingItems(), upsertTx(), populatedDb(), dbPromise

### Community 196 - "detectTimers"
Cohesion: 0.60
Nodes (4): DetectedTimer, detectTimers(), extraSeconds(), unitSeconds()

### Community 197 - "SampleRecipes.kt"
Cohesion: 0.83
Nodes (3): I, SeedRecipe, SeedSection

### Community 198 - "Context"
Cohesion: 0.16
Nodes (6): pickAnotherRecipe(), MealWidget, openLink(), WidgetBody(), WidgetData, categoryIcon()

### Community 200 - "mealWidgetContent"
Cohesion: 0.31
Nodes (6): MealWidgetContent, mealWidgetContent(), Empty, Planned, Suggestion, nextWidgetRefresh()

## Knowledge Gaps
- **65 isolated node(s):** `Recipes`, `Planning`, `Shopping`, `Settings`, `UpToDate` (+60 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 727 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **89 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Choix de la v2` connect `Choix de la v2` to `ImageStore`, `ImportFromUrlTest`, `AlarmRinger.kt`, `MainActivity`, `Mijote — consignes Claude Code`, `OkHttpPageFetcher`, `PendingImport`, `BackupsViewModel.kt`, `RecipeRepository`, `AppContainer.kt`, `IntroFlowTest.kt`?**
  _High betweenness centrality (0.361) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `MIcon()` (e.g. with `rememberSendToMago()` and `SwipeToDelete()`) actually correct?**
  _`MIcon()` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Recipes`, `Planning`, `Shopping` to the rest of the system?**
  _65 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `useT` be split into smaller, more focused modules?**
  _Cohesion score 0.08404349103732 - nodes in this community are weakly interconnected._
- **Why does `compressImage()` connect `Choix de la v2` to `images.ts`?**
  _High betweenness centrality (0.339) - this node is a cross-community bridge._
- **Should `App.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.1 - nodes in this community are weakly interconnected._
- **Why does `RecipeRepository` connect `RecipeRepository` to `ImageStore`, `selectOrphanImages`, `ImportViewModel.kt`, `CookWithScreen.kt`, `MijoteDatabase`, `Choix de la v2`, `RecipeEditorViewModel`, `RecipeSort`, `BackupsViewModel.kt`, `PlannerViewModel.kt`, `CookingContent`, `AppContainer.kt`, `ViewModelTest`, `sampleRecipes`, `ShoppingDraft`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._