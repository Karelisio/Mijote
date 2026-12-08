# Graph Report - Mijote  (2026-12-08)

## Corpus Check
- 169 files · ~77,292 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 27 file(s) not represented in the graph (top: .xml 19, (none) 3, .properties 2)

## Summary
- 1141 nodes · 3536 edges · 58 communities (47 shown, 11 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 47 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `8f8289fe`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- RecipeDetailPage.tsx
- App.tsx
- SettingsPage.tsx
- wasm.ts
- package.json
- editorModel.ts
- dependencies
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
- backup.test.ts
- format.ts
- Mijote — consignes Claude Code
- Theme.kt
- types.ts
- ImportReviewPage.tsx
- compilerOptions
- store.ts
- timerDetect.ts
- textParser.ts
- scripts
- release
- MainActivityTest.kt
- MainActivity.kt
- Mijote
- duration.ts
- env
- shareCard.ts
- MijoteNativePlugin
- with
- TopLevel
- steps
- units.ts
- android.yml
- on
- ThemeMode
- @capacitor/cli
- .prettierrc.json
- tsconfig.json

## God Nodes (most connected - your core abstractions)
1. `useT()` - 56 edges
2. `t()` - 52 edges
3. `Icon()` - 49 edges
4. `react` - 45 edges
5. `RecipeDetailPage()` - 42 edges
6. `db()` - 40 edges
7. `Button()` - 40 edges
8. `snackbar()` - 35 edges
9. `SettingsPage()` - 33 edges
10. `isNative()` - 29 edges

## Surprising Connections (you probably didn't know these)
- `Architecture (`app/src/main/java/com/karelisio/mijote/`)` --references--> `AppContainer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/mijote/AppContainer.kt
- `Architecture (`app/src/main/java/com/karelisio/mijote/`)` --references--> `MijoteApp`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/mijote/MijoteApp.kt
- `memoryDb()` --calls--> `createDriver()`  [EXTRACTED]
  tests/helpers/db.ts → src/db/driver.ts
- `memoryDb()` --calls--> `openWasmDb()`  [EXTRACTED]
  tests/helpers/db.ts → src/db/drivers/wasm.ts
- `memoryDb()` --calls--> `migrate()`  [EXTRACTED]
  tests/helpers/db.ts → src/db/migrations.ts

## Import Cycles
- None detected.

## Communities (58 total, 11 thin omitted)

### Community 0 - "RecipeDetailPage.tsx"
Cohesion: 0.06
Nodes (110): framer-motion, react, react-dom, react-router-dom, AISLE_LABELS, DEFAULT_SITE, RECIPE_SITES, RecipeSite (+102 more)

### Community 1 - "App.tsx"
Cohesion: 0.05
Nodes (67): @capacitor/core, @capacitor/haptics, @capacitor/local-notifications, App(), CookingPage, CookWithPage, ImportPage, ImportReviewPage (+59 more)

### Community 2 - "SettingsPage.tsx"
Cohesion: 0.05
Nodes (70): @capacitor/filesystem, startup(), getDb(), listPhotoPaths(), createSamplePhotos(), rasterize(), SVGS, backupNow() (+62 more)

### Community 3 - "wasm.ts"
Cohesion: 0.06
Nodes (15): @sqlite.org/sqlite-wasm@^3.53.4-build1, @sqlite.org/sqlite-wasm, open(), createDriver(), enqueue(), written(), RawDb, Row (+7 more)

### Community 4 - "package.json"
Cohesion: 0.08
Nodes (37): description, devDependencies, @capacitor/assets@^3.0.5, eslint@^9.39.5, @eslint/js@^9.39.5, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.7, globals@^17.12.0 (+29 more)

### Community 5 - "editorModel.ts"
Cohesion: 0.11
Nodes (29): resolveUnit(), toRecipe(), item(), Ingredient, IngredientData, EditIngredient, EditSection, emptyState() (+21 more)

### Community 6 - "dependencies"
Cohesion: 0.07
Nodes (28): dependencies, @capacitor/android@^8.5.2, @capacitor/app@^8.1.1, @capacitor/app-launcher@^8.0.1, @capacitor/camera@^8.2.4, @capacitor/clipboard@^8.0.1, @capacitor-community/keep-awake@^8.0.1, @capacitor-community/sqlite@^8.1.1 (+20 more)

### Community 8 - "seed.ts"
Cohesion: 0.18
Nodes (17): init(), DbDriver, Sql, getMeta(), setMeta(), getUserVersion(), LATEST_VERSION, migrate() (+9 more)

### Community 9 - "sendToMago.ts"
Cohesion: 0.16
Nodes (20): Aisle, AISLES, compiled, RULES, MAGO_CATEGORY_BY_AISLE, MAGO_DEFAULT_CATEGORY, MAGO_IMPORT_URL, MAGO_PACKAGE (+12 more)

### Community 10 - "actions.ts"
Cohesion: 0.17
Nodes (22): collectionIdsForRecipe(), setRecipeCollections(), listMeals(), map(), removeMeal(), restoreMeal(), Row, updateMeal() (+14 more)

### Community 11 - "compilerOptions"
Cohesion: 0.08
Nodes (23): compilerOptions, allowImportingTsExtensions, baseUrl, jsx, lib, module, moduleDetection, moduleResolution (+15 more)

### Community 12 - "store/recipes.ts"
Cohesion: 0.17
Nodes (17): collectionMembership(), deleteCollection(), listCollections(), renameCollection(), Collection, Id, RecipeSummary, activeFilterCount() (+9 more)

### Community 13 - "repos/recipes.ts"
Cohesion: 0.16
Nodes (18): assembleRecipe(), buildFtsQuery(), CHILD_QUERIES, deleteRecipe(), hasFts(), IngredientRow, insertFtsRow(), rebuildFtsIndex() (+10 more)

### Community 14 - "i18n/index.ts"
Cohesion: 0.12
Nodes (17): tr(), tr(), en, fr, DeepWiden, Dict, DICTS, Lang (+9 more)

### Community 15 - "heuristics.ts"
Cohesion: 0.27
Nodes (19): addToSection(), cleanSubName(), contentRoot(), emptyRecipe(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics() (+11 more)

### Community 16 - "main.tsx"
Cohesion: 0.14
Nodes (10): @capacitor/splash-screen@^8.0.2, @capacitor/splash-screen, ErrorBoundary, State, StartupError(), resetDb(), boot(), hideSplash() (+2 more)

### Community 17 - "merge.ts"
Cohesion: 0.23
Nodes (16): guessAisle(), normalizeText(), CookMatch, frequentIngredients(), matches(), matchRecipes(), STAPLES, addQuantities() (+8 more)

### Community 18 - "jsonld.ts"
Cohesion: 0.25
Nodes (17): extractDurations(), extractImageUrl(), extractIngredientLines(), extractServings(), extractSteps(), findRecipeNode(), JsonRecord, mapNode() (+9 more)

### Community 19 - "microdata.ts"
Cohesion: 0.20
Nodes (13): CATEGORY_KEYWORDS, mapCategory(), TITLE_KEYWORDS, mergeImported(), parseRecipeHtml(), extractJsonLd(), belongsToScope(), extractMicrodata() (+5 more)

### Community 20 - "import/index.ts"
Cohesion: 0.19
Nodes (15): abortError(), base64ToBlob(), fetchBinary(), FetchOptions, fetchText(), isSuccess(), isTimeout(), proxiedUrl() (+7 more)

### Community 21 - "update.ts"
Cohesion: 0.21
Nodes (15): @capacitor/preferences@^8.0.1, zustand@^5.0.15, @capacitor/preferences, zustand, cleanNotes(), compareVersions(), GithubAsset, isGithubDownloadUrl() (+7 more)

### Community 22 - "gen-icons.mjs"
Cohesion: 0.11
Nodes (12): vite@^8.3.1, @vitejs/plugin-react@^6.1.1, vite, @vitejs/plugin-react, base, body, NAMES, out (+4 more)

### Community 23 - "backup.test.ts"
Cohesion: 0.22
Nodes (11): vitest, createCollection(), listFullRecipes(), listRecipeSummaries(), seedSampleRecipes(), collectBackupData(), populatedDb(), dbPromise (+3 more)

### Community 24 - "format.ts"
Cohesion: 0.28
Nodes (14): formatUnit(), getUnit(), formatAmount(), formatIngredientLine(), recipeToText(), clean(), formatQuantity(), FRACTIONS (+6 more)

### Community 25 - "Mijote — consignes Claude Code"
Cohesion: 0.14
Nodes (10): AppContainer, MijoteApp, Architecture (`app/src/main/java/com/karelisio/mijote/`), Commandes, Contrat de migration v1 → v2 (ne jamais perdre de données), Mago, Mijote — consignes Claude Code, Releases (+2 more)

### Community 27 - "types.ts"
Cohesion: 0.18
Nodes (15): jszip, SeedRecipe, Category, DIFFICULTIES, Difficulty, IngredientSection, MealPlanEntry, Recipe (+7 more)

### Community 28 - "ImportReviewPage.tsx"
Cohesion: 0.24
Nodes (13): ImportedRecipe, ImportPage(), analyzeText(), analyzeUrl(), browse(), done(), paste(), stillHere() (+5 more)

### Community 29 - "compilerOptions"
Cohesion: 0.13
Nodes (14): compilerOptions, allowImportingTsExtensions, lib, module, moduleDetection, moduleResolution, noEmit, skipLibCheck (+6 more)

### Community 30 - "store.ts"
Cohesion: 0.31
Nodes (12): deleteShoppingItems(), listShopping(), map(), parseTitles(), replaceShopping(), Row, setChecked(), upsertShoppingItems() (+4 more)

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

### Community 36 - "MainActivity.kt"
Cohesion: 0.25
Nodes (3): MainActivity, MijoteNavHost(), PlaceholderScreen()

### Community 37 - "Mijote"
Cohesion: 0.18
Nodes (10): 1. Clé de signature (une seule fois), 2. Secrets GitHub (Settings → Secrets and variables → Actions), 3. Publier, Développement, Fonctionnalités, Intégration Mago, Mijote, Release (+2 more)

### Community 38 - "duration.ts"
Cohesion: 0.29
Nodes (8): HOUR_RE, ISO_NUM, ISO_RE, MINUTE_RE, parseDuration(), parseHumanDuration(), parseIsoDuration(), toNumber()

### Community 39 - "env"
Cohesion: 0.22
Nodes (9): ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, BRANCH, GH_TOKEN, PREV, TAG (+1 more)

### Community 40 - "shareCard.ts"
Cohesion: 0.42
Nodes (8): shareImage(), cssVar(), drawPot(), loadImage(), renderRecipeCard(), roundRect(), wrap(), formatDuration()

### Community 42 - "with"
Cohesion: 0.25
Nodes (8): with, cache-read-only, distribution, fetch-depth, if-no-files-found, java-version, name, path

### Community 43 - "TopLevel"
Cohesion: 0.29
Nodes (5): TopLevel, Planning, Recipes, Settings, Shopping

### Community 44 - "steps"
Cohesion: 0.43
Nodes (7): steps, steps, id, if, name, run, uses

### Community 45 - "units.ts"
Cohesion: 0.29
Nodes (6): aliasMap, byKey, UNIT_ALIASES_LONGEST_FIRST, UnitDef, UnitKind, UNITS

### Community 46 - "android.yml"
Cohesion: 0.33
Nodes (5): concurrency, cancel-in-progress, group, name, permissions

### Community 47 - "on"
Cohesion: 0.33
Nodes (6): on, pull_request, push, workflow_dispatch, branches, tags-ignore

### Community 48 - "ThemeMode"
Cohesion: 0.50
Nodes (4): ThemeMode, Dark, Light, System

### Community 49 - "@capacitor/cli"
Cohesion: 0.50
Nodes (3): config, @capacitor/cli@^8.5.2, @capacitor/cli

### Community 51 - ".prettierrc.json"
Cohesion: 0.50
Nodes (3): printWidth, singleQuote, trailingComma

## Knowledge Gaps
- **7 isolated node(s):** `Recipes`, `Planning`, `Shopping`, `Settings`, `System` (+2 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 341 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **11 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `vitest` connect `backup.test.ts` to `RecipeDetailPage.tsx`, `App.tsx`, `textParser.ts`, `SettingsPage.tsx`, `package.json`, `editorModel.ts`, `duration.ts`, `seed.ts`, `sendToMago.ts`, `store/recipes.ts`, `i18n/index.ts`, `merge.ts`, `microdata.ts`, `import/index.ts`, `update.ts`, `gen-icons.mjs`, `format.ts`, `timerDetect.ts`?**
  _High betweenness centrality (0.050) - this node is a cross-community bridge._
- **What connects `Recipes`, `Planning`, `Shopping` to the rest of the system?**
  _7 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `RecipeDetailPage.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06381148950808394 - nodes in this community are weakly interconnected._
- **Why does `react` connect `RecipeDetailPage.tsx` to `App.tsx`, `SettingsPage.tsx`, `package.json`, `dependencies`, `i18n/index.ts`, `main.tsx`, `ImportReviewPage.tsx`?**
  _High betweenness centrality (0.042) - this node is a cross-community bridge._
- **Should `App.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.05183861082737487 - nodes in this community are weakly interconnected._
- **Why does `@capacitor/core` connect `App.tsx` to `SettingsPage.tsx`, `package.json`, `dependencies`, `seed.ts`, `import/index.ts`?**
  _High betweenness centrality (0.034) - this node is a cross-community bridge._
- **Should `SettingsPage.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.05182072829131653 - nodes in this community are weakly interconnected._