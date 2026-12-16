package dev.chungjungsoo.gptmobile.data.safety

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/** Why an item ended up in the blocked log. */
enum class BlockedKind {
    /** The user's message contained an explicit term and was refused locally. */
    INPUT,

    /** The model reply was rejected by the local classifier. */
    REPLY,

    /** The local check could not run, so the reply was not shown. */
    CHECK_FAILED
}

/**
 * One blocked item.
 *
 * Only the user's question is stored (shortened). The blocked reply itself is never saved.
 */
data class BlockedEntry(
    val timeMillis: Long,
    val kind: BlockedKind,
    val question: String
)

/**
 * Small persistent log of what the content filter blocked, shown on the "what was blocked" screen.
 *
 * It is a plain object so that [ChatRepositoryImpl] (which is built by hand in unit tests) does not
 * need a new constructor parameter. Until [init] is called (for example in unit tests) every call
 * is a harmless no-op.
 */
object BlockedLog {
    private const val PREFS_NAME = "kosher_blocked_log"
    private const val KEY_ENTRIES = "entries"

    /** Only the newest entries are kept so that the log cannot grow forever. */
    private const val MAX_ENTRIES = 100

    /** The stored question is cut to this many characters. */
    private const val MAX_QUESTION_CHARS = 120

    private var prefs: SharedPreferences? = null
    private val lock = Any()
    private val _entries = MutableStateFlow<List<BlockedEntry>>(emptyList())

    /** Newest first. */
    val entries: StateFlow<List<BlockedEntry>> = _entries.asStateFlow()

    /** Loads the saved log. Called once from [dev.chungjungsoo.gptmobile.presentation.GPTMobileApp]. */
    fun init(context: Context) {
        synchronized(lock) {
            val sharedPrefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs = sharedPrefs
            _entries.value = parse(sharedPrefs.getString(KEY_ENTRIES, null))
        }
    }

    /** Adds one blocked item at the top of the log. */
    fun add(kind: BlockedKind, question: String) {
        synchronized(lock) {
            val sharedPrefs = prefs ?: return
            val entry = BlockedEntry(
                timeMillis = System.currentTimeMillis(),
                kind = kind,
                question = question.trim().take(MAX_QUESTION_CHARS)
            )
            val updated = (listOf(entry) + _entries.value).take(MAX_ENTRIES)
            _entries.value = updated
            sharedPrefs.edit().putString(KEY_ENTRIES, serialize(updated)).apply()
        }
    }

    /** Removes everything from the log. */
    fun clear() {
        synchronized(lock) {
            _entries.value = emptyList()
            prefs?.edit()?.remove(KEY_ENTRIES)?.apply()
        }
    }

    private fun serialize(items: List<BlockedEntry>): String {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject()
                    .put("t", item.timeMillis)
                    .put("k", item.kind.name)
                    .put("q", item.question)
            )
        }
        return array.toString()
    }

    private fun parse(raw: String?): List<BlockedEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val obj = array.getJSONObject(index)
                BlockedEntry(
                    timeMillis = obj.getLong("t"),
                    kind = BlockedKind.valueOf(obj.getString("k")),
                    question = obj.getString("q")
                )
            }
        }.getOrDefault(emptyList())
    }
}
