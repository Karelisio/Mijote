# Graph Report - Mijote  (2026-12-08)

## Corpus Check
- 284 files · ~143,524 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 93 file(s) not represented in the graph (top: .xml 83, (none) 3, .properties 2)
- WARNING: 93 of 412 files seen (23%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 3078 nodes · 8971 edges · 168 communities (98 shown, 70 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 459 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a26d939a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- useT
- App.tsx
- backup.ts
- wasm.ts
- package.json
- ImportViewModel.kt
- dependencies
- MijoteNavHost.kt
- seed.ts
- RecipeEditorViewModel.kt
- PortionsTest
- compilerOptions
- store/recipes.ts
- RecipeDetailPage.tsx
- i18n/index.ts
- heuristics.ts
- MIcon
- merge.ts
- jsonld.ts
- microdata.ts
- import/index.ts
- update.ts
- gen-icons.mjs
- MijoteDao
- RecipeRepository
- AppContainer.kt
- Theme.kt
- PlannerPage.tsx
- BrowserScreen.kt
- compilerOptions
- store.ts
- timerDetect.ts
- textParser.ts
- scripts
- release
- IngredientParserTest
- RecipeEditorScreen.kt
- Import.kt
- BackupData.kt
- env
- CookWithScreen.kt
- MijoteNativePlugin
- with
- VoiceListener
- steps
- LegacyMigrationTest.kt
- android.yml
- on
- TestSupport.kt
- OkHttpPageFetcherTest.kt
- .prettierrc.json
- RecipeDetailScreen.kt
- tsconfig.json
- CookingScreen.kt
- ImportEndToEndTest.kt
- LegacyMigrationTest
- Settings.kt
- assertequals
- OkHttpPageFetcher
- Test
- LegacyMigrator
- RecipeEditorPage.tsx
- BackupTest
- CookingPage.tsx
- ImportScreen.kt
- MainActivity.kt
- StartupTest.kt
- TimerController
- SettingsPage.tsx
- MijoteDatabase
- payload.ts
- parseRecipeText
- openNativeDb
- DurationTest
- vitest
- Heuristics.kt
- newId
- RecipesViewModelTest.kt
- ViewModelTest.kt
- cooking/Timers.kt
- TimerDetectTest
- jsRegex
- ShoppingItem
- Releases.kt
- selectOrphanImages
- RecipesFilterTest
- HtmlUtil.kt
- normalizeText
- RecipeEditorViewModelTest.kt
- JsonLd.kt
- assertequals
- createDriver
- Js.kt
- duration.ts
- asserttrue
- LaunchLink
- Mijote — consignes Claude Code
- TimerServiceTest.kt
- RecipeSort
- .run
- RecipeEditorViewModel
- TimerService.kt
- BackupManager
- vite.config.ts
- ImportViewModelTest.kt
- TimerState
- Code
- AlarmRinger.kt
- TimerNotifications
- Choix de la v2
- editorModel.ts
- Recipes.kt
- PendingImport
- IncomingIntentTest.kt
- Units.kt
- portions.ts
- TimersTest
- units.ts
- formatAmount
- ingredientParser.ts
- TimerAlarms.kt
- IngredientData
- safeHttpUrl
- normalizeText
- IngredientParserTest.kt
- SampleRecipes.kt
- @capacitor/cli

## God Nodes (most connected - your core abstractions)
1. `MijoteDao` - 77 edges
2. `useT()` - 56 edges
3. `MIcon()` - 53 edges
4. `t()` - 52 edges
5. `IngredientParserTest` - 49 edges
6. `Icon()` - 49 edges
7. `react` - 45 edges
8. `RecipeEditorViewModel` - 44 edges
9. `HtmlImportTest` - 42 edges
10. `RecipeDetailPage()` - 42 edges

## Surprising Connections (you probably didn't know these)
- `Architecture (`app/src/main/java/com/karelisio/mijote/`)` --references--> `AppContainer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/mijote/AppContainer.kt
- `Choix de la v2` --references--> `MijoteApp`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/MijoteApp.kt
- `Choix de la v2` --references--> `RecipeRepository`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/data/RecipeRepository.kt
- `Choix de la v2` --references--> `textContent()`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/domain/HtmlUtil.kt
- `Choix de la v2` --references--> `PageFetcher`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/domain/Import.kt

## Import Cycles
- None detected.

## Communities (168 total, 70 thin omitted)

### Community 0 - "useT"
Cohesion: 0.08
Nodes (66): framer-motion, react, AISLE_LABELS, DEFAULT_SITE, RECIPE_SITES, RecipeSite, siteHost(), addMeal() (+58 more)

### Community 1 - "App.tsx"
Cohesion: 0.12
Nodes (24): App(), CookingPage, CookWithPage, ImportPage, ImportReviewPage, PageFallback(), PlannerPage, RecipeEditorPage (+16 more)

### Community 2 - "backup.ts"
Cohesion: 0.16
Nodes (23): jszip, listFullRecipes(), base64ToBytes(), createZip(), exportBackup(), importBackupFile(), LocalBackup, restoreLocalBackup() (+15 more)

### Community 3 - "wasm.ts"
Cohesion: 0.11
Nodes (8): open(), Row, SqlValue, loadModule(), OoDb, openWasmDb(), Sqlite3, WasmOptions

### Community 4 - "package.json"
Cohesion: 0.08
Nodes (37): description, devDependencies, @capacitor/assets@^3.0.5, eslint@^9.39.5, @eslint/js@^9.39.5, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.7, globals@^17.12.0 (+29 more)

### Community 5 - "ImportViewModel.kt"
Cohesion: 0.09
Nodes (20): BrowsePanel(), ErrorMessage(), ImportScreen(), PhotoPanel(), ShapedIcon(), TextPanel(), UrlPanel(), ImportError (+12 more)

### Community 6 - "dependencies"
Cohesion: 0.06
Nodes (31): dependencies, @capacitor/android@^8.5.2, @capacitor/app-launcher@^8.0.1, @capacitor/camera@^8.2.4, @capacitor/clipboard@^8.0.1, @capacitor-community/keep-awake@^8.0.1, @capacitor-community/sqlite@^8.1.1, @capacitor/filesystem@^8.1.3 (+23 more)

### Community 7 - "MijoteNavHost.kt"
Cohesion: 0.05
Nodes (20): appContainer(), AppSnackbar, categoryIcon(), containerViewModel(), SharedElement(), undoDelete(), BrowserRoute, CookingRoute (+12 more)

### Community 8 - "seed.ts"
Cohesion: 0.23
Nodes (13): init(), DbDriver, getMeta(), setMeta(), EN, FR, I, sampleRecipes() (+5 more)

### Community 9 - "RecipeEditorViewModel.kt"
Cohesion: 0.14
Nodes (3): CookingUiState, CookingViewModel, RecipeEditorUiState

### Community 10 - "PortionsTest"
Cohesion: 0.17
Nodes (8): clean(), formatQuantity(), metricDisplayUnit(), metricStep(), roundSmart(), scaleIngredient(), scaleQuantity(), PortionsTest

### Community 11 - "compilerOptions"
Cohesion: 0.08
Nodes (23): compilerOptions, allowImportingTsExtensions, baseUrl, jsx, lib, module, moduleDetection, moduleResolution (+15 more)

### Community 12 - "store/recipes.ts"
Cohesion: 0.13
Nodes (32): collectionMembership(), createCollection(), deleteCollection(), listCollections(), renameCollection(), CATEGORIES, Category, Collection (+24 more)

### Community 13 - "RecipeDetailPage.tsx"
Cohesion: 0.10
Nodes (47): collectionIdsForRecipe(), setRecipeCollections(), restoreMeal(), assembleRecipe(), buildFtsQuery(), CHILD_QUERIES, getRecipe(), IngredientRow (+39 more)

### Community 14 - "i18n/index.ts"
Cohesion: 0.06
Nodes (41): @capacitor/haptics, react-dom, zustand, ErrorBoundary, State, StartupError(), resetDb(), TimersState (+33 more)

### Community 15 - "heuristics.ts"
Cohesion: 0.27
Nodes (19): addToSection(), cleanSubName(), contentRoot(), emptyRecipe(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics() (+11 more)

### Community 16 - "MIcon"
Cohesion: 0.09
Nodes (25): Text, countText(), categoryColors(), CategoryPlaceholder(), categoryShape(), ConfirmDialog(), EmptyState(), MIcon() (+17 more)

### Community 17 - "merge.ts"
Cohesion: 0.40
Nodes (8): guessAisle(), addQuantities(), compatible(), Family, familyOf(), mergeDrafts(), mergeShopping(), tidy()

### Community 18 - "jsonld.ts"
Cohesion: 0.25
Nodes (17): extractDurations(), extractImageUrl(), extractIngredientLines(), extractServings(), extractSteps(), findRecipeNode(), JsonRecord, mapNode() (+9 more)

### Community 19 - "microdata.ts"
Cohesion: 0.22
Nodes (15): ImportedRecipe, PendingImportState, CATEGORY_KEYWORDS, mapCategory(), TITLE_KEYWORDS, mergeImported(), parseRecipeHtml(), extractJsonLd() (+7 more)

### Community 20 - "import/index.ts"
Cohesion: 0.14
Nodes (22): @capacitor/core@^8.5.2, @capacitor/core, analyzeUrl(), browse(), done(), stillHere(), abortError(), base64ToBlob() (+14 more)

### Community 21 - "update.ts"
Cohesion: 0.21
Nodes (15): @capacitor/app@^8.1.1, @capacitor/preferences@^8.0.1, @capacitor/app, @capacitor/preferences, cleanNotes(), compareVersions(), GithubAsset, isGithubDownloadUrl() (+7 more)

### Community 22 - "gen-icons.mjs"
Cohesion: 0.18
Nodes (5): base, body, NAMES, out, require

### Community 24 - "RecipeRepository"
Cohesion: 0.08
Nodes (5): DeletedRecipe, RecipeRepository, Collection, RecipeDetailUiState, RecipeDetailViewModel

### Community 25 - "AppContainer.kt"
Cohesion: 0.06
Nodes (13): AppContainer, StartupState, Failed, Migrating, Ready, ImageStore, OkHttpPageFetcher, textContent() (+5 more)

### Community 27 - "PlannerPage.tsx"
Cohesion: 0.23
Nodes (16): listMeals(), map(), removeMeal(), Row, MealSlot, label(), PlannerPage(), SLOTS (+8 more)

### Community 28 - "BrowserScreen.kt"
Cohesion: 0.10
Nodes (4): BrowserScreen(), WebChromeClient, WebViewClient, host()

### Community 29 - "compilerOptions"
Cohesion: 0.13
Nodes (14): compilerOptions, allowImportingTsExtensions, lib, module, moduleDetection, moduleResolution, noEmit, skipLibCheck (+6 more)

### Community 30 - "store.ts"
Cohesion: 0.25
Nodes (13): deleteShoppingItems(), listShopping(), map(), parseTitles(), replaceShopping(), Row, setChecked(), upsertShoppingItems() (+5 more)

### Community 31 - "timerDetect.ts"
Cohesion: 0.20
Nodes (12): DetectedTimer, detectTimers(), EXTRA_RE, extraSeconds(), HOURS, MAIN_RE, MINUTES, NOT_A_WORD (+4 more)

### Community 32 - "textParser.ts"
Cohesion: 0.22
Nodes (13): analyzeText(), addToSection(), cleanSectionName(), DURATION_WORDS, INGREDIENT_START_RE, isHeading(), looksLikeIngredientStart(), matchDurationLabel() (+5 more)

### Community 33 - "scripts"
Cohesion: 0.15
Nodes (13): scripts, assets, build, cap:sync, dev, format, format:check, icons:gen (+5 more)

### Community 34 - "release"
Cohesion: 0.18
Nodes (12): name, permissions, runs-on, jobs, build, release, contents, if (+4 more)

### Community 36 - "RecipeEditorScreen.kt"
Cohesion: 0.16
Nodes (13): categoryLabel(), difficultyLabel(), Text, EditorForm(), Heading(), IngredientEditor(), Label(), MinutesField() (+5 more)

### Community 37 - "Import.kt"
Cohesion: 0.17
Nodes (11): asHtml(), classifyShare(), decodeHtml(), ImportException, importFromUrl(), normalizeUrl(), PageFetcher, SharedImport (+3 more)

### Community 38 - "BackupData.kt"
Cohesion: 0.14
Nodes (12): BackupArchive, BackupCollection, BackupData, BackupError, isJsonNumber(), isJsonString(), isoDate(), isSafePhotoPath() (+4 more)

### Community 39 - "env"
Cohesion: 0.22
Nodes (9): ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, BRANCH, GH_TOKEN, PREV, TAG (+1 more)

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
Cohesion: 0.09
Nodes (6): bindValue(), DataTest, dump(), long(), Rows, V1Schema

### Community 46 - "android.yml"
Cohesion: 0.33
Nodes (5): concurrency, cancel-in-progress, group, name, permissions

### Community 47 - "on"
Cohesion: 0.33
Nodes (6): on, pull_request, push, workflow_dispatch, branches, tags-ignore

### Community 48 - "TestSupport.kt"
Cohesion: 0.12
Nodes (9): TimerStore, Ingredient, IngredientSection, JsNumberSerializer, Recipe, Step, exec(), LegacyDb (+1 more)

### Community 51 - ".prettierrc.json"
Cohesion: 0.50
Nodes (3): printWidth, singleQuote, trailingComma

### Community 52 - "RecipeDetailScreen.kt"
Cohesion: 0.08
Nodes (11): formatDuration(), photoKey(), titleKey(), FavoriteButton(), Meta(), RecipeCard(), RecipeRow(), BarButton() (+3 more)

### Community 54 - "CookingScreen.kt"
Cohesion: 0.11
Nodes (11): currentLang(), BottomNav(), CookingContent(), CookingScreen(), FinishedPage(), Immersive(), IngredientsChecklist(), Message() (+3 more)

### Community 60 - "Settings.kt"
Cohesion: 0.10
Nodes (10): LanguagePref, En, Fr, System, Settings, SettingsRepository, ThemeMode, Dark (+2 more)

### Community 61 - "assertequals"
Cohesion: 0.12
Nodes (3): sampleRecipes(), MijoteDaoTest, TextTest

### Community 64 - "Test"
Cohesion: 0.06
Nodes (5): fixture(), GenericBlogHeuristicsTest, HtmlImportTest, JsonLdTest, s()

### Community 65 - "LegacyMigrator"
Cohesion: 0.25
Nodes (4): copyInto(), LegacyMigrationException, LegacyMigrator, List

### Community 66 - "RecipeEditorPage.tsx"
Cohesion: 0.19
Nodes (13): Blocker, guardExternalNavigation(), setExternalNavBlocker(), stateFromRecipe(), RecipeEditor(), RecipeEditorPage(), useBackHandler(), Spinner() (+5 more)

### Community 68 - "CookingPage.tsx"
Cohesion: 0.09
Nodes (44): @capacitor/local-notifications, react-router-dom, backupNow(), listBackups(), runAutoBackup(), ActiveTimersPill(), CookingPage(), go() (+36 more)

### Community 70 - "MainActivity.kt"
Cohesion: 0.09
Nodes (4): MainActivity, AlarmActivity, StartupFailedScreen(), parseSeedColor()

### Community 73 - "SettingsPage.tsx"
Cohesion: 0.15
Nodes (20): startup(), getDb(), listPhotoPaths(), hydrated, LanguagePref, markHydrated(), preferencesStorage, settingsHydrated() (+12 more)

### Community 74 - "MijoteDatabase"
Cohesion: 0.22
Nodes (18): restoreBackupData(), AppMetaEntity, CollectionEntity, CollectionMember, CollectionRecipeEntity, IngredientEntity, MealPlanEntity, RecipeEntity (+10 more)

### Community 75 - "payload.ts"
Cohesion: 0.18
Nodes (14): Aisle, AISLES, compiled, RULES, MAGO_CATEGORY_BY_AISLE, MAGO_DEFAULT_CATEGORY, MAGO_IMPORT_URL, MAGO_PACKAGE (+6 more)

### Community 76 - "parseRecipeText"
Cohesion: 0.19
Nodes (8): addToSection(), cleanSectionName(), isHeading(), looksLikeIngredientStart(), matchDurationLabel(), matchSubsectionHeader(), parseRecipeText(), TextParserTest

### Community 78 - "DurationTest"
Cohesion: 0.20
Nodes (6): num(), parseDuration(), parseHumanDuration(), parseIsoDuration(), jsRound(), DurationTest

### Community 79 - "vitest"
Cohesion: 0.16
Nodes (14): vitest, Sql, getUserVersion(), LATEST_VERSION, migrate(), Migration, MigrationResult, MIGRATIONS (+6 more)

### Community 80 - "Heuristics.kt"
Cohesion: 0.31
Nodes (19): contentRoot(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics(), extractMarmiton(), extractOgImage(), extractTitle() (+11 more)

### Community 81 - "newId"
Cohesion: 0.16
Nodes (12): duplicateRecipe(), EditIngredient, EditSection, EditState, emptyState(), ingredientFromText(), recipeFromState(), stateFromImported() (+4 more)

### Community 93 - "cooking/Timers.kt"
Cohesion: 0.11
Nodes (6): formatClock(), ActiveTimersPill(), rememberNotificationPermissionRequest(), rememberNow(), TimerCard(), TimersSheet()

### Community 94 - "TimerDetectTest"
Cohesion: 0.23
Nodes (5): DetectedTimer, detectTimers(), extraSeconds(), unitSeconds(), TimerDetectTest

### Community 95 - "jsRegex"
Cohesion: 0.35
Nodes (8): mergeImported(), parseRecipeHtml(), resolveUrl(), belongsToScope(), extractMicrodata(), extractSteps(), getProp(), propValue()

### Community 96 - "ShoppingItem"
Cohesion: 0.08
Nodes (31): AisleLabel, guessAisle(), buildMagoPayload(), buildMagoUrl(), decodeBase64Url(), draftsToText(), encodeBase64Url(), MagoItem (+23 more)

### Community 97 - "Releases.kt"
Cohesion: 0.23
Nodes (9): cleanNotes(), comparePrerelease(), compareVersions(), isGithubDownloadUrl(), parseRelease(), parseSha256Digest(), parseVersion(), ReleaseInfo (+1 more)

### Community 98 - "selectOrphanImages"
Cohesion: 0.25
Nodes (3): selectOrphanImages(), StoredImage, ImagesTest

### Community 99 - "RecipesFilterTest"
Cohesion: 0.22
Nodes (8): CookMatch, frequentIngredients(), matches(), matchRecipes(), RecipeSummary, itemKey(), singular(), RecipesFilterTest

### Community 100 - "HtmlUtil.kt"
Cohesion: 0.17
Nodes (9): allStrings(), closestMatching(), containsNode(), descendants(), firstString(), hostOf(), invoke(), metaProperty() (+1 more)

### Community 101 - "normalizeText"
Cohesion: 0.28
Nodes (4): FtsMatch, ftsRow(), buildFtsQuery(), normalizeText()

### Community 103 - "JsonLd.kt"
Cohesion: 0.32
Nodes (12): decodeEntities(), stripHtml(), extractDurations(), extractImageUrl(), extractJsonLd(), extractServings(), extractSteps(), findRecipeNode() (+4 more)

### Community 104 - "assertequals"
Cohesion: 0.32
Nodes (8): addDays(), epochDay(), epochDayOf(), isoOf(), startOfWeek(), toIsoDate(), weekDays(), DatesTest

### Community 105 - "createDriver"
Cohesion: 0.26
Nodes (4): createDriver(), enqueue(), written(), RawDb

### Community 106 - "Js.kt"
Cohesion: 0.15
Nodes (8): encodeUriComponent(), isJsSpace(), jsInt(), jsTrim(), RecipeSite, siteHost(), matchServings(), RecipeSitesTest

### Community 107 - "duration.ts"
Cohesion: 0.29
Nodes (8): HOUR_RE, ISO_NUM, ISO_RE, MINUTE_RE, parseDuration(), parseHumanDuration(), parseIsoDuration(), toNumber()

### Community 109 - "asserttrue"
Cohesion: 0.15
Nodes (3): parseLegacySettings(), SettingsTest, MainActivityTest

### Community 110 - "LaunchLink"
Cohesion: 0.22
Nodes (6): guessCategoryFromTitle(), mapCategory(), deepLinkToPath(), LaunchLink, jsRegex(), DeepLinkTest

### Community 111 - "Mijote — consignes Claude Code"
Cohesion: 0.13
Nodes (11): MijoteApp, TimerReceiver, TimerRestoreReceiver, Architecture (`app/src/main/java/com/karelisio/mijote/`), Commandes, Contrat de migration v1 → v2 (ne jamais perdre de données), graphify (graphe du code, `pip install graphifyy` si absent), Mijote — consignes Claude Code (+3 more)

### Community 113 - "RecipeSort"
Cohesion: 0.09
Nodes (16): RecipeView, Grid, activeFilterCount(), filterRecipes(), pickRandom(), RecipeFilters, RecipeSort, RATING (+8 more)

### Community 114 - ".run"
Cohesion: 0.36
Nodes (7): updateMeal(), deleteRecipe(), hasFts(), insertFtsRow(), rebuildFtsIndex(), saveRecipeTx(), writeFts()

### Community 115 - "RecipeEditorViewModel"
Cohesion: 0.18
Nodes (4): SectionEditor(), StepEditor(), moved(), RecipeEditorViewModel

### Community 121 - "vite.config.ts"
Cohesion: 0.20
Nodes (7): vite@^8.3.1, @vitejs/plugin-react@^6.1.1, vite, @vitejs/plugin-react, appVersion, devFetchProxy(), pkg

### Community 138 - "Code"
Cohesion: 0.40
Nodes (5): Code, Corrupted, Invalid, Newer, SafetyFailed

### Community 141 - "Choix de la v2"
Cohesion: 0.18
Nodes (10): 1. Clé de signature (une seule fois), 2. Secrets GitHub (Settings → Secrets and variables → Actions), 3. Publier, Développement, Fonctionnalités, Intégration Mago, Mijote, Release (+2 more)

### Community 142 - "editorModel.ts"
Cohesion: 0.06
Nodes (50): formatUnit(), createSamplePhotos(), rasterize(), SVGS, SeedRecipe, Difficulty, Ingredient, IngredientData (+42 more)

### Community 146 - "Recipes.kt"
Cohesion: 0.20
Nodes (6): bm25(), parseTitles(), titlesJson(), toDomain(), toEntity(), toSummary()

### Community 147 - "PendingImport"
Cohesion: 0.21
Nodes (7): Incoming, Link, SharedImage, SharedText, incomingOf(), PendingImport, IncomingTest

### Community 149 - "Units.kt"
Cohesion: 0.24
Nodes (10): Rounding, METRIC, SPOON, WHOLE, unit(), UnitDef, UnitKind, COUNT (+2 more)

### Community 150 - "portions.ts"
Cohesion: 0.33
Nodes (10): getUnit(), clean(), formatQuantity(), FRACTIONS, metricDisplayUnit(), metricStep(), roundSmart(), scaleIngredient() (+2 more)

### Community 152 - "units.ts"
Cohesion: 0.29
Nodes (6): aliasMap, byKey, UNIT_ALIASES_LONGEST_FIRST, UnitDef, UnitKind, UNITS

### Community 153 - "formatAmount"
Cohesion: 0.27
Nodes (6): formatAmount(), formatIngredientLine(), formatMegabytes(), recipeToText(), ShareLabels, FormatTest

### Community 154 - "ingredientParser.ts"
Cohesion: 0.23
Nodes (11): resolveUnit(), save(), addFromInput(), LeadingNumber, matchUnit(), MIXED_UNICODE_RE, parseIngredientLine(), parseLeadingNumber() (+3 more)

### Community 161 - "IngredientData"
Cohesion: 0.33
Nodes (8): data(), IngredientData, Leading, matchUnit(), parseIngredientLine(), parseLeadingNumber(), UnitMatch, resolveUnit()

### Community 162 - "safeHttpUrl"
Cohesion: 0.38
Nodes (3): normalizeSourceUrl(), safeHttpUrl(), UrlTest

### Community 163 - "normalizeText"
Cohesion: 0.39
Nodes (8): normalizeText(), CookMatch, frequentIngredients(), matches(), matchRecipes(), STAPLES, itemKey(), singular()

### Community 166 - "SampleRecipes.kt"
Cohesion: 0.83
Nodes (3): I, SeedRecipe, SeedSection

### Community 167 - "@capacitor/cli"
Cohesion: 0.50
Nodes (3): config, @capacitor/cli@^8.5.2, @capacitor/cli

## Knowledge Gaps
- **42 isolated node(s):** `Migrating`, `Next`, `Previous`, `Repeat`, `Timer` (+37 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 643 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **70 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Choix de la v2` connect `AppContainer.kt` to `Import.kt`, `Choix de la v2`, `Mijote — consignes Claude Code`, `PendingImport`, `RecipeRepository`, `PlannerPage.tsx`?**
  _High betweenness centrality (0.428) - this node is a cross-community bridge._
- **What connects `Migrating`, `Next`, `Previous` to the rest of the system?**
  _42 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `useT` be split into smaller, more focused modules?**
  _Cohesion score 0.08421052631578947 - nodes in this community are weakly interconnected._
- **Why does `formatDay()` connect `PlannerPage.tsx` to `useT`, `AppContainer.kt`?**
  _High betweenness centrality (0.338) - this node is a cross-community bridge._
- **Should `App.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.12258064516129032 - nodes in this community are weakly interconnected._
- **Why does `RecipeRepository` connect `RecipeRepository` to `selectOrphanImages`, `ImportViewModel.kt`, `CookWithScreen.kt`, `RecipeEditorViewModel.kt`, `MijoteDatabase`, `RecipeSort`, `RecipeEditorViewModel`, `BackupManager`, `AppContainer.kt`, `ViewModelTest.kt`?**
  _High betweenness centrality (0.154) - this node is a cross-community bridge._
- **Should `wasm.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.11067193675889328 - nodes in this community are weakly interconnected._