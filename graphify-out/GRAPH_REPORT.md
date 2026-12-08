# Graph Report - Mijote  (2026-12-08)

## Corpus Check
- 187 files · ~102,358 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 132 file(s) not represented in the graph (top: .xml 123, (none) 2, .properties 2)
- WARNING: 132 of 346 files seen (38%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2852 nodes · 8579 edges · 133 communities (81 shown, 52 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 596 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `d983585c`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PlannerSheets.kt
- ImportEndToEndTest.kt
- BackupTest
- ImportViewModel.kt
- PrepKind
- platform/PrepReminders.kt
- ShoppingDraft
- MijoteNavHost.kt
- AppPermission
- ShoppingRepository
- PortionsTest
- ShoppingMergeTest
- RecipesViewModelTest.kt
- jsRegex
- platform/MealWidget.kt
- NativeWelcome
- IntroScreen.kt
- Common.kt
- PlanShoppingTest
- LegacyMigrator.kt
- StartupTest.kt
- LanguagePref
- UpdateClient.kt
- MijoteDao
- RecipeRepository
- AppContainer.kt
- Theme.kt
- IntroFlowTest.kt
- UpdateManagerTest
- SettingsTest.kt
- Components.kt
- buildMagoPayload
- Test
- ImportError
- release
- IngredientParserTest
- ImportViewModel.kt
- ImportFromUrlTest
- BackupData.kt
- env
- CookingScreen.kt
- TopLevel
- with
- VoiceListener
- steps
- LegacyMigrationTest.kt
- android.yml
- on
- assertequals
- OkHttpPageFetcher
- RecipeCardTest.kt
- MIcon
- TranslationsTest.kt
- CookingContent
- ImportEndToEndTest
- SettingsScreenTest.kt
- LegacyMigrationTest
- sampleRecipes
- Test
- PlanRepository
- TimerRing.kt
- TimerController
- MijoteDatabase
- parseRecipeText
- RecipesScreen.kt
- DurationTest
- MainActivity
- Heuristics.kt
- RecipeEditorViewModel
- PlannerViewModel.kt
- defaultReminderAt
- ViewModelTest
- MotionTest.kt
- UpdateSheetHost
- RecipeCard.kt
- jsRegex
- Settings
- Releases.kt
- selectOrphanImages
- RecipeSummary
- HtmlUtil.kt
- normalizeText
- RecipeEditorViewModelTest.kt
- JsonLd.kt
- ReleaseInfo
- Js.kt
- BackupWorkerTest.kt
- Mijote — consignes Claude Code
- TimerServiceTest.kt
- RecipesViewModel.kt
- PermissionsViewModelTest.kt
- TimerService.kt
- BackupsViewModel.kt
- ImportViewModelTest.kt
- Haptics
- PrepReminderTest.kt
- LaunchLink
- AlarmRinger.kt
- TimerState
- TimerReceiver.kt
- BackupWorker.kt
- PendingImport
- IncomingIntentTest.kt
- Units.kt
- .`counts added lines and saves merged recipe titles`
- WebViewClient
- Recipe
- OkHttpPageFetcherTest
- TimerAlarms.kt
- markdownLines
- ShoppingMerge.kt
- TimerDetectTest
- ApkInstaller.kt
- UpdateManager
- ShoppingTileService.kt
- recipeToText
- AndroidPermissions
- TimersTest
- SampleRecipes.kt

## God Nodes (most connected - your core abstractions)
1. `MIcon()` - 88 edges
2. `MijoteDao` - 85 edges
3. `Text` - 79 edges
4. `Recipe` - 52 edges
5. `IngredientParserTest` - 49 edges
6. `RecipeEditorViewModel` - 44 edges
7. `HtmlImportTest` - 42 edges
8. `RecipeRepository` - 41 edges
9. `MijoteNavHost()` - 41 edges
10. `AppContainer` - 40 edges

## Surprising Connections (you probably didn't know these)
- `Écrans recettes` --references--> `AppContainer`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/AppContainer.kt
- `Minuteurs, mode cuisine, voix` --references--> `MijoteApp`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/MijoteApp.kt
- `Logique métier et import` --references--> `textContent()`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/domain/HtmlUtil.kt
- `Architecture (`app/src/main/java/com/karelisio/mijote/`)` --references--> `AppContainer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/mijote/AppContainer.kt
- `Réglages, langue, première installation` --references--> `MainActivity`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/mijote/MainActivity.kt

## Import Cycles
- None detected.

## Communities (133 total, 52 thin omitted)

### Community 3 - "ImportViewModel.kt"
Cohesion: 0.18
Nodes (5): classifyShare(), normalizeUrl(), SharedImport, Link, Text

### Community 4 - "PrepKind"
Cohesion: 0.17
Nodes (8): defaultReminderAt(), PrepKind, MARINATE, OVERNIGHT, SOAK, THAW, suggestPrep(), ReminderDraft

### Community 5 - "platform/PrepReminders.kt"
Cohesion: 0.19
Nodes (3): PrepReminderNotifications, PrepReminderReceiver, restorePrepReminders()

### Community 6 - "ShoppingDraft"
Cohesion: 0.27
Nodes (4): manualDraft(), recipeToDrafts(), ShoppingDraft, ShoppingDraftsTest

### Community 7 - "MijoteNavHost.kt"
Cohesion: 0.06
Nodes (11): BrowserScreen(), host(), BrowserRoute, CookingRoute, enterFor(), exitFor(), fixedRoute(), importViewModel() (+3 more)

### Community 8 - "AppPermission"
Cohesion: 0.13
Nodes (14): AppPermission, Battery, Camera, ExactAlarms, InstallPackages, Microphone, Notifications, PermissionSource (+6 more)

### Community 9 - "ShoppingRepository"
Cohesion: 0.15
Nodes (7): ShoppingRepository, ShoppingItem, restoreItems(), toDraft(), AisleGroup, ShoppingUiState, ShoppingViewModel

### Community 10 - "PortionsTest"
Cohesion: 0.17
Nodes (8): clean(), formatQuantity(), metricDisplayUnit(), metricStep(), roundSmart(), scaleIngredient(), scaleQuantity(), PortionsTest

### Community 11 - "ShoppingMergeTest"
Cohesion: 0.29
Nodes (3): guessAisle(), mergeDrafts(), ShoppingMergeTest

### Community 13 - "jsRegex"
Cohesion: 0.18
Nodes (7): guessCategoryFromTitle(), mapCategory(), isJsSpace(), jsInt(), jsRegex(), jsTrim(), matchServings()

### Community 14 - "platform/MealWidget.kt"
Cohesion: 0.05
Nodes (16): MealWidgetContent, mealWidgetContent(), Empty, Planned, Suggestion, nextWidgetRefresh(), pickAnotherRecipe(), AnotherRecipeAction (+8 more)

### Community 15 - "NativeWelcome"
Cohesion: 0.27
Nodes (7): Counter, CounterRow(), IntroHost(), NativeWelcome(), Onboarding(), OnboardingPage, PageIndicator()

### Community 16 - "IntroScreen.kt"
Cohesion: 0.06
Nodes (19): formatAmount(), draftsToText(), AnimatedCount(), appear(), morphBackground(), rememberAppear(), rememberPop(), RollingText() (+11 more)

### Community 17 - "Common.kt"
Cohesion: 0.07
Nodes (21): formatDuration(), categoryLabel(), countText(), difficultyLabel(), lazyCorner(), CornerSize, listPadding(), photoKey() (+13 more)

### Community 19 - "LegacyMigrator.kt"
Cohesion: 0.13
Nodes (5): copyInto(), LegacyMigrationException, LegacyMigrator, MigrationResult, List

### Community 21 - "LanguagePref"
Cohesion: 0.25
Nodes (5): LanguagePref, En, Fr, System, AppLanguage

### Community 24 - "RecipeRepository"
Cohesion: 0.08
Nodes (5): DeletedRecipe, RecipeRepository, Collection, RecipeDetailUiState, RecipeDetailViewModel

### Community 25 - "AppContainer.kt"
Cohesion: 0.11
Nodes (7): AppContainer, StartupState, Failed, Migrating, Ready, MlKitTextRecognizer, TextRecognizer

### Community 26 - "Theme.kt"
Cohesion: 0.12
Nodes (7): ThemeMode, Dark, Light, System, MijoteTheme(), parseSeedColor(), seedColorScheme()

### Community 30 - "Components.kt"
Cohesion: 0.08
Nodes (10): categoryColors(), CategoryPlaceholder(), categoryShape(), RatingStars(), TextPromptDialog(), Block(), CollectionMenu(), CollectionsSheet() (+2 more)

### Community 31 - "buildMagoPayload"
Cohesion: 0.20
Nodes (10): buildMagoPayload(), buildMagoUrl(), decodeBase64Url(), encodeBase64Url(), MagoItem, MagoPayload, openMago(), shareCacheFile() (+2 more)

### Community 33 - "ImportError"
Cohesion: 0.29
Nodes (7): ImportError, Empty, Insecure, Network, NoRecipe, NoText, Timeout

### Community 34 - "release"
Cohesion: 0.18
Nodes (12): name, permissions, runs-on, jobs, build, release, contents, if (+4 more)

### Community 35 - "IngredientParserTest"
Cohesion: 0.08
Nodes (11): data(), IngredientData, Leading, matchUnit(), parseIngredientLine(), parseLeadingNumber(), UnitMatch, formatUnit() (+3 more)

### Community 36 - "ImportViewModel.kt"
Cohesion: 0.15
Nodes (14): BrowsePanel(), ErrorMessage(), ImportScreen(), PhotoPanel(), readClipboard(), ShapedIcon(), TextPanel(), UrlPanel() (+6 more)

### Community 37 - "ImportFromUrlTest"
Cohesion: 0.25
Nodes (5): asHtml(), decodeHtml(), importFromUrl(), ImportFromUrlTest, FakeFetcher

### Community 38 - "BackupData.kt"
Cohesion: 0.16
Nodes (10): BackupArchive, BackupCollection, BackupData, isJsonNumber(), isJsonString(), isoDate(), isSafePhotoPath(), openBackupZip() (+2 more)

### Community 39 - "env"
Cohesion: 0.22
Nodes (9): ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD, ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, BRANCH, GH_TOKEN, PREV, TAG (+1 more)

### Community 41 - "TopLevel"
Cohesion: 0.29
Nodes (5): TopLevel, Planning, Recipes, Settings, Shopping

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
Nodes (5): bindValue(), RoomMigrationTest, DataTest, exec(), LegacyDb

### Community 46 - "android.yml"
Cohesion: 0.33
Nodes (5): concurrency, cancel-in-progress, group, name, permissions

### Community 47 - "on"
Cohesion: 0.33
Nodes (6): on, pull_request, push, workflow_dispatch, branches, tags-ignore

### Community 49 - "OkHttpPageFetcher"
Cohesion: 0.17
Nodes (4): OkHttpPageFetcher, Callback, PageFetcher, Logique métier et import

### Community 52 - "MIcon"
Cohesion: 0.08
Nodes (56): formatDay(), shareText(), appContainer(), containerViewModel(), currentLang(), ConfirmDialog(), EmptyState(), MIcon() (+48 more)

### Community 54 - "CookingContent"
Cohesion: 0.16
Nodes (10): BottomNav(), CookingContent(), CookingScreen(), FinishedPage(), Immersive(), Message(), StepPage(), StepProgress() (+2 more)

### Community 60 - "LegacyMigrationTest"
Cohesion: 0.24
Nodes (3): LegacyMigrationTest, dump(), Rows

### Community 61 - "sampleRecipes"
Cohesion: 0.17
Nodes (3): Seeder, sampleRecipes(), MijoteDaoTest

### Community 64 - "Test"
Cohesion: 0.06
Nodes (5): fixture(), GenericBlogHeuristicsTest, HtmlImportTest, JsonLdTest, s()

### Community 65 - "PlanRepository"
Cohesion: 0.11
Nodes (6): PlanRepository, ReminderAlarms, RemovedMeal, MealPlanEntry, PrepReminderAlarms, FakeAlarms

### Community 71 - "TimerRing.kt"
Cohesion: 0.10
Nodes (7): drawSteam(), path(), PotPaths, SteamPot(), Bubble, drawBubbles(), TimerRing()

### Community 74 - "MijoteDatabase"
Cohesion: 0.23
Nodes (17): restoreBackupData(), AppMetaEntity, CollectionEntity, CollectionMember, CollectionRecipeEntity, IngredientEntity, MealPlanEntity, PrepReminderEntity (+9 more)

### Community 76 - "parseRecipeText"
Cohesion: 0.19
Nodes (8): addToSection(), cleanSectionName(), isHeading(), looksLikeIngredientStart(), matchDurationLabel(), matchSubsectionHeader(), parseRecipeText(), TextParserTest

### Community 77 - "RecipesScreen.kt"
Cohesion: 0.09
Nodes (6): SwipeToDelete(), fullLine(), header(), RecipesScreen(), SearchField(), SortButton()

### Community 78 - "DurationTest"
Cohesion: 0.20
Nodes (6): num(), parseDuration(), parseHumanDuration(), parseIsoDuration(), jsRound(), DurationTest

### Community 80 - "Heuristics.kt"
Cohesion: 0.29
Nodes (19): contentRoot(), extract750g(), extractCuisineAz(), extractGeneric(), extractHeuristics(), extractMarmiton(), extractOgImage(), extractTitle() (+11 more)

### Community 81 - "RecipeEditorViewModel"
Cohesion: 0.06
Nodes (20): ImageStore, duplicateRecipe(), EditIngredient, EditSection, EditState, emptyState(), ingredientFromText(), recipeFromState() (+12 more)

### Community 86 - "PlannerViewModel.kt"
Cohesion: 0.13
Nodes (10): addDays(), epochDay(), epochDayOf(), isoOf(), startOfWeek(), toIsoDate(), weekDays(), PlannerUiState (+2 more)

### Community 91 - "ViewModelTest"
Cohesion: 0.13
Nodes (3): PlannerViewModelTest, ViewModelTest, ShoppingViewModelTest

### Community 92 - "MotionTest.kt"
Cohesion: 0.20
Nodes (3): reduceMotion(), rememberReduceMotion(), MotionTest

### Community 93 - "UpdateSheetHost"
Cohesion: 0.16
Nodes (5): ApkInstall, ApkInstaller, NoteLine(), UpdateSheetHost(), FakeInstaller

### Community 94 - "RecipeCard.kt"
Cohesion: 0.19
Nodes (6): CardColors, decodePhoto(), drawPot(), drawPotShape(), renderRecipeCard(), wrap()

### Community 95 - "jsRegex"
Cohesion: 0.35
Nodes (8): mergeImported(), parseRecipeHtml(), resolveUrl(), belongsToScope(), extractMicrodata(), extractSteps(), getProp(), propValue()

### Community 96 - "Settings"
Cohesion: 0.15
Nodes (3): Settings, SettingsRepository, UpdateCheckState

### Community 97 - "Releases.kt"
Cohesion: 0.23
Nodes (7): cleanNotes(), comparePrerelease(), compareVersions(), parseRelease(), parseSha256Digest(), parseVersion(), ReleasesTest

### Community 98 - "selectOrphanImages"
Cohesion: 0.27
Nodes (3): selectOrphanImages(), StoredImage, ImagesTest

### Community 99 - "RecipeSummary"
Cohesion: 0.12
Nodes (13): toSummary(), CookMatch, frequentIngredients(), matches(), matchRecipes(), RecipeSummary, itemKey(), singular() (+5 more)

### Community 100 - "HtmlUtil.kt"
Cohesion: 0.16
Nodes (10): allStrings(), closestMatching(), containsNode(), descendants(), firstString(), hostOf(), invoke(), metaProperty() (+2 more)

### Community 101 - "normalizeText"
Cohesion: 0.13
Nodes (5): FtsMatch, bm25(), ftsRow(), buildFtsQuery(), normalizeText()

### Community 103 - "JsonLd.kt"
Cohesion: 0.32
Nodes (12): decodeEntities(), stripHtml(), extractDurations(), extractImageUrl(), extractJsonLd(), extractServings(), extractSteps(), findRecipeNode() (+4 more)

### Community 105 - "ReleaseInfo"
Cohesion: 0.22
Nodes (9): isGithubDownloadUrl(), ReleaseInfo, decideUpdate(), isAllowedDownloadHost(), isAutoCheckDue(), UpdateDecision, Available, UpToDate (+1 more)

### Community 106 - "Js.kt"
Cohesion: 0.27
Nodes (4): encodeUriComponent(), RecipeSite, siteHost(), RecipeSitesTest

### Community 111 - "Mijote — consignes Claude Code"
Cohesion: 0.17
Nodes (9): MijoteApp, Architecture (`app/src/main/java/com/karelisio/mijote/`), Commandes, Contrat de migration v1 → v2 (ne jamais perdre de données), graphify (graphe du code, `pip install graphifyy` si absent), Mijote — consignes Claude Code, Orchestration (qualité d'abord), Releases (+1 more)

### Community 112 - "TimerServiceTest.kt"
Cohesion: 0.09
Nodes (3): TimerStore, TimerState, TimerServiceTest

### Community 113 - "RecipesViewModel.kt"
Cohesion: 0.12
Nodes (16): RecipeView, Grid, activeFilterCount(), filterRecipes(), pickRandom(), RecipeFilters, RecipeSort, RATING (+8 more)

### Community 117 - "BackupsViewModel.kt"
Cohesion: 0.06
Nodes (30): BackupError, Code, Corrupted, Invalid, Newer, SafetyFailed, BackupManager, LocalBackup (+22 more)

### Community 130 - "Haptics"
Cohesion: 0.20
Nodes (3): Haptics, HapticSink, HapticsTest

### Community 138 - "LaunchLink"
Cohesion: 0.23
Nodes (3): deepLinkToPath(), LaunchLink, DeepLinkTest

### Community 140 - "TimerState"
Cohesion: 0.20
Nodes (4): formatClock(), CookTimer, shouldRing(), TimerNotifications

### Community 147 - "PendingImport"
Cohesion: 0.14
Nodes (8): Incoming, Link, SharedImage, SharedText, incomingOf(), PendingImport, IncomingTest, ShortcutsTest

### Community 148 - "IncomingIntentTest.kt"
Cohesion: 0.10
Nodes (3): IncomingIntentTest, MainActivityTest, RecipesListLaunchTest

### Community 149 - "Units.kt"
Cohesion: 0.24
Nodes (10): Rounding, METRIC, SPOON, WHOLE, unit(), UnitDef, UnitKind, COUNT (+2 more)

### Community 154 - "Recipe"
Cohesion: 0.09
Nodes (14): assembleRecipe(), childRows(), parseTitles(), titlesJson(), toDomain(), toEntity(), Ingredient, IngredientSection (+6 more)

### Community 162 - "markdownLines"
Cohesion: 0.45
Nodes (5): inlineSpans(), markdownLines(), MdLine, MdSpan, MarkdownTest

### Community 164 - "ShoppingMerge.kt"
Cohesion: 0.24
Nodes (16): addDrafts(), addQuantities(), Amount, compatible(), DraftsAdded, Family, MASS, METRIC_VOLUME (+8 more)

### Community 165 - "TimerDetectTest"
Cohesion: 0.25
Nodes (5): DetectedTimer, detectTimers(), extraSeconds(), unitSeconds(), TimerDetectTest

### Community 169 - "UpdateManager"
Cohesion: 0.15
Nodes (10): UpdateManager, UpdateState, UpdateStatus, Available, Checking, Downloading, Error, Idle (+2 more)

### Community 178 - "recipeToText"
Cohesion: 0.29
Nodes (5): formatIngredientLine(), formatMegabytes(), recipeToText(), ShareLabels, FormatTest

### Community 197 - "SampleRecipes.kt"
Cohesion: 0.83
Nodes (3): I, SeedRecipe, SeedSection

## Knowledge Gaps
- **65 isolated node(s):** `Migrating`, `Corrupted`, `Invalid`, `Newer`, `SafetyFailed` (+60 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 445 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **52 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Recipe` connect `Recipe` to `PrepKind`, `PrepReminderTest.kt`, `ShoppingDraft`, `IntroScreen.kt`, `Common.kt`, `PlanShoppingTest`, `MijoteDao`, `RecipeRepository`, `Transaction`, `BackupData.kt`, `CookingScreen.kt`, `LegacyMigrationTest.kt`, `recipeToText`, `CookingContent`, `sampleRecipes`, `PlanRepository`, `RecipeEditorViewModel`, `RecipeCard.kt`, `normalizeText`, `RecipeEditorViewModelTest.kt`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `MIcon()` (e.g. with `rememberSendToMago()` and `SwipeToDelete()`) actually correct?**
  _`MIcon()` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Migrating`, `Corrupted`, `Invalid` to the rest of the system?**
  _65 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `PlannerSheets.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07816091954022988 - nodes in this community are weakly interconnected._
- **Why does `TimerController` connect `TimerController` to `TimerAlarms.kt`, `CookingScreen.kt`, `AlarmRinger.kt`, `TimerState`, `TimerServiceTest.kt`, `MIcon`, `CookingContent`, `RecipeRepository`, `AppContainer.kt`, `Recipe`?**
  _High betweenness centrality (0.039) - this node is a cross-community bridge._
- **Are the 78 inferred relationships involving `Text` (e.g. with `ConfirmDialog()` and `EmptyState()`) actually correct?**
  _`Text` has 78 INFERRED edges - model-reasoned connections that need verification._
- **Should `ImportEndToEndTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.11666666666666667 - nodes in this community are weakly interconnected._