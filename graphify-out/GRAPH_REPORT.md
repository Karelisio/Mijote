# Graph Report - Mijote  (2026-12-08)

## Corpus Check
- 265 files · ~134,215 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 84 file(s) not represented in the graph (top: .xml 74, (none) 3, .properties 2)
- WARNING: 84 of 384 files seen (22%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2778 nodes · 8084 edges · 159 communities (95 shown, 64 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 426 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a1012ea3`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- CookingPage.tsx
- App.tsx
- backup.ts
- wasm.ts
- package.json
- ImportViewModel.kt
- dependencies
- MijoteNavHost.kt
- seed.ts
- RecipeDetailViewModel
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
- ShoppingPage.tsx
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
- Components.kt
- steps
- LegacyMigrationTest.kt
- android.yml
- on
- TestSupport.kt
- OkHttpPageFetcherTest.kt
- .prettierrc.json
- RecipeDetailScreen.kt
- tsconfig.json
- ImageStore.kt
- ImportEndToEndTest.kt
- LegacyMigrationTest
- Settings.kt
- sampleRecipes
- OkHttpPageFetcher
- Test
- LegacyMigrator.kt
- useT
- BackupTest
- CookingPage.tsx
- ImportScreen.kt
- MainActivity.kt
- StartupTest.kt
- main.tsx
- SettingsPage.tsx
- MijoteDatabase
- payload.ts
- parseRecipeText
- openNativeDb
- DurationTest
- vitest
- Heuristics.kt
- RecipeEditorViewModel
- RecipesViewModelTest.kt
- ViewModelTest.kt
- mergeShopping
- TimerDetectTest
- jsRegex
- buildMagoPayload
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
- SettingsTest.kt
- LaunchLink
- Mijote — consignes Claude Code
- RecipesListLaunchTest.kt
- RecipeSort
- repos/recipes.ts
- MainActivityTest.kt
- ShoppingItem
- BackupManager
- import/index.ts
- ImportViewModelTest.kt
- Test
- Code
- ShoppingMerge.kt
- Choix de la v2
- images.ts
- Recipes.kt
- PendingImport
- IncomingIntentTest.kt
- Units.kt
- portions.ts
- ImportError
- units.ts
- shareCard.ts

## God Nodes (most connected - your core abstractions)
1. `MijoteDao` - 77 edges
2. `useT()` - 56 edges
3. `t()` - 52 edges
4. `IngredientParserTest` - 49 edges
5. `Icon()` - 49 edges
6. `MIcon()` - 45 edges
7. `react` - 45 edges
8. `RecipeEditorViewModel` - 44 edges
9. `HtmlImportTest` - 42 edges
10. `RecipeDetailPage()` - 42 edges

## Surprising Connections (you probably didn't know these)
- `Architecture (`app/src/main/java/com/karelisio/mijote/`)` --references--> `AppContainer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/mijote/AppContainer.kt
- `Choix de la v2` --references--> `AppContainer`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/AppContainer.kt
- `Choix de la v2` --references--> `ImageStore`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/data/ImageStore.kt
- `Choix de la v2` --references--> `OkHttpPageFetcher`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/data/OkHttpPageFetcher.kt
- `Choix de la v2` --references--> `PageFetcher`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/domain/Import.kt

## Import Cycles
- None detected.

## Communities (159 total, 64 thin omitted)

### Community 0 - "CookingPage.tsx"
Cohesion: 0.09
Nodes (37): framer-motion, react, react-dom, react-router-dom, DEFAULT_SITE, RECIPE_SITES, RecipeSite, siteHost() (+29 more)

### Community 1 - "App.tsx"
Cohesion: 0.10
Nodes (29): App(), CookingPage, CookWithPage, ImportPage, ImportReviewPage, PageFallback(), PlannerPage, RecipeEditorPage (+21 more)

### Community 2 - "backup.ts"
Cohesion: 0.13
Nodes (29): jszip, LATEST_VERSION, listShopping(), map(), parseTitles(), backupNow(), base64ToBytes(), createZip() (+21 more)

### Community 3 - "wasm.ts"
Cohesion: 0.11
Nodes (8): open(), Row, SqlValue, loadModule(), OoDb, openWasmDb(), Sqlite3, WasmOptions

### Community 4 - "package.json"
Cohesion: 0.07
Nodes (40): config, description, devDependencies, @capacitor/assets@^3.0.5, @capacitor/cli@^8.5.2, eslint@^9.39.5, @eslint/js@^9.39.5, eslint-plugin-react-hooks@^7.1.1 (+32 more)

### Community 5 - "ImportViewModel.kt"
Cohesion: 0.14
Nodes (5): ImportMode, Browse, Photo, Url, ImportViewModel

### Community 6 - "dependencies"
Cohesion: 0.07
Nodes (30): dependencies, @capacitor/android@^8.5.2, @capacitor/app-launcher@^8.0.1, @capacitor/camera@^8.2.4, @capacitor/clipboard@^8.0.1, @capacitor-community/keep-awake@^8.0.1, @capacitor-community/sqlite@^8.1.1, @capacitor/core@^8.5.2 (+22 more)

### Community 7 - "MijoteNavHost.kt"
Cohesion: 0.05
Nodes (20): appContainer(), AppSnackbar, categoryIcon(), containerViewModel(), currentLang(), undoDelete(), BrowserRoute, ComingSoonScreen() (+12 more)

### Community 8 - "seed.ts"
Cohesion: 0.18
Nodes (16): init(), DbDriver, getMeta(), setMeta(), createSamplePhotos(), rasterize(), SVGS, EN (+8 more)

### Community 10 - "PortionsTest"
Cohesion: 0.17
Nodes (8): clean(), formatQuantity(), metricDisplayUnit(), metricStep(), roundSmart(), scaleIngredient(), scaleQuantity(), PortionsTest

### Community 11 - "compilerOptions"
Cohesion: 0.08
Nodes (23): compilerOptions, allowImportingTsExtensions, baseUrl, jsx, lib, module, moduleDetection, moduleResolution (+15 more)

### Community 12 - "store/recipes.ts"
Cohesion: 0.13
Nodes (23): SeedRecipe, CATEGORIES, Category, DIFFICULTIES, Difficulty, Ingredient, IngredientSection, RecipeSummary (+15 more)

### Community 13 - "RecipeDetailPage.tsx"
Cohesion: 0.13
Nodes (38): collectionIdsForRecipe(), collectionMembership(), createCollection(), deleteCollection(), listCollections(), renameCollection(), setRecipeCollections(), getRecipe() (+30 more)

### Community 14 - "i18n/index.ts"
Cohesion: 0.07
Nodes (35): State, StartupError(), IngredientData, Recipe, BackupData, EditIngredient, EditSection, emptyState() (+27 more)

### Community 15 - "heuristics.ts"
Cohesion: 0.27
Nodes (19): addToSection(), cleanSubName(), contentRoot(), emptyRecipe(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics() (+11 more)

### Community 16 - "MIcon"
Cohesion: 0.17
Nodes (19): Text, countText(), ConfirmDialog(), EmptyState(), MIcon(), RatingStars(), SheetItem(), Stepper() (+11 more)

### Community 17 - "merge.ts"
Cohesion: 0.20
Nodes (17): guessAisle(), getUnit(), CookMatch, frequentIngredients(), matches(), matchRecipes(), STAPLES, addQuantities() (+9 more)

### Community 18 - "jsonld.ts"
Cohesion: 0.25
Nodes (17): extractDurations(), extractImageUrl(), extractIngredientLines(), extractServings(), extractSteps(), findRecipeNode(), JsonRecord, mapNode() (+9 more)

### Community 19 - "microdata.ts"
Cohesion: 0.44
Nodes (8): mapCategory(), belongsToScope(), extractMicrodata(), extractServingsFromText(), extractSteps(), getProp(), propValue(), resolveUrl()

### Community 20 - "import/index.ts"
Cohesion: 0.20
Nodes (13): abortError(), base64ToBlob(), fetchBinary(), FetchOptions, fetchText(), isSuccess(), isTimeout(), proxiedUrl() (+5 more)

### Community 21 - "update.ts"
Cohesion: 0.21
Nodes (15): @capacitor/app@^8.1.1, @capacitor/preferences@^8.0.1, @capacitor/app, @capacitor/preferences, cleanNotes(), compareVersions(), GithubAsset, isGithubDownloadUrl() (+7 more)

### Community 22 - "gen-icons.mjs"
Cohesion: 0.11
Nodes (12): vite@^8.3.1, @vitejs/plugin-react@^6.1.1, vite, @vitejs/plugin-react, base, body, NAMES, out (+4 more)

### Community 24 - "RecipeRepository"
Cohesion: 0.13
Nodes (3): DeletedRecipe, RecipeRepository, Collection

### Community 25 - "AppContainer.kt"
Cohesion: 0.13
Nodes (8): AppContainer, StartupState, Failed, Migrating, Ready, resolveLang(), MlKitTextRecognizer, TextRecognizer

### Community 26 - "Theme.kt"
Cohesion: 0.11
Nodes (8): ThemeMode, Dark, Light, System, categoryColors(), MijoteTheme(), parseSeedColor(), seedColorScheme()

### Community 27 - "PlannerPage.tsx"
Cohesion: 0.19
Nodes (19): addMeal(), listMeals(), map(), removeMeal(), restoreMeal(), Row, MealPlanEntry, MealSlot (+11 more)

### Community 28 - "BrowserScreen.kt"
Cohesion: 0.09
Nodes (4): BrowserScreen(), WebChromeClient, WebViewClient, host()

### Community 29 - "compilerOptions"
Cohesion: 0.13
Nodes (14): compilerOptions, allowImportingTsExtensions, lib, module, moduleDetection, moduleResolution, noEmit, skipLibCheck (+6 more)

### Community 30 - "ShoppingPage.tsx"
Cohesion: 0.09
Nodes (37): zustand, AISLE_LABELS, AISLES, resolveUnit(), deleteShoppingItems(), replaceShopping(), Row, setChecked() (+29 more)

### Community 31 - "timerDetect.ts"
Cohesion: 0.20
Nodes (12): DetectedTimer, detectTimers(), EXTRA_RE, extraSeconds(), HOURS, MAIN_RE, MINUTES, NOT_A_WORD (+4 more)

### Community 32 - "textParser.ts"
Cohesion: 0.24
Nodes (12): addToSection(), cleanSectionName(), DURATION_WORDS, INGREDIENT_START_RE, isHeading(), looksLikeIngredientStart(), matchDurationLabel(), matchServings() (+4 more)

### Community 33 - "scripts"
Cohesion: 0.15
Nodes (13): scripts, assets, build, cap:sync, dev, format, format:check, icons:gen (+5 more)

### Community 34 - "release"
Cohesion: 0.18
Nodes (12): name, permissions, runs-on, jobs, build, release, contents, if (+4 more)

### Community 35 - "IngredientParserTest"
Cohesion: 0.06
Nodes (17): formatAmount(), formatIngredientLine(), formatMegabytes(), recipeToText(), ShareLabels, data(), IngredientData, Leading (+9 more)

### Community 36 - "RecipeEditorScreen.kt"
Cohesion: 0.14
Nodes (14): categoryLabel(), difficultyLabel(), Text, EditorForm(), Heading(), IngredientEditor(), Label(), MinutesField() (+6 more)

### Community 37 - "Import.kt"
Cohesion: 0.17
Nodes (11): asHtml(), classifyShare(), decodeHtml(), ImportException, importFromUrl(), normalizeUrl(), PageFetcher, SharedImport (+3 more)

### Community 38 - "BackupData.kt"
Cohesion: 0.14
Nodes (13): BackupArchive, BackupCollection, BackupData, BackupError, collectBackupData(), isJsonNumber(), isJsonString(), isoDate() (+5 more)

### Community 39 - "env"
Cohesion: 0.22
Nodes (9): ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, BRANCH, GH_TOKEN, PREV, TAG (+1 more)

### Community 40 - "CookWithScreen.kt"
Cohesion: 0.06
Nodes (4): CookWithScreen(), CookWithUiState, CookWithViewModel, MatchRow()

### Community 42 - "with"
Cohesion: 0.25
Nodes (8): with, cache-read-only, distribution, fetch-depth, if-no-files-found, java-version, name, path

### Community 43 - "Components.kt"
Cohesion: 0.10
Nodes (3): CategoryPlaceholder(), categoryShape(), RecipeImage()

### Community 44 - "steps"
Cohesion: 0.43
Nodes (7): steps, steps, id, if, name, run, uses

### Community 45 - "LegacyMigrationTest.kt"
Cohesion: 0.08
Nodes (4): dump(), Rows, IncomingTest, RecipeSitesTest

### Community 46 - "android.yml"
Cohesion: 0.33
Nodes (5): concurrency, cancel-in-progress, group, name, permissions

### Community 47 - "on"
Cohesion: 0.33
Nodes (6): on, pull_request, push, workflow_dispatch, branches, tags-ignore

### Community 48 - "TestSupport.kt"
Cohesion: 0.10
Nodes (10): Ingredient, IngredientSection, JsNumberSerializer, Recipe, Step, DataTest, exec(), LegacyDb (+2 more)

### Community 51 - ".prettierrc.json"
Cohesion: 0.50
Nodes (3): printWidth, singleQuote, trailingComma

### Community 52 - "RecipeDetailScreen.kt"
Cohesion: 0.07
Nodes (12): formatDuration(), photoKey(), SharedElement(), titleKey(), FavoriteButton(), Meta(), RecipeCard(), RecipeRow() (+4 more)

### Community 60 - "Settings.kt"
Cohesion: 0.15
Nodes (6): LanguagePref, En, Fr, System, Settings, SettingsRepository

### Community 61 - "sampleRecipes"
Cohesion: 0.24
Nodes (5): I, sampleRecipes(), SeedRecipe, SeedSection, MijoteDaoTest

### Community 64 - "Test"
Cohesion: 0.06
Nodes (5): fixture(), GenericBlogHeuristicsTest, HtmlImportTest, JsonLdTest, s()

### Community 65 - "LegacyMigrator.kt"
Cohesion: 0.12
Nodes (4): bindValue(), copyInto(), LegacyMigrationException, LegacyMigrator

### Community 66 - "useT"
Cohesion: 0.16
Nodes (42): BrowsePanel(), ImportPage(), AddMealSheet(), PlannerPage(), CollectionsSheet(), CookWithPage(), add(), update() (+34 more)

### Community 68 - "CookingPage.tsx"
Cohesion: 0.09
Nodes (39): @capacitor/core, @capacitor/haptics, @capacitor/local-notifications, ActiveTimersPill(), CookingPage(), go(), onSwipe(), TimerCard() (+31 more)

### Community 69 - "ImportScreen.kt"
Cohesion: 0.08
Nodes (9): BrowsePanel(), ErrorMessage(), ImportScreen(), PhotoPanel(), readClipboard(), ShapedIcon(), TextPanel(), UrlPanel() (+1 more)

### Community 72 - "main.tsx"
Cohesion: 0.16
Nodes (8): @capacitor/splash-screen@^8.0.2, @capacitor/splash-screen, ErrorBoundary, resetDb(), boot(), hideSplash(), root, installRipple()

### Community 73 - "SettingsPage.tsx"
Cohesion: 0.11
Nodes (33): startup(), getDb(), listPhotoPaths(), formatMegabytes(), BACKUP_ERRORS, pickZip(), SettingsPage(), UpdateSection() (+25 more)

### Community 74 - "MijoteDatabase"
Cohesion: 0.22
Nodes (18): restoreBackupData(), AppMetaEntity, CollectionEntity, CollectionMember, CollectionRecipeEntity, IngredientEntity, MealPlanEntity, RecipeEntity (+10 more)

### Community 75 - "payload.ts"
Cohesion: 0.18
Nodes (15): Aisle, compiled, RULES, MAGO_CATEGORY_BY_AISLE, MAGO_DEFAULT_CATEGORY, MAGO_IMPORT_URL, MAGO_PACKAGE, formatUnit() (+7 more)

### Community 76 - "parseRecipeText"
Cohesion: 0.18
Nodes (9): ImportedSection, addToSection(), cleanSectionName(), isHeading(), looksLikeIngredientStart(), matchDurationLabel(), matchSubsectionHeader(), parseRecipeText() (+1 more)

### Community 78 - "DurationTest"
Cohesion: 0.19
Nodes (6): num(), parseDuration(), parseHumanDuration(), parseIsoDuration(), jsRound(), DurationTest

### Community 79 - "vitest"
Cohesion: 0.14
Nodes (14): vitest, Sql, getUserVersion(), migrate(), Migration, MigrationResult, MIGRATIONS, freshTakeLaunchPath() (+6 more)

### Community 80 - "Heuristics.kt"
Cohesion: 0.33
Nodes (18): contentRoot(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics(), extractMarmiton(), extractOgImage(), extractTitle() (+10 more)

### Community 81 - "RecipeEditorViewModel"
Cohesion: 0.08
Nodes (19): duplicateRecipe(), EditIngredient, EditSection, EditState, emptyState(), ingredientFromText(), recipeFromState(), stateFromImported() (+11 more)

### Community 93 - "mergeShopping"
Cohesion: 0.30
Nodes (5): guessAisle(), itemKey(), mergeDrafts(), mergeShopping(), ShoppingMergeTest

### Community 94 - "TimerDetectTest"
Cohesion: 0.22
Nodes (6): DetectedTimer, detectTimers(), extraSeconds(), formatClock(), unitSeconds(), TimerDetectTest

### Community 95 - "jsRegex"
Cohesion: 0.20
Nodes (12): AisleLabel, guessCategoryFromTitle(), mapCategory(), mergeImported(), parseRecipeHtml(), resolveUrl(), jsRegex(), belongsToScope() (+4 more)

### Community 96 - "buildMagoPayload"
Cohesion: 0.26
Nodes (9): buildMagoPayload(), buildMagoUrl(), decodeBase64Url(), draftsToText(), encodeBase64Url(), MagoItem, MagoPayload, ShoppingDraft (+1 more)

### Community 97 - "Releases.kt"
Cohesion: 0.23
Nodes (9): cleanNotes(), comparePrerelease(), compareVersions(), isGithubDownloadUrl(), parseRelease(), parseSha256Digest(), parseVersion(), ReleaseInfo (+1 more)

### Community 98 - "selectOrphanImages"
Cohesion: 0.25
Nodes (3): selectOrphanImages(), StoredImage, ImagesTest

### Community 99 - "RecipesFilterTest"
Cohesion: 0.24
Nodes (6): CookMatch, frequentIngredients(), matches(), matchRecipes(), RecipeSummary, RecipesFilterTest

### Community 100 - "HtmlUtil.kt"
Cohesion: 0.17
Nodes (9): allStrings(), closestMatching(), containsNode(), descendants(), firstString(), hostOf(), invoke(), metaProperty() (+1 more)

### Community 101 - "normalizeText"
Cohesion: 0.15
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
Cohesion: 0.22
Nodes (7): encodeUriComponent(), isJsSpace(), jsInt(), jsTrim(), RecipeSite, siteHost(), matchServings()

### Community 107 - "duration.ts"
Cohesion: 0.29
Nodes (8): HOUR_RE, ISO_NUM, ISO_RE, MINUTE_RE, parseDuration(), parseHumanDuration(), parseIsoDuration(), toNumber()

### Community 110 - "LaunchLink"
Cohesion: 0.35
Nodes (3): deepLinkToPath(), LaunchLink, DeepLinkTest

### Community 111 - "Mijote — consignes Claude Code"
Cohesion: 0.17
Nodes (9): MijoteApp, Architecture (`app/src/main/java/com/karelisio/mijote/`), Commandes, Contrat de migration v1 → v2 (ne jamais perdre de données), graphify (graphe du code, `pip install graphifyy` si absent), Mijote — consignes Claude Code, Releases, Sous-agents (orchestration) (+1 more)

### Community 113 - "RecipeSort"
Cohesion: 0.10
Nodes (17): RecipeView, Grid, List, activeFilterCount(), filterRecipes(), pickRandom(), RecipeFilters, RecipeSort (+9 more)

### Community 114 - "repos/recipes.ts"
Cohesion: 0.14
Nodes (21): normalizeText(), updateMeal(), assembleRecipe(), buildFtsQuery(), CHILD_QUERIES, deleteRecipe(), hasFts(), IngredientRow (+13 more)

### Community 116 - "ShoppingItem"
Cohesion: 0.32
Nodes (5): ShoppingItem, addDrafts(), DraftsAdded, restoreItems(), ShoppingStoreTest

### Community 121 - "import/index.ts"
Cohesion: 0.20
Nodes (13): ImportedRecipe, analyzeText(), analyzeUrl(), browse(), done(), stillHere(), PendingImportState, normalizeUrl() (+5 more)

### Community 138 - "Code"
Cohesion: 0.40
Nodes (5): Code, Corrupted, Invalid, Newer, SafetyFailed

### Community 139 - "ShoppingMerge.kt"
Cohesion: 0.23
Nodes (13): addQuantities(), Amount, compatible(), Family, MASS, METRIC_VOLUME, SPOON, FamilyOf (+5 more)

### Community 141 - "Choix de la v2"
Cohesion: 0.14
Nodes (13): textContent(), 1. Clé de signature (une seule fois), 2. Secrets GitHub (Settings → Secrets and variables → Actions), 3. Publier, Choix de la v2, Développement, Fonctionnalités, Intégration Mago (+5 more)

### Community 142 - "images.ts"
Cohesion: 0.22
Nodes (12): base64ToBlob(), collectOrphanImages(), deleteImage(), IMAGE_DIR, imageUrl(), listImages(), ORPHAN_GRACE_MS, readImageBase64() (+4 more)

### Community 146 - "Recipes.kt"
Cohesion: 0.18
Nodes (6): bm25(), parseTitles(), titlesJson(), toDomain(), toEntity(), toSummary()

### Community 147 - "PendingImport"
Cohesion: 0.26
Nodes (6): Incoming, Link, SharedImage, SharedText, incomingOf(), PendingImport

### Community 149 - "Units.kt"
Cohesion: 0.24
Nodes (10): Rounding, METRIC, SPOON, WHOLE, unit(), UnitDef, UnitKind, COUNT (+2 more)

### Community 150 - "portions.ts"
Cohesion: 0.33
Nodes (9): clean(), formatQuantity(), FRACTIONS, metricDisplayUnit(), metricStep(), roundSmart(), scaleIngredient(), convert() (+1 more)

### Community 151 - "ImportError"
Cohesion: 0.29
Nodes (7): ImportError, Empty, Insecure, Network, NoRecipe, NoText, Timeout

### Community 152 - "units.ts"
Cohesion: 0.29
Nodes (6): aliasMap, byKey, UNIT_ALIASES_LONGEST_FIRST, UnitDef, UnitKind, UNITS

### Community 153 - "shareCard.ts"
Cohesion: 0.57
Nodes (6): cssVar(), drawPot(), loadImage(), renderRecipeCard(), roundRect(), wrap()

## Knowledge Gaps
- **38 isolated node(s):** `Migrating`, `Recipes`, `Planning`, `Shopping`, `Settings` (+33 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 584 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **64 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Choix de la v2` connect `Choix de la v2` to `Import.kt`, `PendingImport`, `ImageStore.kt`, `RecipeRepository`, `AppContainer.kt`, `PlannerPage.tsx`, `OkHttpPageFetcher`?**
  _High betweenness centrality (0.442) - this node is a cross-community bridge._
- **What connects `Migrating`, `Recipes`, `Planning` to the rest of the system?**
  _38 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `CookingPage.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.08571428571428572 - nodes in this community are weakly interconnected._
- **Why does `formatDay()` connect `PlannerPage.tsx` to `useT`, `Choix de la v2`?**
  _High betweenness centrality (0.338) - this node is a cross-community bridge._
- **Should `App.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.10476190476190476 - nodes in this community are weakly interconnected._
- **Why does `RecipeRepository` connect `RecipeRepository` to `selectOrphanImages`, `CookWithScreen.kt`, `RecipeDetailViewModel`, `MijoteDatabase`, `.setFavorite`, `Choix de la v2`, `RecipeSort`, `RecipeEditorViewModel`, `BackupManager`, `ImageStore.kt`, `AppContainer.kt`, `.createCollection`, `ViewModelTest.kt`?**
  _High betweenness centrality (0.160) - this node is a cross-community bridge._
- **Should `backup.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.1319073083778966 - nodes in this community are weakly interconnected._