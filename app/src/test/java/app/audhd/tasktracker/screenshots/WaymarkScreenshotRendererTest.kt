package app.audhd.tasktracker.screenshots

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.unit.dp
import app.audhd.tasktracker.ui.screens.QuickCaptureSheetContent
import app.audhd.tasktracker.ui.screens.StuckHelpSheetContent
import app.audhd.tasktracker.ui.theme.QuietWayfinderTheme
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import app.audhd.tasktracker.data.AppStateStore
import app.audhd.tasktracker.domain.model.AppSnapshot
import app.audhd.tasktracker.domain.model.EffortEvent
import app.audhd.tasktracker.domain.model.EffortEventType
import app.audhd.tasktracker.domain.model.EnergyLevel
import app.audhd.tasktracker.domain.model.RewardLevel
import app.audhd.tasktracker.domain.model.RoutineItem
import app.audhd.tasktracker.domain.model.RoutineStep
import app.audhd.tasktracker.domain.model.SensorySettings
import app.audhd.tasktracker.domain.model.Subtask
import app.audhd.tasktracker.domain.model.TaskBucket
import app.audhd.tasktracker.domain.model.TaskItem
import app.audhd.tasktracker.domain.model.ThemeChoice
import app.audhd.tasktracker.ui.AppDestination
import app.audhd.tasktracker.ui.TaskTrackerApp
import app.audhd.tasktracker.ui.TaskTrackerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@Serializable
data class ScreenshotRecord(
    val id: String,
    val title: String,
    val suite: String,
    val relativePath: String,
    val widthPx: Int,
    val heightPx: Int,
    val theme: String,
    val fontScale: Float,
    val layoutDirection: String,
    val widthClass: String,
    val status: String,
    val warnings: List<String> = emptyList(),
)

@Serializable
data class ScreenshotManifest(
    val appName: String = "Waymark",
    val generatedSuite: String,
    val totalCount: Int,
    val passedCount: Int,
    val warningCount: Int,
    val records: List<ScreenshotRecord>,
)

private class SnapshotMemoryStore(private var snapshot: AppSnapshot) : AppStateStore {
    override suspend fun load(): AppSnapshot = snapshot
    override suspend fun save(snapshot: AppSnapshot) {
        this.snapshot = snapshot
    }

    override suspend fun exportJson(snapshot: AppSnapshot): String = "{}"
    override suspend fun clearAll() {
        snapshot = AppSnapshot()
    }
}

private enum class SheetOverlayMode {
    NONE,
    QUICK_CAPTURE,
    STUCK_HELP,
}

private data class RenderScenario(
    val id: String,
    val title: String,
    val suite: String,
    val themeLabel: String,
    val fontScale: Float = 1.0f,
    val layoutDirection: LayoutDirection = LayoutDirection.Ltr,
    val widthClass: WindowWidthSizeClass = WindowWidthSizeClass.Compact,
    val deviceQualifier: String = "w412dp-h915dp-xhdpi",
    val sheetOverlay: SheetOverlayMode = SheetOverlayMode.NONE,
    val buildController: () -> TaskTrackerController,
)

/**
 * Lightweight, headless JVM screenshot & visual-verification renderer powered by
 * Robolectric Native Graphics + Jetpack Compose UI Test.
 *
 * Skipped during ordinary `./gradlew testDebugUnitTest` unless
 * `-Dwaymark.screenshots.enabled=true` (invoked via `./tools/render_screenshots.sh`).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xhdpi")
class WaymarkScreenshotRendererTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val json = Json { prettyPrint = true; encodeDefaults = true }

    @Test
    @Config(sdk = [35], qualifiers = "w412dp-h915dp-xhdpi")
    fun renderPhoneScreenshotsAndVerify() {
        runScenarioBatch(buildPhoneScenarios())
    }

    @Test
    @Config(sdk = [35], qualifiers = "w900dp-h640dp-xhdpi")
    fun renderTabletScreenshotsAndVerify() {
        runScenarioBatch(buildTabletScenarios())
    }

    private fun runScenarioBatch(allBatchScenarios: List<RenderScenario>) {
        val enabled = System.getProperty("waymark.screenshots.enabled")?.toBoolean() ?: false
        assumeTrue(
            "Screenshot rendering is opt-in; run ./tools/render_screenshots.sh",
            enabled,
        )

        val suiteFilter = System.getProperty("waymark.screenshots.suite")
            ?.lowercase()
            ?.ifBlank { "all" }
            ?: "all"
        val nameFilter = System.getProperty("waymark.screenshots.filter")
            ?.lowercase()
            ?.trim()
            .orEmpty()
        val outDirPath = System.getProperty("waymark.screenshots.outDir")
            ?.ifBlank { null }
            ?: File(System.getProperty("user.dir") ?: ".").parentFile
                ?.let { File(it, "screenshots").absolutePath }
            ?: "screenshots"

        val outDir = File(outDirPath).apply { mkdirs() }
        val scenarios = allBatchScenarios.filter { scenario ->
            val suiteOk = suiteFilter == "all" || scenario.suite == suiteFilter
            val nameOk = nameFilter.isEmpty() ||
                scenario.id.lowercase().contains(nameFilter) ||
                scenario.title.lowercase().contains(nameFilter)
            suiteOk && nameOk
        }
        if (scenarios.isEmpty()) return

        var activeScenario by mutableStateOf<RenderScenario?>(null)
        var activeController by mutableStateOf<TaskTrackerController?>(null)

        composeRule.setContent {
            val scenario = activeScenario
            val controller = activeController
            if (scenario != null && controller != null) {
                val baseDensity = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(
                        density = baseDensity.density,
                        fontScale = scenario.fontScale,
                    ),
                    LocalLayoutDirection provides scenario.layoutDirection,
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        TaskTrackerApp(
                            controller = controller,
                            widthSizeClass = scenario.widthClass,
                        )
                        if (scenario.sheetOverlay != SheetOverlayMode.NONE) {
                            QuietWayfinderTheme(settings = controller.uiState.value.settings) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(ComposeColor.Black.copy(alpha = 0.32f)),
                                    contentAlignment = Alignment.BottomCenter,
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                                        tonalElevation = 2.dp,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(width = 36.dp, height = 4.dp)
                                                    .background(
                                                        MaterialTheme.colorScheme.outlineVariant,
                                                        RoundedCornerShape(2.dp),
                                                    ),
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            when (scenario.sheetOverlay) {
                                                SheetOverlayMode.QUICK_CAPTURE -> QuickCaptureSheetContent(
                                                    onSave = { _, _, _ -> },
                                                    autoFocus = false,
                                                )
                                                SheetOverlayMode.STUCK_HELP -> StuckHelpSheetContent(
                                                    task = controller.uiState.value.allTodayTasks.first(),
                                                    onDismiss = {},
                                                    onSetTinyStep = {},
                                                    onOpenBreakdown = {},
                                                    onUsePlanB = {},
                                                    onNotToday = {},
                                                    onTakeRest = {},
                                                )
                                                SheetOverlayMode.NONE -> Unit
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val records = mutableListOf<ScreenshotRecord>()
        val failedIds = mutableListOf<String>()

        scenarios.forEach { scenario ->
            val controller = scenario.buildController()

            composeRule.runOnUiThread {
                activeController = controller
                activeScenario = scenario
            }
            composeRule.waitForIdle()
            composeRule.mainClock.advanceTimeBy(350L)
            composeRule.waitForIdle()

            val bitmap = captureCurrentScreenBitmap()
            val subDir = File(outDir, scenario.suite).apply { mkdirs() }
            val outFile = File(subDir, "${scenario.id}.png")
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }

            val warnings = mutableListOf<String>()
            val nonBlank = hasVisualContent(bitmap)
            if (!nonBlank) {
                warnings.add("Rendered bitmap appears blank or uniform single color.")
                failedIds.add(scenario.id)
            }

            val rootNodes = composeRule.onAllNodes(isRoot()).fetchSemanticsNodes()
            val allText = rootNodes.flatMap { collectAllText(it) }
            checkNoShamingCopy(allText, warnings)
            checkTouchTargets(rootNodes, composeRule.density.density, warnings)

            records.add(
                ScreenshotRecord(
                    id = scenario.id,
                    title = scenario.title,
                    suite = scenario.suite,
                    relativePath = "${scenario.suite}/${scenario.id}.png",
                    widthPx = bitmap.width,
                    heightPx = bitmap.height,
                    theme = scenario.themeLabel,
                    fontScale = scenario.fontScale,
                    layoutDirection = if (scenario.layoutDirection == LayoutDirection.Rtl) "RTL" else "LTR",
                    widthClass = scenario.widthClass.toString().substringAfterLast("."),
                    status = when {
                        !nonBlank -> "FAIL"
                        warnings.isNotEmpty() -> "WARN"
                        else -> "PASS"
                    },
                    warnings = warnings,
                ),
            )
        }

        mergeManifest(outDir, suiteFilter, records)

        assertTrue(
            "One or more screenshots rendered blank: $failedIds",
            failedIds.isEmpty(),
        )
    }

    private fun mergeManifest(
        outDir: File,
        suiteFilter: String,
        newRecords: List<ScreenshotRecord>,
    ) {
        val manifestFile = File(outDir, "manifest.json")
        val existing = if (manifestFile.exists()) {
            runCatching {
                json.decodeFromString<ScreenshotManifest>(manifestFile.readText()).records
            }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        val mergedById = LinkedHashMap<String, ScreenshotRecord>()
        existing.forEach { mergedById[it.id] = it }
        newRecords.forEach { mergedById[it.id] = it }
        val allRecords = mergedById.values.toList()
        val manifest = ScreenshotManifest(
            generatedSuite = suiteFilter,
            totalCount = allRecords.size,
            passedCount = allRecords.count { it.status == "PASS" },
            warningCount = allRecords.count { it.status == "WARN" },
            records = allRecords,
        )
        manifestFile.writeText(json.encodeToString(manifest))
    }

    private fun captureCurrentScreenBitmap(): Bitmap {
        val roots = composeRule.onAllNodes(isRoot())
        val count = roots.fetchSemanticsNodes().size
        val base = runCatching {
            roots[0].captureToImage().asAndroidBitmap()
        }.getOrElse {
            drawDecorViewFallback()
        }
        if (count <= 1) return base

        // Composite ModalBottomSheet / AlertDialog windows over the base Activity frame.
        val combined = base.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(combined)
        for (index in 1 until count) {
            val overlay = runCatching {
                roots[index].captureToImage().asAndroidBitmap()
            }.getOrNull() ?: continue
            canvas.drawColor(Color.argb(72, 20, 24, 22))
            val left = ((combined.width - overlay.width) / 2f).coerceAtLeast(0f)
            val top = (combined.height - overlay.height).toFloat().coerceAtLeast(0f)
            canvas.drawBitmap(overlay, left, top, null)
        }
        return combined
    }

    private fun drawDecorViewFallback(): Bitmap {
        var result: Bitmap? = null
        composeRule.runOnUiThread {
            val view: View = composeRule.activity.window.decorView
            val width = view.width.coerceAtLeast(1)
            val height = view.height.coerceAtLeast(1)
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            view.draw(canvas)
            result = bmp
        }
        return requireNotNull(result)
    }

    private fun hasVisualContent(bitmap: Bitmap): Boolean {
        if (bitmap.width < 10 || bitmap.height < 10) return false
        val firstPixel = bitmap.getPixel(bitmap.width / 2, bitmap.height / 2)
        val stepX = (bitmap.width / 24).coerceAtLeast(1)
        val stepY = (bitmap.height / 24).coerceAtLeast(1)
        var distinctCount = 0
        for (y in 0 until bitmap.height step stepY) {
            for (x in 0 until bitmap.width step stepX) {
                if (bitmap.getPixel(x, y) != firstPixel) {
                    distinctCount += 1
                    if (distinctCount >= 12) return true
                }
            }
        }
        return false
    }

    private fun collectAllText(node: SemanticsNode): List<String> {
        val texts = mutableListOf<String>()
        node.config.getOrElse(SemanticsProperties.Text) { emptyList() }
            .forEach { texts.add(it.text) }
        node.config.getOrElse(SemanticsProperties.ContentDescription) { emptyList() }
            .forEach { texts.add(it) }
        node.children.forEach { texts.addAll(collectAllText(it)) }
        return texts
    }

    private fun checkNoShamingCopy(allText: List<String>, warnings: MutableList<String>) {
        val banned = listOf("overdue", "failed", "lazy", "you're behind", "streak broken")
        allText.forEach { raw ->
            val lower = raw.lowercase()
            banned.forEach { word ->
                if (lower.contains(word)) {
                    warnings.add("Shaming wording detected ('$word') in: \"$raw\"")
                }
            }
        }
    }

    private fun checkTouchTargets(
        roots: List<SemanticsNode>,
        density: Float,
        warnings: MutableList<String>,
    ) {
        val minPx = 47.5f * density // small float tolerance around 48dp
        val checked = mutableSetOf<Int>()
        fun visit(node: SemanticsNode) {
            if (node.id in checked) return
            checked.add(node.id)
            val isClickable = SemanticsActions.OnClick in node.config
            val bounds = node.boundsInRoot
            if (isClickable && bounds.width > 0f && bounds.height > 0f) {
                val label = node.config.getOrElse(SemanticsProperties.Text) { emptyList() }
                    .joinToString(" ") { it.text }
                    .ifBlank {
                        node.config.getOrElse(SemanticsProperties.ContentDescription) { emptyList() }
                            .joinToString(" ")
                    }
                    .ifBlank { "clickable#${node.id}" }
                if (bounds.height < minPx && bounds.width < minPx) {
                    val wDp = (bounds.width / density).toInt()
                    val hDp = (bounds.height / density).toInt()
                    warnings.add("Touch target <48dp (${wDp}x${hDp}dp) on '$label'")
                }
            }
            node.children.forEach { visit(it) }
        }
        roots.forEach { visit(it) }
    }

    private fun buildPhoneScenarios(): List<RenderScenario> = listOf(
        // --- PROMOTION SUITE ---
        RenderScenario(
            id = "promo_01_today_light",
            title = "Today — Quiet Wayfinder Light",
            suite = "promo",
            themeLabel = "Quiet Light",
            buildController = {
                demoController(
                    settings = SensorySettings(themeChoice = ThemeChoice.LIGHT),
                )
            },
        ),
        RenderScenario(
            id = "promo_02_today_dark",
            title = "Today — Deep Pine-Slate Dark",
            suite = "promo",
            themeLabel = "Quiet Dark",
            buildController = {
                demoController(
                    settings = SensorySettings(themeChoice = ThemeChoice.DARK),
                )
            },
        ),
        RenderScenario(
            id = "promo_03_one_thing_focus",
            title = "One-Thing-at-a-Time Focus Mode",
            suite = "promo",
            themeLabel = "Quiet Light",
            buildController = {
                demoController(settings = SensorySettings(themeChoice = ThemeChoice.LIGHT)).apply {
                    toggleOneThingMode(true)
                }
            },
        ),
        RenderScenario(
            id = "promo_04_task_detail",
            title = "Task Detail & Subtask Breakdown",
            suite = "promo",
            themeLabel = "Quiet Light",
            buildController = {
                demoController(settings = SensorySettings(themeChoice = ThemeChoice.LIGHT)).apply {
                    openTaskDetail("t-1")
                }
            },
        ),
        RenderScenario(
            id = "promo_05_routines_plan_b",
            title = "Repeatable Routines & Plan B",
            suite = "promo",
            themeLabel = "Quiet Light",
            buildController = {
                demoController(settings = SensorySettings(themeChoice = ThemeChoice.LIGHT)).apply {
                    selectDestination(AppDestination.ROUTINES)
                }
            },
        ),
        RenderScenario(
            id = "promo_06_progress_effort",
            title = "Optional Effort & Progress",
            suite = "promo",
            themeLabel = "Quiet Light",
            buildController = {
                demoController(settings = SensorySettings(themeChoice = ThemeChoice.LIGHT)).apply {
                    selectDestination(AppDestination.PROGRESS)
                }
            },
        ),
        RenderScenario(
            id = "promo_07_rest_day",
            title = "Shame-Free Rest Day",
            suite = "promo",
            themeLabel = "Quiet Light",
            buildController = {
                demoController(
                    settings = SensorySettings(themeChoice = ThemeChoice.LIGHT),
                    restDayToday = true,
                )
            },
        ),
        RenderScenario(
            id = "promo_08_settings_sensory",
            title = "Sensory & Accessibility Settings",
            suite = "promo",
            themeLabel = "Quiet Light",
            buildController = {
                demoController(settings = SensorySettings(themeChoice = ThemeChoice.LIGHT)).apply {
                    selectDestination(AppDestination.SETTINGS)
                }
            },
        ),

        // --- VERIFICATION SUITE ---
        RenderScenario(
            id = "verify_01_high_contrast_light",
            title = "Verify — High-Contrast Light",
            suite = "verify",
            themeLabel = "High-Contrast Light",
            buildController = {
                demoController(
                    settings = SensorySettings(themeChoice = ThemeChoice.HIGH_CONTRAST_LIGHT),
                )
            },
        ),
        RenderScenario(
            id = "verify_02_high_contrast_dark",
            title = "Verify — High-Contrast Dark",
            suite = "verify",
            themeLabel = "High-Contrast Dark",
            buildController = {
                demoController(
                    settings = SensorySettings(themeChoice = ThemeChoice.HIGH_CONTRAST_DARK),
                )
            },
        ),
        RenderScenario(
            id = "verify_03_calm_mode_rewards_off",
            title = "Verify — Calm Mode & Rewards Off (3-Tab Bar)",
            suite = "verify",
            themeLabel = "Calm Mode (Light)",
            buildController = {
                demoController(
                    settings = SensorySettings(
                        themeChoice = ThemeChoice.LIGHT,
                        calmMode = true,
                        rewardLevel = RewardLevel.OFF,
                    ),
                )
            },
        ),
        RenderScenario(
            id = "verify_04_font_scale_150",
            title = "Verify — 1.5x Font Scale Reflow",
            suite = "verify",
            themeLabel = "Quiet Light",
            fontScale = 1.5f,
            buildController = {
                demoController(
                    settings = SensorySettings(themeChoice = ThemeChoice.LIGHT),
                )
            },
        ),
        RenderScenario(
            id = "verify_05_font_scale_200",
            title = "Verify — 2.0x Font Scale Reflow",
            suite = "verify",
            themeLabel = "Quiet Light",
            fontScale = 2.0f,
            buildController = {
                demoController(
                    settings = SensorySettings(themeChoice = ThemeChoice.LIGHT),
                )
            },
        ),
        RenderScenario(
            id = "verify_06_rtl_today",
            title = "Verify — RTL Layout Direction",
            suite = "verify",
            themeLabel = "Quiet Light",
            layoutDirection = LayoutDirection.Rtl,
            buildController = {
                demoController(
                    settings = SensorySettings(themeChoice = ThemeChoice.LIGHT),
                )
            },
        ),
        RenderScenario(
            id = "verify_07_welcome_back_low_energy",
            title = "Verify — Welcome Back Fresh Start & Low-Energy Cap",
            suite = "verify",
            themeLabel = "Quiet Light",
            buildController = {
                demoController(
                    settings = SensorySettings(themeChoice = ThemeChoice.LIGHT),
                    hadGap = true,
                    energyToday = EnergyLevel.LOW,
                )
            },
        ),
        RenderScenario(
            id = "verify_08_quick_capture_sheet",
            title = "Verify — Fast Capture Sheet",
            suite = "verify",
            themeLabel = "Quiet Light",
            sheetOverlay = SheetOverlayMode.QUICK_CAPTURE,
            buildController = {
                demoController(settings = SensorySettings(themeChoice = ThemeChoice.LIGHT))
            },
        ),
        RenderScenario(
            id = "verify_09_stuck_help_sheet",
            title = "Verify — I'm Stuck Escape Sheet",
            suite = "verify",
            themeLabel = "Quiet Light",
            sheetOverlay = SheetOverlayMode.STUCK_HELP,
            buildController = {
                demoController(settings = SensorySettings(themeChoice = ThemeChoice.LIGHT))
            },
        ),
    )

    private fun buildTabletScenarios(): List<RenderScenario> = listOf(
        RenderScenario(
            id = "verify_10_tablet_navigation_rail",
            title = "Verify — Expanded Tablet NavigationRail",
            suite = "verify",
            themeLabel = "Quiet Light",
            widthClass = WindowWidthSizeClass.Expanded,
            deviceQualifier = "w900dp-h640dp-xhdpi",
            buildController = {
                demoController(
                    settings = SensorySettings(themeChoice = ThemeChoice.LIGHT),
                )
            },
        ),
    )

    private fun demoController(
        settings: SensorySettings,
        restDayToday: Boolean = false,
        hadGap: Boolean = false,
        energyToday: EnergyLevel? = EnergyLevel.OK,
    ): TaskTrackerController {
        val today = 20_796L // 2026-12-09 (Wed)
        val snapshot = AppSnapshot(
            tasks = listOf(
                TaskItem(
                    id = "t-1",
                    title = "Clear kitchen mugs and wipe counter",
                    nextStep = "Carry 2 mugs to the sink",
                    planB = "Stack mugs neatly by the sink",
                    subtasks = listOf(
                        Subtask("s-1", "Gather mugs from desk", done = true),
                        Subtask("s-2", "Rinse mugs and set in rack", done = false),
                        Subtask("s-3", "Quick wipe along counter edge", done = false),
                    ),
                    scheduledMinuteOfDay = 10 * 60 + 15, // 10:15 AM
                    durationMinutes = 15,
                    reminderEnabled = true,
                    bucket = TaskBucket.TODAY,
                ),
                TaskItem(
                    id = "t-2",
                    title = "Reply to Maya about Saturday train times",
                    nextStep = "Open message thread and read last note",
                    scheduledMinuteOfDay = 9 * 60 + 30, // 9:30 AM -> Scheduled time passed at 10:05 AM (Timetable Ochre)
                    durationMinutes = 10,
                    bucket = TaskBucket.TODAY,
                ),
                TaskItem(
                    id = "t-3",
                    title = "Fold clean laundry basket",
                    nextStep = "Match 3 pairs of socks",
                    durationMinutes = 25,
                    bucket = TaskBucket.TODAY,
                ),
                TaskItem(
                    id = "t-4",
                    title = "Water balcony herbs",
                    durationMinutes = 5,
                    bucket = TaskBucket.LATER,
                ),
                TaskItem(
                    id = "t-5",
                    title = "Refill water bottle",
                    bucket = TaskBucket.DONE,
                ),
            ),
            routines = listOf(
                RoutineItem(
                    id = "r-1",
                    title = "Gentle morning",
                    standardSteps = listOf(
                        RoutineStep("rm-1", "Drink a glass of water"),
                        RoutineStep("rm-2", "Open blinds or turn on soft lamp"),
                        RoutineStep("rm-3", "Choose 1 small task for today"),
                    ),
                    planBSteps = listOf(
                        RoutineStep("rm-b1", "Take a sip of water"),
                        RoutineStep("rm-b2", "Pick rest or 1 tiny step"),
                    ),
                    usePlanB = false,
                    completedStepIdsToday = setOf("rm-1", "rm-2"),
                    lastActiveEpochDay = today,
                    reminderMinuteOfDay = 8 * 60 + 30,
                ),
                RoutineItem(
                    id = "r-2",
                    title = "Evening wind-down",
                    standardSteps = listOf(
                        RoutineStep("re-1", "Put phone charger within reach"),
                        RoutineStep("re-2", "Move unfinished tasks to Not today"),
                    ),
                    planBSteps = listOf(
                        RoutineStep("re-b1", "Plug in phone and rest"),
                    ),
                    usePlanB = true,
                    completedStepIdsToday = emptySet(),
                    lastActiveEpochDay = today,
                ),
            ),
            settings = settings,
            energyToday = energyToday,
            energyEpochDay = today,
            restDayEpochDay = if (restDayToday) today else null,
            lastOpenedEpochDay = if (hadGap) today - 4 else today,
            effortEvents = listOf(
                EffortEvent("e-1", EffortEventType.TASK_CAPTURED, 1L, today),
                EffortEvent("e-2", EffortEventType.TINY_STEP_ADDED, 2L, today),
                EffortEvent("e-3", EffortEventType.SUBTASK_DONE, 3L, today),
                EffortEvent("e-4", EffortEventType.ROUTINE_STEP_DONE, 4L, today),
                EffortEvent("e-5", EffortEventType.PLAN_B_USED, 5L, today),
                EffortEvent("e-6", EffortEventType.TASK_DONE, 6L, today),
                EffortEvent("e-7", EffortEventType.REST_DAY_CHOSEN, 7L, today - 1),
                EffortEvent("e-8", EffortEventType.RETURNED_AFTER_GAP, 8L, today - 2),
                EffortEvent("e-9", EffortEventType.TASK_DONE, 9L, today - 2),
                EffortEvent("e-10", EffortEventType.TASK_DONE, 10L, today - 3),
            ),
        )
        return TaskTrackerController(
            store = SnapshotMemoryStore(snapshot),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
            clockEpochDay = { today },
            clockMinuteOfDay = { 10 * 60 + 5 }, // 10:05 AM
            clockEpochMillis = { 1_796_828_700_000L },
        )
    }
}
