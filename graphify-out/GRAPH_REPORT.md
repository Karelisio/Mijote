# Graph Report - Mijote  (2026-12-08)

## Corpus Check
- 254 files · ~128,424 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 79 file(s) not represented in the graph (top: .xml 69, (none) 3, .properties 2)
- WARNING: 79 of 368 files seen (21%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2568 nodes · 7409 edges · 147 communities (89 shown, 58 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 406 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `d30558b0`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- CookingPage.tsx
- App.tsx
- backup.ts
- wasm.ts
- devDependencies
- normalizeText
- dependencies
- MijoteNavHost.kt
- seed.ts
- RecipesViewModel.kt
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
- RecipesScreen.kt
- compilerOptions
- store.ts
- timerDetect.ts
- textParser.ts
- scripts
- release
- IngredientParserTest
- Common.kt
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
- Recipes.kt
- @capacitor/cli
- .prettierrc.json
- RecipeDetailScreen.kt
- tsconfig.json
- ImageStore.kt
- useT
- LegacyMigrationTest
- Settings.kt
- sampleRecipes
- SettingsPage.tsx
- TestSupport.kt
- Test
- LegacyMigrator.kt
- Icon
- BackupTest
- t
- RecipeEditorViewModel
- StartupTest.kt
- package.json
- images.ts
- MijoteDatabase
- eslint.config.js
- parseRecipeText
- openNativeDb
- DurationTest
- vitest
- Heuristics.kt
- RecipeEditorViewModel.kt
- RecipesViewModelTest.kt
- ViewModelTest.kt
- ShoppingMerge.kt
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
- assertequals
- .`counts added lines and saves merged recipe titles`
- safeHttpUrl
- EditorModelTest
- Test
- Code
- SampleRecipes.kt
- deepLink.ts

## God Nodes (most connected - your core abstractions)
1. `MijoteDao` - 77 edges
2. `useT()` - 56 edges
3. `t()` - 52 edges
4. `IngredientParserTest` - 49 edges
5. `Icon()` - 49 edges
6. `react` - 45 edges
7. `HtmlImportTest` - 42 edges
8. `RecipeDetailPage()` - 42 edges
9. `db()` - 40 edges
10. `Button()` - 40 edges

## Surprising Connections (you probably didn't know these)
- `Choix de la v2` --references--> `AppContainer`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/AppContainer.kt
- `Choix de la v2` --references--> `RecipeRepository`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/data/RecipeRepository.kt
- `Choix de la v2` --references--> `ImageStore`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/data/ImageStore.kt
- `Choix de la v2` --references--> `formatDay()`  [INFERRED]
  README.md → src/lib/dates.ts
- `Choix de la v2` --references--> `textContent()`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/domain/HtmlUtil.kt

## Import Cycles
- None detected.

## Communities (147 total, 58 thin omitted)

### Community 0 - "CookingPage.tsx"
Cohesion: 0.10
Nodes (34): framer-motion, react, react-dom, CookingPage(), go(), onSwipe(), useImmersive(), Timer (+26 more)

### Community 1 - "App.tsx"
Cohesion: 0.13
Nodes (24): @capacitor/app, App(), CookingPage, CookWithPage, ImportPage, ImportReviewPage, PageFallback(), PlannerPage (+16 more)

### Community 2 - "backup.ts"
Cohesion: 0.17
Nodes (23): jszip@^3.10.2, jszip, LATEST_VERSION, saveRecipeTx(), base64ToBytes(), createZip(), importBackupFile(), LocalBackup (+15 more)

### Community 3 - "wasm.ts"
Cohesion: 0.11
Nodes (8): open(), Row, SqlValue, loadModule(), OoDb, openWasmDb(), Sqlite3, WasmOptions

### Community 4 - "devDependencies"
Cohesion: 0.08
Nodes (24): devDependencies, @capacitor/assets@^3.0.5, eslint@^9.39.5, jsdom@^30.1.1, @material-symbols/svg-400@^0.47.5, prettier@^3.9.9, @types/node@^22.20.4, @types/react@^18.3.31 (+16 more)

### Community 5 - "normalizeText"
Cohesion: 0.47
Nodes (5): normalizeText(), CATEGORY_KEYWORDS, guessCategoryFromTitle(), mapCategory(), TITLE_KEYWORDS

### Community 6 - "dependencies"
Cohesion: 0.07
Nodes (27): dependencies, @capacitor/android@^8.5.2, @capacitor/app@^8.1.1, @capacitor/camera@^8.2.4, @capacitor/clipboard@^8.0.1, @capacitor-community/keep-awake@^8.0.1, @capacitor-community/sqlite@^8.1.1, @capacitor/filesystem@^8.1.3 (+19 more)

### Community 7 - "MijoteNavHost.kt"
Cohesion: 0.07
Nodes (11): ComingSoonScreen(), CookingRoute, MijoteNavHost(), PlaceholderScreen(), RecipeDetailRoute, RecipeEditorRoute, TopLevel, Planning (+3 more)

### Community 8 - "seed.ts"
Cohesion: 0.17
Nodes (16): init(), DbDriver, getMeta(), setMeta(), createSamplePhotos(), rasterize(), SVGS, EN (+8 more)

### Community 9 - "RecipesViewModel.kt"
Cohesion: 0.09
Nodes (5): DeletedRecipe, Collection, pickRandom(), RecipeDetailUiState, RecipesViewModel

### Community 10 - "PortionsTest"
Cohesion: 0.06
Nodes (33): formatAmount(), formatIngredientLine(), formatMegabytes(), recipeToText(), ShareLabels, data(), IngredientData, Leading (+25 more)

### Community 11 - "compilerOptions"
Cohesion: 0.08
Nodes (23): compilerOptions, allowImportingTsExtensions, baseUrl, jsx, lib, module, moduleDetection, moduleResolution (+15 more)

### Community 12 - "store/recipes.ts"
Cohesion: 0.10
Nodes (30): @capacitor/haptics, SeedRecipe, CATEGORIES, Category, DIFFICULTIES, Difficulty, IngredientSection, RecipeSummary (+22 more)

### Community 13 - "RecipeDetailPage.tsx"
Cohesion: 0.16
Nodes (36): collectionIdsForRecipe(), collectionMembership(), createCollection(), deleteCollection(), listCollections(), renameCollection(), setRecipeCollections(), restoreMeal() (+28 more)

### Community 14 - "i18n/index.ts"
Cohesion: 0.08
Nodes (33): State, Ingredient, IngredientData, EditIngredient, EditSection, emptyState(), ingredientFromText(), recipeFromState() (+25 more)

### Community 15 - "heuristics.ts"
Cohesion: 0.27
Nodes (19): addToSection(), cleanSubName(), contentRoot(), emptyRecipe(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics() (+11 more)

### Community 16 - "MIcon"
Cohesion: 0.17
Nodes (24): Text, currentLang(), ConfirmDialog(), EmptyState(), MIcon(), RatingStars(), SheetItem(), Stepper() (+16 more)

### Community 17 - "merge.ts"
Cohesion: 0.06
Nodes (58): Aisle, AISLES, compiled, guessAisle(), RULES, MAGO_CATEGORY_BY_AISLE, MAGO_DEFAULT_CATEGORY, MAGO_IMPORT_URL (+50 more)

### Community 18 - "jsonld.ts"
Cohesion: 0.24
Nodes (18): extractDurations(), extractImageUrl(), extractIngredientLines(), extractJsonLd(), extractServings(), extractSteps(), findRecipeNode(), JsonRecord (+10 more)

### Community 19 - "microdata.ts"
Cohesion: 0.27
Nodes (11): ImportedRecipe, PendingImportState, mergeImported(), parseRecipeHtml(), belongsToScope(), extractMicrodata(), extractServingsFromText(), extractSteps() (+3 more)

### Community 20 - "import/index.ts"
Cohesion: 0.14
Nodes (21): analyzeText(), analyzeUrl(), browse(), done(), stillHere(), abortError(), base64ToBlob(), fetchBinary() (+13 more)

### Community 21 - "update.ts"
Cohesion: 0.32
Nodes (10): cleanNotes(), compareVersions(), GithubAsset, isGithubDownloadUrl(), parseRelease(), parseSha256Digest(), parseVersion(), ReleaseInfo (+2 more)

### Community 22 - "gen-icons.mjs"
Cohesion: 0.13
Nodes (8): base, body, NAMES, out, require, appVersion, devFetchProxy(), pkg

### Community 24 - "RecipeRepository"
Cohesion: 0.11
Nodes (3): RecipeRepository, RecipeDetailScreen(), RecipeDetailViewModel

### Community 25 - "AppContainer.kt"
Cohesion: 0.14
Nodes (8): AppContainer, StartupState, Failed, Migrating, Ready, resolveLang(), MijoteApp, Architecture (`app/src/main/java/com/karelisio/mijote/`)

### Community 26 - "Theme.kt"
Cohesion: 0.08
Nodes (6): MainActivity, categoryColors(), StartupFailedScreen(), MijoteTheme(), parseSeedColor(), seedColorScheme()

### Community 27 - "PlannerPage.tsx"
Cohesion: 0.19
Nodes (22): addMeal(), listMeals(), map(), removeMeal(), Row, MealPlanEntry, MealSlot, Recipe (+14 more)

### Community 28 - "RecipesScreen.kt"
Cohesion: 0.09
Nodes (6): countText(), fullLine(), header(), RecipesScreen(), SearchField(), SortButton()

### Community 29 - "compilerOptions"
Cohesion: 0.13
Nodes (14): compilerOptions, allowImportingTsExtensions, lib, module, moduleDetection, moduleResolution, noEmit, skipLibCheck (+6 more)

### Community 30 - "store.ts"
Cohesion: 0.20
Nodes (17): updateMeal(), patchRecipe(), deleteShoppingItems(), listShopping(), map(), parseTitles(), replaceShopping(), Row (+9 more)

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
Cohesion: 0.10
Nodes (3): formatUnit(), IngredientParserTest, QuantityRoundTripTest

### Community 36 - "Common.kt"
Cohesion: 0.10
Nodes (6): appContainer(), AppSnackbar, categoryLabel(), containerViewModel(), difficultyLabel(), undoDelete()

### Community 37 - "Import.kt"
Cohesion: 0.08
Nodes (24): textContent(), asHtml(), classifyShare(), decodeHtml(), ImportException, importFromUrl(), normalizeUrl(), PageFetcher (+16 more)

### Community 38 - "BackupData.kt"
Cohesion: 0.09
Nodes (14): BackupArchive, BackupCollection, BackupData, BackupError, isJsonNumber(), isJsonString(), isoDate(), isSafePhotoPath() (+6 more)

### Community 39 - "env"
Cohesion: 0.22
Nodes (9): ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, BRANCH, GH_TOKEN, PREV, TAG (+1 more)

### Community 40 - "CookWithScreen.kt"
Cohesion: 0.10
Nodes (4): CookWithScreen(), CookWithUiState, CookWithViewModel, MatchRow()

### Community 42 - "with"
Cohesion: 0.25
Nodes (8): with, cache-read-only, distribution, fetch-depth, if-no-files-found, java-version, name, path

### Community 43 - "Components.kt"
Cohesion: 0.09
Nodes (3): categoryIcon(), CategoryPlaceholder(), categoryShape()

### Community 44 - "steps"
Cohesion: 0.43
Nodes (7): steps, steps, id, if, name, run, uses

### Community 46 - "android.yml"
Cohesion: 0.33
Nodes (5): concurrency, cancel-in-progress, group, name, permissions

### Community 47 - "on"
Cohesion: 0.33
Nodes (6): on, pull_request, push, workflow_dispatch, branches, tags-ignore

### Community 48 - "Recipes.kt"
Cohesion: 0.10
Nodes (15): bm25(), parseTitles(), titlesJson(), toDomain(), toEntity(), toSummary(), Ingredient, IngredientSection (+7 more)

### Community 49 - "@capacitor/cli"
Cohesion: 0.50
Nodes (3): config, @capacitor/cli@^8.5.2, @capacitor/cli

### Community 51 - ".prettierrc.json"
Cohesion: 0.50
Nodes (3): printWidth, singleQuote, trailingComma

### Community 52 - "RecipeDetailScreen.kt"
Cohesion: 0.07
Nodes (11): photoKey(), SharedElement(), titleKey(), RecipeImage(), FavoriteButton(), Meta(), RecipeCard(), RecipeRow() (+3 more)

### Community 58 - "useT"
Cohesion: 0.18
Nodes (25): react-router-dom, AISLE_LABELS, CookWithPage(), add(), update(), remembered, formatAmount(), RecipeEditor() (+17 more)

### Community 60 - "Settings.kt"
Cohesion: 0.10
Nodes (10): LanguagePref, En, Fr, System, Settings, SettingsRepository, ThemeMode, Dark (+2 more)

### Community 62 - "SettingsPage.tsx"
Cohesion: 0.09
Nodes (36): @capacitor/local-notifications, backupNow(), exportBackup(), listBackups(), runAutoBackup(), stamp(), canScheduleExactAlarms(), useExactAlarmAccess() (+28 more)

### Community 63 - "TestSupport.kt"
Cohesion: 0.11
Nodes (5): DataTest, dump(), long(), Rows, V1Schema

### Community 64 - "Test"
Cohesion: 0.06
Nodes (5): fixture(), GenericBlogHeuristicsTest, HtmlImportTest, JsonLdTest, s()

### Community 65 - "LegacyMigrator.kt"
Cohesion: 0.15
Nodes (4): bindValue(), copyInto(), LegacyMigrationException, LegacyMigrator

### Community 66 - "Icon"
Cohesion: 0.14
Nodes (25): DEFAULT_SITE, RECIPE_SITES, RecipeSite, siteHost(), BrowsePanel(), ImportPage(), paste(), Mode (+17 more)

### Community 68 - "t"
Cohesion: 0.15
Nodes (27): zustand, ActiveTimersPill(), TimerCard(), startStepTimer(), cancel(), chime(), ensureChannel(), nextId() (+19 more)

### Community 70 - "RecipeEditorViewModel"
Cohesion: 0.20
Nodes (4): SectionEditor(), StepEditor(), moved(), RecipeEditorViewModel

### Community 71 - "StartupTest.kt"
Cohesion: 0.15
Nodes (3): exec(), LegacyDb, StartupTest

### Community 72 - "package.json"
Cohesion: 0.12
Nodes (15): @capacitor/app-launcher@^8.0.1, @capacitor/core@^8.5.2, @capacitor/splash-screen@^8.0.2, @sqlite.org/sqlite-wasm@^3.53.4-build1, description, engines, node, name (+7 more)

### Community 73 - "images.ts"
Cohesion: 0.06
Nodes (44): ErrorBoundary, startup(), StartupError(), getDb(), resetDb(), listPhotoPaths(), cssVar(), drawPot() (+36 more)

### Community 74 - "MijoteDatabase"
Cohesion: 0.22
Nodes (18): restoreBackupData(), AppMetaEntity, CollectionEntity, CollectionMember, CollectionRecipeEntity, IngredientEntity, MealPlanEntity, RecipeEntity (+10 more)

### Community 75 - "eslint.config.js"
Cohesion: 0.18
Nodes (10): @eslint/js@^9.39.5, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.7, globals@^17.12.0, typescript-eslint@^8.70.1, @eslint/js, eslint-plugin-react-hooks, eslint-plugin-react-refresh (+2 more)

### Community 76 - "parseRecipeText"
Cohesion: 0.18
Nodes (9): ImportedSection, addToSection(), cleanSectionName(), isHeading(), looksLikeIngredientStart(), matchDurationLabel(), matchSubsectionHeader(), parseRecipeText() (+1 more)

### Community 78 - "DurationTest"
Cohesion: 0.20
Nodes (6): num(), parseDuration(), parseHumanDuration(), parseIsoDuration(), jsRound(), DurationTest

### Community 79 - "vitest"
Cohesion: 0.19
Nodes (12): vitest, Sql, getUserVersion(), migrate(), Migration, MigrationResult, MIGRATIONS, dbPromise (+4 more)

### Community 80 - "Heuristics.kt"
Cohesion: 0.33
Nodes (18): contentRoot(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics(), extractMarmiton(), extractOgImage(), extractTitle() (+10 more)

### Community 81 - "RecipeEditorViewModel.kt"
Cohesion: 0.13
Nodes (12): duplicateRecipe(), EditIngredient, EditSection, EditState, emptyState(), ingredientFromText(), recipeFromState(), stateFromImported() (+4 more)

### Community 93 - "ShoppingMerge.kt"
Cohesion: 0.16
Nodes (17): guessAisle(), addQuantities(), Amount, compatible(), Family, MASS, METRIC_VOLUME, SPOON (+9 more)

### Community 94 - "TimerDetectTest"
Cohesion: 0.21
Nodes (7): DetectedTimer, detectTimers(), extraSeconds(), formatClock(), formatDuration(), unitSeconds(), TimerDetectTest

### Community 95 - "jsRegex"
Cohesion: 0.20
Nodes (12): AisleLabel, guessCategoryFromTitle(), mapCategory(), mergeImported(), parseRecipeHtml(), resolveUrl(), jsRegex(), belongsToScope() (+4 more)

### Community 96 - "buildMagoPayload"
Cohesion: 0.27
Nodes (9): buildMagoPayload(), buildMagoUrl(), decodeBase64Url(), draftsToText(), encodeBase64Url(), MagoItem, MagoPayload, ShoppingDraft (+1 more)

### Community 97 - "Releases.kt"
Cohesion: 0.22
Nodes (9): cleanNotes(), comparePrerelease(), compareVersions(), isGithubDownloadUrl(), parseRelease(), parseSha256Digest(), parseVersion(), ReleaseInfo (+1 more)

### Community 98 - "selectOrphanImages"
Cohesion: 0.27
Nodes (3): selectOrphanImages(), StoredImage, ImagesTest

### Community 99 - "RecipesFilterTest"
Cohesion: 0.26
Nodes (6): CookMatch, frequentIngredients(), matches(), matchRecipes(), RecipeSummary, RecipesFilterTest

### Community 100 - "HtmlUtil.kt"
Cohesion: 0.14
Nodes (9): allStrings(), closestMatching(), containsNode(), descendants(), firstString(), hostOf(), invoke(), metaProperty() (+1 more)

### Community 101 - "normalizeText"
Cohesion: 0.22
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
Cohesion: 0.20
Nodes (7): encodeUriComponent(), isJsSpace(), jsInt(), jsTrim(), RecipeSite, siteHost(), matchServings()

### Community 107 - "duration.ts"
Cohesion: 0.29
Nodes (8): HOUR_RE, ISO_NUM, ISO_RE, MINUTE_RE, parseDuration(), parseHumanDuration(), parseIsoDuration(), toNumber()

### Community 110 - "LaunchLink"
Cohesion: 0.35
Nodes (3): deepLinkToPath(), LaunchLink, DeepLinkTest

### Community 111 - "Mijote — consignes Claude Code"
Cohesion: 0.25
Nodes (7): Commandes, Contrat de migration v1 → v2 (ne jamais perdre de données), graphify (graphe du code, `pip install graphifyy` si absent), Mijote — consignes Claude Code, Releases, Sous-agents (orchestration), Standards

### Community 113 - "RecipeSort"
Cohesion: 0.15
Nodes (15): RecipeView, Grid, List, activeFilterCount(), filterRecipes(), RecipeFilters, RecipeSort, RATING (+7 more)

### Community 114 - "repos/recipes.ts"
Cohesion: 0.15
Nodes (18): assembleRecipe(), buildFtsQuery(), CHILD_QUERIES, deleteRecipe(), hasFts(), IngredientRow, insertFtsRow(), listFullRecipes() (+10 more)

### Community 121 - "safeHttpUrl"
Cohesion: 0.42
Nodes (3): normalizeSourceUrl(), safeHttpUrl(), UrlTest

### Community 138 - "Code"
Cohesion: 0.40
Nodes (5): Code, Corrupted, Invalid, Newer, SafetyFailed

### Community 141 - "SampleRecipes.kt"
Cohesion: 0.83
Nodes (3): I, SeedRecipe, SeedSection

## Knowledge Gaps
- **29 isolated node(s):** `Migrating`, `METRIC`, `SPOON`, `WHOLE`, `COUNT` (+24 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 551 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **58 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Choix de la v2` connect `Import.kt` to `RecipeRepository`, `AppContainer.kt`, `PlannerPage.tsx`, `ImageStore.kt`?**
  _High betweenness centrality (0.441) - this node is a cross-community bridge._
- **What connects `Migrating`, `METRIC`, `SPOON` to the rest of the system?**
  _29 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `CookingPage.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.09863945578231292 - nodes in this community are weakly interconnected._
- **Why does `formatDay()` connect `PlannerPage.tsx` to `Import.kt`?**
  _High betweenness centrality (0.309) - this node is a cross-community bridge._
- **Should `App.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.1310344827586207 - nodes in this community are weakly interconnected._
- **Why does `RecipeRepository` connect `RecipeRepository` to `selectOrphanImages`, `Import.kt`, `BackupData.kt`, `RecipeEditorViewModel`, `CookWithScreen.kt`, `RecipesViewModel.kt`, `MijoteDatabase`, `.setFavorite`, `RecipeEditorViewModel.kt`, `ImageStore.kt`, `AppContainer.kt`, `ViewModelTest.kt`?**
  _High betweenness centrality (0.200) - this node is a cross-community bridge._
- **Should `wasm.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.11067193675889328 - nodes in this community are weakly interconnected._