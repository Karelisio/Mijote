# Graph Report - Mijote  (2026-12-08)

## Corpus Check
- 233 files · ~114,327 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 29 file(s) not represented in the graph (top: .xml 19, (none) 3, .properties 2)

## Summary
- 2121 nodes · 6025 edges · 138 communities (85 shown, 53 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 334 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f9be2650`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- RecipesPage.tsx
- App.tsx
- backup.ts
- wasm.ts
- devDependencies
- editorModel.ts
- dependencies
- MijoteNavHost.kt
- seed.ts
- sendToMago.ts
- PortionsTest
- compilerOptions
- store/recipes.ts
- RecipeDetailPage.tsx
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
- PlannerPage.tsx
- browse
- compilerOptions
- store.ts
- timerDetect.ts
- textParser.ts
- scripts
- release
- IngredientParserTest
- MainActivity.kt
- Import.kt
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
- RecipeEditorPage.tsx
- LegacyMigrationTest
- Settings.kt
- sampleRecipes
- SettingsPage.tsx
- LegacyMigrationTest.kt
- Test
- LegacyMigrator.kt
- CookingPage.tsx
- BackupTest
- timers.ts
- images.ts
- StartupTest.kt
- package.json
- startup.ts
- MijoteDatabase
- eslint.config.js
- parseRecipeText
- openNativeDb
- DurationTest
- backup.ts
- Heuristics.kt
- assertnull
- ShoppingMerge.kt
- TimerDetectTest
- jsRegex
- buildMagoPayload
- Releases.kt
- BackupManager
- RecipesFilterTest
- HtmlUtil.kt
- MijoteDao.kt
- ShoppingMergeTest
- JsonLd.kt
- assertequals
- createDriver
- Js.kt
- duration.ts
- collectBackupData
- SettingsTest.kt
- vite.config.ts
- Mijote — consignes Claude Code
- html/index.ts
- RecipeFilter.kt
- listRecipeSummaries
- RecipeSitesTest.kt
- .`counts added lines and saves merged recipe titles`
- ImportedRecipe

## God Nodes (most connected - your core abstractions)
1. `MijoteDao` - 73 edges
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
- `Choix de la v2` --references--> `formatDay()`  [INFERRED]
  README.md → src/lib/dates.ts
- `Choix de la v2` --references--> `textContent()`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/domain/HtmlUtil.kt
- `Choix de la v2` --references--> `PageFetcher`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/domain/Import.kt
- `Architecture (`app/src/main/java/com/karelisio/mijote/`)` --references--> `AppContainer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/mijote/AppContainer.kt
- `Architecture (`app/src/main/java/com/karelisio/mijote/`)` --references--> `MijoteApp`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/mijote/MijoteApp.kt

## Import Cycles
- None detected.

## Communities (138 total, 53 thin omitted)

### Community 0 - "RecipesPage.tsx"
Cohesion: 0.11
Nodes (41): framer-motion, react, react-dom, react-router-dom, ImportPage(), Mode, MODES, CookWithPage() (+33 more)

### Community 1 - "App.tsx"
Cohesion: 0.13
Nodes (23): App(), CookingPage, CookWithPage, ImportPage, ImportReviewPage, PageFallback(), PlannerPage, RecipeEditorPage (+15 more)

### Community 2 - "backup.ts"
Cohesion: 0.18
Nodes (18): jszip@^3.10.2, jszip, LATEST_VERSION, MealPlanEntry, importBackupFile(), restoreLocalBackup(), restoreZip(), BACKUP_FORMAT (+10 more)

### Community 3 - "wasm.ts"
Cohesion: 0.11
Nodes (8): open(), Row, SqlValue, loadModule(), OoDb, openWasmDb(), Sqlite3, WasmOptions

### Community 4 - "devDependencies"
Cohesion: 0.11
Nodes (18): devDependencies, @capacitor/assets@^3.0.5, jsdom@^30.1.1, @material-symbols/svg-400@^0.47.5, prettier@^3.9.9, @types/node@^22.20.4, @types/react@^18.3.31, @types/react-dom@^18.3.7 (+10 more)

### Community 5 - "editorModel.ts"
Cohesion: 0.22
Nodes (14): Ingredient, IngredientData, EditIngredient, EditSection, emptyState(), ingredientFromText(), recipeFromState(), stateFromImported() (+6 more)

### Community 6 - "dependencies"
Cohesion: 0.09
Nodes (23): dependencies, @capacitor/android@^8.5.2, @capacitor/app-launcher@^8.0.1, @capacitor/camera@^8.2.4, @capacitor/clipboard@^8.0.1, @capacitor-community/keep-awake@^8.0.1, @capacitor-community/sqlite@^8.1.1, @capacitor/core@^8.5.2 (+15 more)

### Community 8 - "seed.ts"
Cohesion: 0.15
Nodes (21): init(), DbDriver, Sql, getMeta(), getUserVersion(), migrate(), Migration, MigrationResult (+13 more)

### Community 9 - "sendToMago.ts"
Cohesion: 0.16
Nodes (20): Aisle, AISLES, compiled, RULES, MAGO_CATEGORY_BY_AISLE, MAGO_DEFAULT_CATEGORY, MAGO_IMPORT_URL, MAGO_PACKAGE (+12 more)

### Community 10 - "PortionsTest"
Cohesion: 0.06
Nodes (32): formatAmount(), formatIngredientLine(), recipeToText(), ShareLabels, data(), IngredientData, Leading, matchUnit() (+24 more)

### Community 11 - "compilerOptions"
Cohesion: 0.08
Nodes (23): compilerOptions, allowImportingTsExtensions, baseUrl, jsx, lib, module, moduleDetection, moduleResolution (+15 more)

### Community 12 - "store/recipes.ts"
Cohesion: 0.12
Nodes (28): collectionMembership(), listCollections(), SeedRecipe, CATEGORIES, Category, Collection, DIFFICULTIES, Difficulty (+20 more)

### Community 13 - "RecipeDetailPage.tsx"
Cohesion: 0.11
Nodes (46): collectionIdsForRecipe(), setRecipeCollections(), removeMeal(), restoreMeal(), buildFtsQuery(), CHILD_QUERIES, deleteRecipe(), getRecipe() (+38 more)

### Community 14 - "i18n/index.ts"
Cohesion: 0.11
Nodes (19): State, StartupError(), DEFAULT_SITE, RECIPE_SITES, RecipeSite, siteHost(), BrowsePanel(), en (+11 more)

### Community 15 - "heuristics.ts"
Cohesion: 0.26
Nodes (18): addToSection(), cleanSubName(), contentRoot(), emptyRecipe(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics() (+10 more)

### Community 16 - "main.tsx"
Cohesion: 0.16
Nodes (8): @capacitor/splash-screen@^8.0.2, @capacitor/splash-screen, ErrorBoundary, resetDb(), boot(), hideSplash(), root, installRipple()

### Community 17 - "merge.ts"
Cohesion: 0.22
Nodes (17): guessAisle(), getUnit(), normalizeText(), CookMatch, frequentIngredients(), matches(), matchRecipes(), STAPLES (+9 more)

### Community 18 - "jsonld.ts"
Cohesion: 0.26
Nodes (16): extractDurations(), extractImageUrl(), extractIngredientLines(), extractServings(), extractSteps(), findRecipeNode(), JsonRecord, mapNode() (+8 more)

### Community 19 - "microdata.ts"
Cohesion: 0.31
Nodes (11): CATEGORY_KEYWORDS, mapCategory(), TITLE_KEYWORDS, belongsToScope(), extractMicrodata(), extractServingsFromText(), extractSteps(), getProp() (+3 more)

### Community 20 - "import/index.ts"
Cohesion: 0.19
Nodes (15): abortError(), base64ToBlob(), fetchBinary(), FetchOptions, fetchText(), isSuccess(), isTimeout(), proxiedUrl() (+7 more)

### Community 21 - "update.ts"
Cohesion: 0.18
Nodes (17): @capacitor/app@^8.1.1, @capacitor/preferences@^8.0.1, zustand@^5.0.15, @capacitor/app, @capacitor/preferences, zustand, cleanNotes(), compareVersions() (+9 more)

### Community 22 - "gen-icons.mjs"
Cohesion: 0.25
Nodes (5): base, body, NAMES, out, require

### Community 24 - "format.ts"
Cohesion: 0.28
Nodes (13): formatUnit(), formatAmount(), formatIngredientLine(), recipeToText(), clean(), formatQuantity(), FRACTIONS, metricDisplayUnit() (+5 more)

### Community 25 - "AppContainer.kt"
Cohesion: 0.10
Nodes (9): AppContainer, StartupState, Failed, Migrating, Ready, MigrationResult, resolveLang(), MijoteApp (+1 more)

### Community 26 - "Theme.kt"
Cohesion: 0.14
Nodes (3): MijoteTheme(), parseSeedColor(), seedColorScheme()

### Community 27 - "PlannerPage.tsx"
Cohesion: 0.13
Nodes (35): AISLE_LABELS, createCollection(), addMeal(), listMeals(), map(), Row, updateMeal(), MealSlot (+27 more)

### Community 28 - "browse"
Cohesion: 0.50
Nodes (5): analyzeText(), analyzeUrl(), browse(), done(), stillHere()

### Community 29 - "compilerOptions"
Cohesion: 0.13
Nodes (14): compilerOptions, allowImportingTsExtensions, lib, module, moduleDetection, moduleResolution, noEmit, skipLibCheck (+6 more)

### Community 30 - "store.ts"
Cohesion: 0.23
Nodes (15): deleteShoppingItems(), listShopping(), map(), parseTitles(), replaceShopping(), Row, setChecked(), upsertShoppingItems() (+7 more)

### Community 31 - "timerDetect.ts"
Cohesion: 0.14
Nodes (14): vitest, DetectedTimer, detectTimers(), EXTRA_RE, extraSeconds(), HOURS, MAIN_RE, MINUTES (+6 more)

### Community 32 - "textParser.ts"
Cohesion: 0.24
Nodes (12): addToSection(), cleanSectionName(), DURATION_WORDS, INGREDIENT_START_RE, isHeading(), looksLikeIngredientStart(), matchDurationLabel(), matchServings() (+4 more)

### Community 33 - "scripts"
Cohesion: 0.15
Nodes (13): scripts, assets, build, cap:sync, dev, format, format:check, icons:gen (+5 more)

### Community 34 - "release"
Cohesion: 0.18
Nodes (12): name, permissions, runs-on, jobs, build, release, contents, if (+4 more)

### Community 37 - "Import.kt"
Cohesion: 0.08
Nodes (24): textContent(), asHtml(), classifyShare(), decodeHtml(), ImportException, importFromUrl(), normalizeUrl(), PageFetcher (+16 more)

### Community 38 - "BackupData.kt"
Cohesion: 0.08
Nodes (14): BackupArchive, BackupError, Code, Corrupted, Invalid, Newer, SafetyFailed, isJsonNumber() (+6 more)

### Community 39 - "env"
Cohesion: 0.22
Nodes (9): ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, BRANCH, GH_TOKEN, PREV, TAG (+1 more)

### Community 40 - "shareCard.ts"
Cohesion: 0.26
Nodes (12): tr(), cssVar(), drawPot(), loadImage(), renderRecipeCard(), tr(), roundRect(), wrap() (+4 more)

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
Cohesion: 0.14
Nodes (17): aliasMap, byKey, resolveUnit(), UNIT_ALIASES_LONGEST_FIRST, UnitDef, UnitKind, UNITS, save() (+9 more)

### Community 46 - "android.yml"
Cohesion: 0.33
Nodes (5): concurrency, cancel-in-progress, group, name, permissions

### Community 47 - "on"
Cohesion: 0.33
Nodes (6): on, pull_request, push, workflow_dispatch, branches, tags-ignore

### Community 48 - "Recipes.kt"
Cohesion: 0.14
Nodes (14): assembleRecipe(), childRows(), ftsRow(), parseTitles(), titlesJson(), toDomain(), toEntity(), Ingredient (+6 more)

### Community 49 - "@capacitor/cli"
Cohesion: 0.50
Nodes (3): config, @capacitor/cli@^8.5.2, @capacitor/cli

### Community 51 - ".prettierrc.json"
Cohesion: 0.50
Nodes (3): printWidth, singleQuote, trailingComma

### Community 58 - "RecipeEditorPage.tsx"
Cohesion: 0.23
Nodes (10): ImportReviewPage(), usePendingImport, EditState, stateFromRecipe(), RecipeEditor(), RecipeEditorPage(), Props, SnackbarMessage (+2 more)

### Community 60 - "Settings.kt"
Cohesion: 0.10
Nodes (13): LanguagePref, En, Fr, System, RecipeView, Grid, List, Settings (+5 more)

### Community 61 - "sampleRecipes"
Cohesion: 0.24
Nodes (5): I, sampleRecipes(), SeedRecipe, SeedSection, MijoteDaoTest

### Community 62 - "SettingsPage.tsx"
Cohesion: 0.13
Nodes (30): deleteCollection(), renameCollection(), MagoDialogHost(), useMagoDialog, CollectionsSheet(), formatMegabytes(), BACKUP_ERRORS, pickZip() (+22 more)

### Community 63 - "LegacyMigrationTest.kt"
Cohesion: 0.12
Nodes (7): DataTest, dump(), exec(), LegacyDb, long(), Rows, V1Schema

### Community 64 - "Test"
Cohesion: 0.07
Nodes (5): fixture(), GenericBlogHeuristicsTest, HtmlImportTest, JsonLdTest, s()

### Community 65 - "LegacyMigrator.kt"
Cohesion: 0.11
Nodes (4): bindValue(), copyInto(), LegacyMigrationException, LegacyMigrator

### Community 66 - "CookingPage.tsx"
Cohesion: 0.18
Nodes (13): @capacitor/core, cancel(), paste(), choosePhoto(), pickFileFromBrowser(), pickPhoto(), readClipboardText(), isNative() (+5 more)

### Community 68 - "timers.ts"
Cohesion: 0.14
Nodes (26): @capacitor/haptics, @capacitor/local-notifications, ActiveTimersPill(), CookingPage(), go(), onSwipe(), TimerCard(), useImmersive() (+18 more)

### Community 70 - "images.ts"
Cohesion: 0.14
Nodes (18): createSamplePhotos(), rasterize(), SVGS, base64ToBlob(), collectOrphanImages(), compressImage(), deleteImage(), IMAGE_DIR (+10 more)

### Community 72 - "package.json"
Cohesion: 0.17
Nodes (11): @sqlite.org/sqlite-wasm@^3.53.4-build1, description, eslint@^9.39.5, engines, node, name, private, type (+3 more)

### Community 73 - "startup.ts"
Cohesion: 0.14
Nodes (22): @material/material-color-utilities@^0.4.0, @material/material-color-utilities, startup(), getDb(), listPhotoPaths(), getDynamicSeed(), hydrated, markHydrated() (+14 more)

### Community 74 - "MijoteDatabase"
Cohesion: 0.19
Nodes (16): restoreBackupData(), AppMetaEntity, CollectionEntity, CollectionMember, CollectionRecipeEntity, IngredientEntity, MealPlanEntity, RecipeEntity (+8 more)

### Community 75 - "eslint.config.js"
Cohesion: 0.18
Nodes (10): @eslint/js@^9.39.5, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.7, globals@^17.12.0, typescript-eslint@^8.70.1, @eslint/js, eslint-plugin-react-hooks, eslint-plugin-react-refresh (+2 more)

### Community 76 - "parseRecipeText"
Cohesion: 0.18
Nodes (9): ImportedSection, addToSection(), cleanSectionName(), isHeading(), looksLikeIngredientStart(), matchDurationLabel(), matchSubsectionHeader(), parseRecipeText() (+1 more)

### Community 78 - "DurationTest"
Cohesion: 0.19
Nodes (6): num(), parseDuration(), parseHumanDuration(), parseIsoDuration(), jsRound(), DurationTest

### Community 79 - "backup.ts"
Cohesion: 0.20
Nodes (16): @capacitor/filesystem, setMeta(), backupNow(), base64ToBytes(), createZip(), exportBackup(), listBackups(), LocalBackup (+8 more)

### Community 80 - "Heuristics.kt"
Cohesion: 0.33
Nodes (18): contentRoot(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics(), extractMarmiton(), extractOgImage(), extractTitle() (+10 more)

### Community 81 - "assertnull"
Cohesion: 0.09
Nodes (16): LaunchLink, EditIngredient, EditSection, EditState, emptyState(), ingredientFromText(), recipeFromState(), stateFromImported() (+8 more)

### Community 93 - "ShoppingMerge.kt"
Cohesion: 0.19
Nodes (18): addDrafts(), addQuantities(), Amount, compatible(), DraftsAdded, Family, MASS, METRIC_VOLUME (+10 more)

### Community 94 - "TimerDetectTest"
Cohesion: 0.21
Nodes (7): DetectedTimer, detectTimers(), extraSeconds(), formatClock(), formatDuration(), unitSeconds(), TimerDetectTest

### Community 95 - "jsRegex"
Cohesion: 0.17
Nodes (12): guessCategoryFromTitle(), mapCategory(), deepLinkToPath(), mergeImported(), parseRecipeHtml(), resolveUrl(), jsRegex(), belongsToScope() (+4 more)

### Community 96 - "buildMagoPayload"
Cohesion: 0.26
Nodes (9): buildMagoPayload(), buildMagoUrl(), decodeBase64Url(), draftsToText(), encodeBase64Url(), MagoItem, MagoPayload, ShoppingDraft (+1 more)

### Community 97 - "Releases.kt"
Cohesion: 0.23
Nodes (9): cleanNotes(), comparePrerelease(), compareVersions(), isGithubDownloadUrl(), parseRelease(), parseSha256Digest(), parseVersion(), ReleaseInfo (+1 more)

### Community 99 - "RecipesFilterTest"
Cohesion: 0.22
Nodes (6): CookMatch, frequentIngredients(), matches(), matchRecipes(), RecipeSummary, RecipesFilterTest

### Community 100 - "HtmlUtil.kt"
Cohesion: 0.17
Nodes (9): allStrings(), closestMatching(), containsNode(), descendants(), firstString(), hostOf(), invoke(), metaProperty() (+1 more)

### Community 101 - "MijoteDao.kt"
Cohesion: 0.13
Nodes (4): FtsMatch, bm25(), Collection, buildFtsQuery()

### Community 102 - "ShoppingMergeTest"
Cohesion: 0.25
Nodes (4): AisleLabel, guessAisle(), mergeDrafts(), ShoppingMergeTest

### Community 103 - "JsonLd.kt"
Cohesion: 0.32
Nodes (12): decodeEntities(), stripHtml(), extractDurations(), extractImageUrl(), extractJsonLd(), extractServings(), extractSteps(), findRecipeNode() (+4 more)

### Community 104 - "assertequals"
Cohesion: 0.29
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

### Community 108 - "collectBackupData"
Cohesion: 0.27
Nodes (4): BackupCollection, BackupData, collectBackupData(), MealPlanEntry

### Community 110 - "vite.config.ts"
Cohesion: 0.20
Nodes (7): vite@^8.3.1, @vitejs/plugin-react@^6.1.1, vite, @vitejs/plugin-react, appVersion, devFetchProxy(), pkg

### Community 111 - "Mijote — consignes Claude Code"
Cohesion: 0.25
Nodes (7): Commandes, Contrat de migration v1 → v2 (ne jamais perdre de données), graphify (graphe du code, `pip install graphifyy` si absent), Mijote — consignes Claude Code, Releases, Sous-agents (orchestration), Standards

### Community 112 - "html/index.ts"
Cohesion: 0.39
Nodes (4): mergeImported(), parseRecipeHtml(), extractJsonLd(), resolveUrl()

### Community 113 - "RecipeFilter.kt"
Cohesion: 0.48
Nodes (5): activeFilterCount(), filterRecipes(), pickRandom(), RecipeFilters, totalMinutes()

### Community 114 - "listRecipeSummaries"
Cohesion: 0.40
Nodes (4): assembleRecipe(), listFullRecipes(), listRecipeSummaries(), toBase()

## Knowledge Gaps
- **25 isolated node(s):** `MASS`, `METRIC_VOLUME`, `SPOON`, `MASS`, `VOLUME` (+20 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 458 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **53 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Choix de la v2` connect `Import.kt` to `PlannerPage.tsx`?**
  _High betweenness centrality (0.455) - this node is a cross-community bridge._
- **What connects `MASS`, `METRIC_VOLUME`, `SPOON` to the rest of the system?**
  _25 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `RecipesPage.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.11070780399274047 - nodes in this community are weakly interconnected._
- **Why does `formatDay()` connect `PlannerPage.tsx` to `Import.kt`?**
  _High betweenness centrality (0.453) - this node is a cross-community bridge._
- **Should `App.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.1330049261083744 - nodes in this community are weakly interconnected._
- **Why does `textContent()` connect `Import.kt` to `HtmlUtil.kt`?**
  _High betweenness centrality (0.322) - this node is a cross-community bridge._
- **Should `wasm.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.11067193675889328 - nodes in this community are weakly interconnected._