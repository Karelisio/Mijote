# Graph Report - Mijote  (2026-12-08)

## Corpus Check
- 337 files · ~170,412 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 130 file(s) not represented in the graph (top: .xml 120, (none) 3, .properties 2)
- WARNING: 130 of 502 files seen (26%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 3777 nodes · 11501 edges · 202 communities (105 shown, 97 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 579 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c49beccf`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PlannerPage.tsx
- App.tsx
- SettingsPage.tsx
- seed.ts
- devDependencies
- RecipeDetailScreen.kt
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
- Dp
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
- RecipeEditorScreen.kt
- ShoppingDraft
- textParser.ts
- scripts
- release
- IngredientParserTest
- ImportScreen
- ImportFromUrlTest
- BackupData.kt
- env
- CookWithScreen.kt
- MijoteNativePlugin
- with
- VoiceListener
- steps
- TestSupport.kt
- android.yml
- on
- assertequals
- OkHttpPageFetcher
- .prettierrc.json
- RecipeDetailScreen.kt
- tsconfig.json
- CookingScreen.kt
- ImportEndToEndTest.kt
- SettingsScreenTest.kt
- LegacyMigrationTest
- sampleRecipes
- mealWidgetContent
- Test
- PlanRepository
- ImageStore
- BackupTest
- CookingPage.tsx
- SettingsScreen.kt
- RecipeSummary
- RoomMigrationTest.kt
- TimerController
- i18n/index.ts
- MijoteDatabase
- types.ts
- parseRecipeText
- package.json
- DurationTest
- MainActivity
- Heuristics.kt
- RecipeEditorViewModel
- Context
- PlannerViewModel.kt
- defaultReminderAt
- RecipesViewModelTest.kt
- UpdateManagerTest
- ViewModelTest
- IntroScreen.kt
- RecipeCard.kt
- jsRegex
- Settings
- Releases.kt
- selectOrphanImages
- PrepReminderAlarms
- HtmlUtil.kt
- normalizeText
- RecipeEditorViewModelTest.kt
- JsonLd.kt
- addDays
- ReleaseInfo
- Js.kt
- duration.ts
- BackupWorkerTest.kt
- RecipeEditorViewModel.kt
- Mijote — consignes Claude Code
- TimerServiceTest.kt
- RecipeSort
- PermissionsViewModelTest.kt
- cooking/Timers.kt
- platform/PrepReminders.kt
- BackupsViewModel.kt
- import/index.ts
- ImportViewModelTest.kt
- PlanShoppingTest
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
- ShoppingDraftsTest
- TimerState
- WebViewClient
- ShoppingScreen.kt
- Recipe
- ImportError
- TimerAlarms.kt
- IngredientData
- markdownLines
- ImportViewModel
- ShoppingMerge.kt
- PrepKind
- RecipesListLaunchTest.kt
- @capacitor/cli
- ApkInstaller.kt
- UpdateStatus
- TimerReceiver.kt
- Test
- UpdateClient
- .onAction
- Factory
- @capacitor/clipboard
- jsdom@^30.1.1
- prettier@^3.9.9
- @types/node@^22.20.4
- TextRecognizer
- safeHttpUrl
- EditorModelTest
- WidgetBody
- MijoteApp
- mealWidgetContent
- Factory

## God Nodes (most connected - your core abstractions)
1. `MIcon()` - 86 edges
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
- `Choix de la v2` --references--> `AppContainer`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/AppContainer.kt
- `Choix de la v2` --references--> `ImageStore`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/data/ImageStore.kt
- `Choix de la v2` --references--> `OkHttpPageFetcher`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/data/OkHttpPageFetcher.kt
- `Choix de la v2` --references--> `RecipeRepository`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/data/RecipeRepository.kt
- `Choix de la v2` --references--> `textContent()`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/domain/HtmlUtil.kt

## Import Cycles
- None detected.

## Communities (202 total, 97 thin omitted)

### Community 0 - "PlannerPage.tsx"
Cohesion: 0.10
Nodes (66): createCollection(), deleteCollection(), renameCollection(), addMeal(), listMeals(), map(), CATEGORIES, BrowsePanel() (+58 more)

### Community 1 - "App.tsx"
Cohesion: 0.05
Nodes (66): framer-motion, react, react-dom, react-router-dom, App(), CookingPage, CookWithPage, ImportPage (+58 more)

### Community 2 - "SettingsPage.tsx"
Cohesion: 0.07
Nodes (55): @capacitor/filesystem@^8.1.3, jszip@^3.10.2, @capacitor/filesystem, jszip, createSamplePhotos(), rasterize(), SVGS, backupNow() (+47 more)

### Community 3 - "seed.ts"
Cohesion: 0.05
Nodes (36): init(), open(), createDriver(), enqueue(), written(), DbDriver, RawDb, Row (+28 more)

### Community 4 - "devDependencies"
Cohesion: 0.11
Nodes (20): devDependencies, @capacitor/assets@^3.0.5, @eslint/js@^9.39.5, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.7, globals@^17.12.0, @types/react-dom@^18.3.7, typescript-eslint@^8.70.1 (+12 more)

### Community 6 - "dependencies"
Cohesion: 0.07
Nodes (27): dependencies, @capacitor/android@^8.5.2, @capacitor/app@^8.1.1, @capacitor/app-launcher@^8.0.1, @capacitor/camera@^8.2.4, @capacitor-community/keep-awake@^8.0.1, @capacitor/core@^8.5.2, @capacitor/haptics@^8.0.2 (+19 more)

### Community 7 - "MijoteNavHost.kt"
Cohesion: 0.05
Nodes (19): BrowserScreen(), host(), BrowserRoute, CookingRoute, fixedRoute(), importViewModel(), MijoteNavHost(), RecipeDetailRoute (+11 more)

### Community 8 - "AppPermission"
Cohesion: 0.09
Nodes (16): AndroidPermissions, AppPermission, Battery, Camera, ExactAlarms, InstallPackages, Microphone, Notifications (+8 more)

### Community 9 - "ShoppingRepository"
Cohesion: 0.13
Nodes (5): ShoppingRepository, toDraft(), AisleGroup, ShoppingUiState, ShoppingViewModel

### Community 10 - "PortionsTest"
Cohesion: 0.17
Nodes (8): clean(), formatQuantity(), metricDisplayUnit(), metricStep(), roundSmart(), scaleIngredient(), scaleQuantity(), PortionsTest

### Community 11 - "compilerOptions"
Cohesion: 0.08
Nodes (23): compilerOptions, allowImportingTsExtensions, baseUrl, jsx, lib, module, moduleDetection, moduleResolution (+15 more)

### Community 12 - "editorModel.ts"
Cohesion: 0.20
Nodes (16): Ingredient, IngredientData, EditIngredient, EditSection, emptyState(), ingredientFromText(), recipeFromState(), stateFromImported() (+8 more)

### Community 13 - "RecipeDetailPage.tsx"
Cohesion: 0.09
Nodes (51): collectionIdsForRecipe(), setRecipeCollections(), removeMeal(), restoreMeal(), updateMeal(), assembleRecipe(), buildFtsQuery(), CHILD_QUERIES (+43 more)

### Community 15 - "heuristics.ts"
Cohesion: 0.27
Nodes (19): addToSection(), cleanSubName(), contentRoot(), emptyRecipe(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics() (+11 more)

### Community 16 - "Dp"
Cohesion: 0.07
Nodes (4): SwipeToDelete(), TimerRing(), MorphingHero(), PopHero()

### Community 17 - "Common.kt"
Cohesion: 0.15
Nodes (7): photoKey(), SharedElement(), titleKey(), FavoriteButton(), Meta(), RecipeCard(), RecipeRow()

### Community 18 - "jsonld.ts"
Cohesion: 0.25
Nodes (17): extractDurations(), extractImageUrl(), extractIngredientLines(), extractServings(), extractSteps(), findRecipeNode(), JsonRecord, mapNode() (+9 more)

### Community 19 - "LegacyMigrator.kt"
Cohesion: 0.13
Nodes (5): bindValue(), copyInto(), LegacyMigrationException, LegacyMigrator, MigrationResult

### Community 20 - "import/index.ts"
Cohesion: 0.20
Nodes (13): abortError(), base64ToBlob(), fetchBinary(), FetchOptions, fetchText(), isSuccess(), isTimeout(), proxiedUrl() (+5 more)

### Community 21 - "update.ts"
Cohesion: 0.25
Nodes (13): @capacitor/app, @capacitor/preferences, cleanNotes(), compareVersions(), GithubAsset, isGithubDownloadUrl(), parseRelease(), parseSha256Digest() (+5 more)

### Community 22 - "gen-icons.mjs"
Cohesion: 0.12
Nodes (8): base, body, NAMES, out, require, appVersion, devFetchProxy(), pkg

### Community 24 - "RecipeRepository"
Cohesion: 0.08
Nodes (5): DeletedRecipe, RecipeRepository, Collection, RecipeDetailUiState, RecipeDetailViewModel

### Community 25 - "AppContainer.kt"
Cohesion: 0.11
Nodes (7): AppContainer, StartupState, Failed, Migrating, Ready, resolveLang(), StartupTest

### Community 26 - "Theme.kt"
Cohesion: 0.16
Nodes (6): ThemeMode, Dark, Light, System, MijoteTheme(), seedColorScheme()

### Community 28 - "UpdateManager"
Cohesion: 0.16
Nodes (4): ApkInstall, UpdateManager, UpdateState, FakeInstaller

### Community 29 - "compilerOptions"
Cohesion: 0.13
Nodes (14): compilerOptions, allowImportingTsExtensions, lib, module, moduleDetection, moduleResolution, noEmit, skipLibCheck (+6 more)

### Community 30 - "RecipeEditorScreen.kt"
Cohesion: 0.08
Nodes (30): Text, categoryLabel(), difficultyLabel(), categoryColors(), CategoryPlaceholder(), categoryShape(), ConfirmDialog(), EmptyState() (+22 more)

### Community 31 - "ShoppingDraft"
Cohesion: 0.19
Nodes (8): buildMagoPayload(), buildMagoUrl(), decodeBase64Url(), encodeBase64Url(), MagoItem, MagoPayload, openMago(), MagoPayloadTest

### Community 32 - "textParser.ts"
Cohesion: 0.18
Nodes (14): analyzeText(), CATEGORY_KEYWORDS, TITLE_KEYWORDS, addToSection(), cleanSectionName(), DURATION_WORDS, INGREDIENT_START_RE, isHeading() (+6 more)

### Community 33 - "scripts"
Cohesion: 0.15
Nodes (13): scripts, assets, build, cap:sync, dev, format, format:check, icons:gen (+5 more)

### Community 34 - "release"
Cohesion: 0.18
Nodes (12): name, permissions, runs-on, jobs, build, release, contents, if (+4 more)

### Community 36 - "ImportScreen"
Cohesion: 0.20
Nodes (12): BrowsePanel(), ErrorMessage(), ImportScreen(), PhotoPanel(), ShapedIcon(), TextPanel(), UrlPanel(), ImportMode (+4 more)

### Community 37 - "ImportFromUrlTest"
Cohesion: 0.16
Nodes (11): asHtml(), classifyShare(), decodeHtml(), ImportException, importFromUrl(), normalizeUrl(), PageFetcher, SharedImport (+3 more)

### Community 38 - "BackupData.kt"
Cohesion: 0.11
Nodes (17): BackupArchive, BackupCollection, BackupData, BackupError, Code, Corrupted, Invalid, Newer (+9 more)

### Community 39 - "env"
Cohesion: 0.22
Nodes (9): ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, BRANCH, GH_TOKEN, PREV, TAG (+1 more)

### Community 40 - "CookWithScreen.kt"
Cohesion: 0.05
Nodes (6): readClipboard(), fullLine(), header(), RecipesScreen(), SearchField(), SortButton()

### Community 42 - "with"
Cohesion: 0.25
Nodes (8): with, cache-read-only, distribution, fetch-depth, if-no-files-found, java-version, name, path

### Community 43 - "VoiceListener"
Cohesion: 0.06
Nodes (13): listenBackoffMs(), parseVoiceCommand(), VoiceCommand, Next, Previous, Repeat, Timer, speechRecognitionAvailable() (+5 more)

### Community 44 - "steps"
Cohesion: 0.43
Nodes (7): steps, steps, id, if, name, run, uses

### Community 45 - "TestSupport.kt"
Cohesion: 0.16
Nodes (4): SettingsTest, DataTest, dump(), Rows

### Community 46 - "android.yml"
Cohesion: 0.33
Nodes (5): concurrency, cancel-in-progress, group, name, permissions

### Community 47 - "on"
Cohesion: 0.33
Nodes (6): on, pull_request, push, workflow_dispatch, branches, tags-ignore

### Community 49 - "OkHttpPageFetcher"
Cohesion: 0.11
Nodes (3): OkHttpPageFetcher, Callback, OkHttpPageFetcherTest

### Community 51 - ".prettierrc.json"
Cohesion: 0.50
Nodes (3): printWidth, singleQuote, trailingComma

### Community 52 - "RecipeDetailScreen.kt"
Cohesion: 0.07
Nodes (19): formatDay(), CardColors, DayCard(), entry(), MealMenu(), MealRow(), PlannerScreen(), WeekNav() (+11 more)

### Community 54 - "CookingScreen.kt"
Cohesion: 0.07
Nodes (12): Haptics, BottomNav(), CookingContent(), CookingScreen(), FinishedPage(), Immersive(), IngredientsChecklist(), Message() (+4 more)

### Community 61 - "sampleRecipes"
Cohesion: 0.14
Nodes (6): Seeder, I, sampleRecipes(), SeedRecipe, SeedSection, MijoteDaoTest

### Community 64 - "Test"
Cohesion: 0.06
Nodes (5): fixture(), GenericBlogHeuristicsTest, HtmlImportTest, JsonLdTest, s()

### Community 65 - "PlanRepository"
Cohesion: 0.20
Nodes (3): PlanRepository, ReminderAlarms, RemovedMeal

### Community 68 - "CookingPage.tsx"
Cohesion: 0.06
Nodes (53): @capacitor/core, @capacitor/haptics, @capacitor/local-notifications, ActiveTimersPill(), CookingPage(), go(), onSwipe(), TimerCard() (+45 more)

### Community 69 - "SettingsScreen.kt"
Cohesion: 0.17
Nodes (9): shareCacheFile(), shareFile(), BackupsScreen(), ChoiceRow(), ColorSwatches(), formatDateTime(), SectionTitle(), SettingsScreen() (+1 more)

### Community 70 - "RecipeSummary"
Cohesion: 0.21
Nodes (9): toSummary(), CookMatch, frequentIngredients(), matches(), matchRecipes(), RecipeSummary, itemKey(), singular() (+1 more)

### Community 71 - "RoomMigrationTest.kt"
Cohesion: 0.12
Nodes (4): RoomMigrationTest, long(), RecipeCardTest, ShortcutsTest

### Community 72 - "TimerController"
Cohesion: 0.10
Nodes (3): TimerController, CookingUiState, CookingViewModel

### Community 73 - "i18n/index.ts"
Cohesion: 0.06
Nodes (41): ErrorBoundary, State, startup(), StartupError(), getDb(), resetDb(), listPhotoPaths(), en (+33 more)

### Community 74 - "MijoteDatabase"
Cohesion: 0.21
Nodes (19): restoreBackupData(), AppMetaEntity, CollectionEntity, CollectionMember, CollectionRecipeEntity, IngredientEntity, MealPlanEntity, PrepReminderEntity (+11 more)

### Community 75 - "types.ts"
Cohesion: 0.08
Nodes (44): zustand, collectionMembership(), listCollections(), Row, deleteShoppingItems(), listShopping(), map(), parseTitles() (+36 more)

### Community 76 - "parseRecipeText"
Cohesion: 0.18
Nodes (9): ImportedSection, addToSection(), cleanSectionName(), isHeading(), looksLikeIngredientStart(), matchDurationLabel(), matchSubsectionHeader(), parseRecipeText() (+1 more)

### Community 77 - "package.json"
Cohesion: 0.11
Nodes (17): @capacitor-community/sqlite@^8.1.1, description, eslint@^9.39.5, @material-symbols/svg-400@^0.47.5, @types/react@^18.3.31, typescript@~5.9, engines, node (+9 more)

### Community 78 - "DurationTest"
Cohesion: 0.17
Nodes (6): num(), parseDuration(), parseHumanDuration(), parseIsoDuration(), jsRound(), DurationTest

### Community 79 - "MainActivity"
Cohesion: 0.15
Nodes (6): LanguagePref, En, Fr, System, MainActivity, AppLanguage

### Community 80 - "Heuristics.kt"
Cohesion: 0.33
Nodes (18): contentRoot(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics(), extractMarmiton(), extractOgImage(), extractTitle() (+10 more)

### Community 81 - "RecipeEditorViewModel"
Cohesion: 0.15
Nodes (4): SectionEditor(), StepEditor(), moved(), RecipeEditorViewModel

### Community 91 - "ViewModelTest"
Cohesion: 0.16
Nodes (4): FakeAlarms, PlannerViewModelTest, ViewModelTest, ShoppingViewModelTest

### Community 93 - "IntroScreen.kt"
Cohesion: 0.06
Nodes (21): formatMegabytes(), appContainer(), containerViewModel(), undoDelete(), rememberHaptics(), Counter, CounterRow(), IntroHost() (+13 more)

### Community 94 - "RecipeCard.kt"
Cohesion: 0.08
Nodes (15): formatIngredientLine(), recipeToText(), ShareLabels, DetectedTimer, detectTimers(), extraSeconds(), formatDuration(), unitSeconds() (+7 more)

### Community 95 - "jsRegex"
Cohesion: 0.20
Nodes (12): AisleLabel, guessCategoryFromTitle(), mapCategory(), mergeImported(), parseRecipeHtml(), resolveUrl(), jsRegex(), belongsToScope() (+4 more)

### Community 96 - "Settings"
Cohesion: 0.12
Nodes (4): parseLegacySettings(), Settings, SettingsRepository, UpdateCheckState

### Community 97 - "Releases.kt"
Cohesion: 0.21
Nodes (7): cleanNotes(), comparePrerelease(), compareVersions(), parseRelease(), parseSha256Digest(), parseVersion(), ReleasesTest

### Community 98 - "selectOrphanImages"
Cohesion: 0.25
Nodes (3): selectOrphanImages(), StoredImage, ImagesTest

### Community 100 - "HtmlUtil.kt"
Cohesion: 0.17
Nodes (9): allStrings(), closestMatching(), containsNode(), descendants(), firstString(), hostOf(), invoke(), metaProperty() (+1 more)

### Community 101 - "normalizeText"
Cohesion: 0.13
Nodes (6): FtsMatch, bm25(), ftsRow(), MealPlanEntry, buildFtsQuery(), normalizeText()

### Community 103 - "JsonLd.kt"
Cohesion: 0.32
Nodes (12): decodeEntities(), stripHtml(), extractDurations(), extractImageUrl(), extractJsonLd(), extractServings(), extractSteps(), findRecipeNode() (+4 more)

### Community 104 - "addDays"
Cohesion: 0.26
Nodes (8): addDays(), epochDay(), epochDayOf(), isoOf(), startOfWeek(), toIsoDate(), weekDays(), DatesTest

### Community 105 - "ReleaseInfo"
Cohesion: 0.22
Nodes (9): isGithubDownloadUrl(), ReleaseInfo, decideUpdate(), isAllowedDownloadHost(), isAutoCheckDue(), UpdateDecision, Available, UpToDate (+1 more)

### Community 106 - "Js.kt"
Cohesion: 0.15
Nodes (8): encodeUriComponent(), isJsSpace(), jsInt(), jsTrim(), RecipeSite, siteHost(), matchServings(), RecipeSitesTest

### Community 107 - "duration.ts"
Cohesion: 0.26
Nodes (9): HOUR_RE, ISO_NUM, ISO_RE, MINUTE_RE, parseDuration(), parseHumanDuration(), parseIsoDuration(), toNumber() (+1 more)

### Community 110 - "RecipeEditorViewModel.kt"
Cohesion: 0.25
Nodes (12): duplicateRecipe(), EditIngredient, EditSection, EditState, emptyState(), ingredientFromText(), recipeFromState(), stateFromImported() (+4 more)

### Community 111 - "Mijote — consignes Claude Code"
Cohesion: 0.22
Nodes (8): Architecture (`app/src/main/java/com/karelisio/mijote/`), Commandes, Contrat de migration v1 → v2 (ne jamais perdre de données), graphify (graphe du code, `pip install graphifyy` si absent), Mijote — consignes Claude Code, Orchestration (qualité d'abord), Releases, Standards

### Community 113 - "RecipeSort"
Cohesion: 0.09
Nodes (17): RecipeView, Grid, List, activeFilterCount(), filterRecipes(), pickRandom(), RecipeFilters, RecipeSort (+9 more)

### Community 115 - "cooking/Timers.kt"
Cohesion: 0.19
Nodes (5): ActiveTimersPill(), rememberNotificationPermissionRequest(), rememberNow(), TimerCard(), TimersSheet()

### Community 116 - "platform/PrepReminders.kt"
Cohesion: 0.07
Nodes (5): PrepReminderNotifications, PrepReminderReceiver, restorePrepReminders(), ShoppingTileService, TimerService

### Community 117 - "BackupsViewModel.kt"
Cohesion: 0.13
Nodes (4): BackupManager, LocalBackup, BackupsUiState, BackupsViewModel

### Community 121 - "import/index.ts"
Cohesion: 0.21
Nodes (19): ImportedRecipe, analyzeUrl(), browse(), done(), stillHere(), PendingImportState, mapCategory(), mergeImported() (+11 more)

### Community 138 - "LaunchLink"
Cohesion: 0.35
Nodes (3): deepLinkToPath(), LaunchLink, DeepLinkTest

### Community 140 - "TimerState"
Cohesion: 0.14
Nodes (3): formatClock(), CookTimer, TimerNotifications

### Community 141 - "Choix de la v2"
Cohesion: 0.18
Nodes (10): 1. Clé de signature (une seule fois), 2. Secrets GitHub (Settings → Secrets and variables → Actions), 3. Publier, Développement, Fonctionnalités, Intégration Mago, Mijote, Release (+2 more)

### Community 142 - "editorModel.ts"
Cohesion: 0.05
Nodes (82): vitest, Aisle, AISLE_LABELS, AISLES, compiled, guessAisle(), RULES, MAGO_CATEGORY_BY_AISLE (+74 more)

### Community 147 - "PendingImport"
Cohesion: 0.24
Nodes (7): Incoming, Link, SharedImage, SharedText, incomingOf(), PendingImport, IncomingTest

### Community 149 - "Units.kt"
Cohesion: 0.14
Nodes (12): formatUnit(), Rounding, METRIC, SPOON, WHOLE, unit(), UnitDef, UnitKind (+4 more)

### Community 150 - "ShoppingDraftsTest"
Cohesion: 0.17
Nodes (6): guessAisle(), manualDraft(), recipeToDrafts(), ShoppingDraft, ShoppingDraftsTest, ShoppingStoreTest

### Community 151 - "TimerState"
Cohesion: 0.13
Nodes (4): TimerStore, shouldRing(), TimerState, TimersTest

### Community 153 - "ShoppingScreen.kt"
Cohesion: 0.15
Nodes (11): formatAmount(), draftsToText(), shareText(), countText(), currentLang(), rememberSendToMago(), AddField(), ItemRow() (+3 more)

### Community 154 - "Recipe"
Cohesion: 0.09
Nodes (13): parseTitles(), titlesJson(), toDomain(), toEntity(), Ingredient, IngredientSection, JsNumberSerializer, Recipe (+5 more)

### Community 159 - "ImportError"
Cohesion: 0.29
Nodes (7): ImportError, Empty, Insecure, Network, NoRecipe, NoText, Timeout

### Community 161 - "IngredientData"
Cohesion: 0.33
Nodes (8): data(), IngredientData, Leading, matchUnit(), parseIngredientLine(), parseLeadingNumber(), UnitMatch, resolveUnit()

### Community 162 - "markdownLines"
Cohesion: 0.45
Nodes (5): inlineSpans(), markdownLines(), MdLine, MdSpan, MarkdownTest

### Community 164 - "ShoppingMerge.kt"
Cohesion: 0.15
Nodes (19): addDrafts(), addQuantities(), Amount, compatible(), DraftsAdded, Family, MASS, METRIC_VOLUME (+11 more)

### Community 165 - "PrepKind"
Cohesion: 0.20
Nodes (8): defaultReminderAt(), PrepKind, MARINATE, OVERNIGHT, SOAK, THAW, suggestPrep(), ReminderDraft

### Community 167 - "@capacitor/cli"
Cohesion: 0.50
Nodes (3): config, @capacitor/cli@^8.5.2, @capacitor/cli

### Community 169 - "UpdateStatus"
Cohesion: 0.25
Nodes (8): UpdateStatus, Available, Checking, Downloading, Error, Idle, Installing, UpToDate

### Community 196 - "safeHttpUrl"
Cohesion: 0.42
Nodes (3): normalizeSourceUrl(), safeHttpUrl(), UrlTest

### Community 198 - "WidgetBody"
Cohesion: 0.25
Nodes (5): loadThumbnail(), openLink(), WidgetBody(), WidgetData, categoryIcon()

### Community 199 - "MijoteApp"
Cohesion: 0.33
Nodes (4): textContent(), MijoteApp, Choix de la v2, compressImage()

### Community 200 - "mealWidgetContent"
Cohesion: 0.43
Nodes (5): MealWidgetContent, mealWidgetContent(), Empty, Planned, Suggestion

## Knowledge Gaps
- **65 isolated node(s):** `UpToDate`, `Migrating`, `Empty`, `MARINATE`, `OVERNIGHT` (+60 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 720 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **97 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Choix de la v2` connect `MijoteApp` to `ImageStore`, `ImportFromUrlTest`, `TimerReceiver.kt`, `Choix de la v2`, `MainActivity`, `OkHttpPageFetcher`, `PendingImport`, `BackupsViewModel.kt`, `RecipeRepository`, `AppContainer.kt`, `IntroFlowTest.kt`?**
  _High betweenness centrality (0.333) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `MIcon()` (e.g. with `rememberSendToMago()` and `SwipeToDelete()`) actually correct?**
  _`MIcon()` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `UpToDate`, `Migrating`, `Empty` to the rest of the system?**
  _65 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `PlannerPage.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.10336134453781512 - nodes in this community are weakly interconnected._
- **Why does `compressImage()` connect `MijoteApp` to `SettingsPage.tsx`?**
  _High betweenness centrality (0.328) - this node is a cross-community bridge._
- **Should `App.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.05351170568561873 - nodes in this community are weakly interconnected._
- **Why does `RecipeRepository` connect `RecipeRepository` to `ImageStore`, `selectOrphanImages`, `ImportScreen`, `PlanShoppingTest`, `MijoteApp`, `TimerController`, `CookWithScreen.kt`, `MijoteDatabase`, `RecipeEditorViewModel.kt`, `RecipeSort`, `RecipeEditorViewModel`, `BackupsViewModel.kt`, `PlannerViewModel.kt`, `AppContainer.kt`, `ImportEndToEndTest.kt`, `ViewModelTest`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._