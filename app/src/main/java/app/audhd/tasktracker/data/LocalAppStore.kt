package app.audhd.tasktracker.data

import app.audhd.tasktracker.domain.model.AppSnapshot
import app.audhd.tasktracker.domain.model.RoutineItem
import app.audhd.tasktracker.domain.model.RoutineStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

interface AppStateStore {
    suspend fun load(): AppSnapshot
    suspend fun save(snapshot: AppSnapshot)
    suspend fun exportJson(snapshot: AppSnapshot): String
    suspend fun clearAll()
}

/**
 * Local-first offline persistence using atomic file replacement (PR-1, PR-2, NR-1, NR-4).
 * Keeps zero sensitive secrets in logs and requires no account or network.
 */
class LocalJsonAppStore(
    private val storageFile: File,
) : AppStateStore {

    private val mutex = Mutex()
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override suspend fun load(): AppSnapshot = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (!storageFile.exists()) {
                return@withLock defaultInitialSnapshot()
            }
            runCatching {
                json.decodeFromString<AppSnapshot>(storageFile.readText())
            }.getOrElse {
                defaultInitialSnapshot()
            }
        }
    }

    override suspend fun save(snapshot: AppSnapshot) = withContext(Dispatchers.IO) {
        mutex.withLock {
            storageFile.parentFile?.mkdirs()
            val tempFile = File(storageFile.parentFile, "${storageFile.name}.tmp")
            tempFile.writeText(json.encodeToString(snapshot))
            if (!tempFile.renameTo(storageFile)) {
                tempFile.copyTo(storageFile, overwrite = true)
                tempFile.delete()
            }
        }
    }

    override suspend fun exportJson(snapshot: AppSnapshot): String = json.encodeToString(snapshot)

    override suspend fun clearAll() = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (storageFile.exists()) {
                storageFile.delete()
            }
        }
    }

    companion object {
        /**
         * Clean, optional routine starter templates (FR-RTN-1). Tasks start empty so first-run
         * never imposes fabricated clutter or a setup gate (FR-CAP-1).
         */
        fun defaultInitialSnapshot(): AppSnapshot = AppSnapshot(
            tasks = emptyList(),
            routines = listOf(
                RoutineItem(
                    id = "routine-gentle-morning",
                    title = "Gentle morning",
                    standardSteps = listOf(
                        RoutineStep("gm-1", "Drink a glass of water"),
                        RoutineStep("gm-2", "Open blinds or turn on a soft light"),
                        RoutineStep("gm-3", "Pick 1 small task for today"),
                    ),
                    planBSteps = listOf(
                        RoutineStep("gm-b1", "Drink a sip of water"),
                        RoutineStep("gm-b2", "Choose rest or 1 tiny step"),
                    ),
                ),
                RoutineItem(
                    id = "routine-evening-shutdown",
                    title = "Evening wind-down",
                    standardSteps = listOf(
                        RoutineStep("ev-1", "Put phone charger in reach"),
                        RoutineStep("ev-2", "Move unfinished tasks to Not today"),
                        RoutineStep("ev-3", "Set tomorrow's quiet start"),
                    ),
                    planBSteps = listOf(
                        RoutineStep("ev-b1", "Plug in phone and rest"),
                    ),
                ),
            ),
        )
    }
}
