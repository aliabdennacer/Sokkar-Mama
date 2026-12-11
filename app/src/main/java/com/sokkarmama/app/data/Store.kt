package com.sokkarmama.app.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** How Mom takes a medicine relative to food. */
enum class Meal(val darija: String, val english: String) {
    BEFORE("قبل الماكلة", "Before meal"),
    WITH("مع الماكلة", "With meal"),
    AFTER("من بعد الماكلة", "After meal")
}

data class Medicine(
    val id: String,
    val name: String,
    val dose: String,
    val times: List<String>, // "HH:mm", clock based
    val meal: Meal,
    val pills: Int
)

data class Reading(val time: Long, val value: Int, val afterMeal: Boolean)

data class Contact(val name: String, val phone: String)

data class AppData(
    val onboarded: Boolean = false,
    val pin: String = "",
    val textScale: Float = 1.15f,
    val speechRate: Float = 0.85f,
    val lowLimit: Int = 70,
    val highLimit: Int = 180,
    val medicines: List<Medicine> = emptyList(),
    val readings: List<Reading> = emptyList(),
    /** Entries look like "medId|yyyy-MM-dd|HH:mm". */
    val taken: Set<String> = emptySet(),
    /** Daily counters, keyed "yyyy-MM-dd|name" (water, walk, feet, tea). */
    val counters: Map<String, Int> = emptyMap(),
    val family: List<Contact> = emptyList(),
    val voiceScore: Int = -1,
    val teaTarget: Int = 6,
    /** Simple mode hides everything on Home except the essentials. */
    val simpleMode: Boolean = false,
    /** Caregiver/doctor overrides of a food verdict: foodId -> GREEN/AMBER/RED. */
    val foodOverrides: Map<String, String> = emptyMap()
)

/** Tiny persistent store: one JSON blob in SharedPreferences, exposed as a StateFlow. */
object Store {
    private var prefs: SharedPreferences? = null
    private val _data = MutableStateFlow(AppData())
    val data: StateFlow<AppData> = _data

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences("sokkar", Context.MODE_PRIVATE)
        prefs = p
        _data.value = decode(p.getString("data", null))
    }

    fun update(change: (AppData) -> AppData) {
        val next = change(_data.value)
        _data.value = next
        prefs?.edit()?.putString("data", encode(next))?.apply()
    }

    fun day(time: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(time))
    fun today(): String = day(System.currentTimeMillis())
    fun daysAgo(n: Int): String {
        val c = Calendar.getInstance()
        c.add(Calendar.DAY_OF_YEAR, -n)
        return day(c.timeInMillis)
    }

    fun counter(name: String, date: String = today()): Int = _data.value.counters["$date|$name"] ?: 0
    fun setCounter(name: String, value: Int) = update {
        it.copy(counters = it.counters + ("${today()}|$name" to value.coerceAtLeast(0)))
    }

    fun isTaken(medId: String, time: String, date: String = today()) = "$medId|$date|$time" in _data.value.taken

    fun markTaken(medId: String, time: String) = update { d ->
        d.copy(
            taken = d.taken + "$medId|${today()}|$time",
            medicines = d.medicines.map { if (it.id == medId) it.copy(pills = (it.pills - 1).coerceAtLeast(0)) else it }
        )
    }

    fun addReading(value: Int, afterMeal: Boolean) = update {
        it.copy(readings = (it.readings + Reading(System.currentTimeMillis(), value, afterMeal)).takeLast(1000))
    }

    // ---- JSON ----

    private fun encode(d: AppData): String {
        val o = JSONObject()
        o.put("onboarded", d.onboarded)
        o.put("pin", d.pin)
        o.put("textScale", d.textScale.toDouble())
        o.put("speechRate", d.speechRate.toDouble())
        o.put("lowLimit", d.lowLimit)
        o.put("highLimit", d.highLimit)
        o.put("voiceScore", d.voiceScore)
        o.put("teaTarget", d.teaTarget)
        o.put("simpleMode", d.simpleMode)
        o.put("foodOverrides", JSONObject().apply { d.foodOverrides.forEach { (k, v) -> put(k, v) } })
        o.put("medicines", JSONArray().apply {
            d.medicines.forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id); put("name", m.name); put("dose", m.dose)
                    put("times", JSONArray(m.times)); put("meal", m.meal.name); put("pills", m.pills)
                })
            }
        })
        o.put("readings", JSONArray().apply {
            d.readings.forEach { r ->
                put(JSONObject().apply { put("t", r.time); put("v", r.value); put("a", r.afterMeal) })
            }
        })
        o.put("taken", JSONArray(d.taken.toList()))
        o.put("counters", JSONObject().apply { d.counters.forEach { (k, v) -> put(k, v) } })
        o.put("family", JSONArray().apply {
            d.family.forEach { c -> put(JSONObject().apply { put("name", c.name); put("phone", c.phone) }) }
        })
        return o.toString()
    }

    private fun decode(s: String?): AppData {
        if (s.isNullOrBlank()) return AppData()
        return try {
            val o = JSONObject(s)
            val meds = o.optJSONArray("medicines") ?: JSONArray()
            val reads = o.optJSONArray("readings") ?: JSONArray()
            val taken = o.optJSONArray("taken") ?: JSONArray()
            val counters = o.optJSONObject("counters") ?: JSONObject()
            val fam = o.optJSONArray("family") ?: JSONArray()
            val over = o.optJSONObject("foodOverrides") ?: JSONObject()
            AppData(
                onboarded = o.optBoolean("onboarded", false),
                pin = o.optString("pin", ""),
                textScale = o.optDouble("textScale", 1.15).toFloat(),
                speechRate = o.optDouble("speechRate", 0.85).toFloat(),
                lowLimit = o.optInt("lowLimit", 70),
                highLimit = o.optInt("highLimit", 180),
                voiceScore = o.optInt("voiceScore", -1),
                teaTarget = o.optInt("teaTarget", 6),
                simpleMode = o.optBoolean("simpleMode", false),
                foodOverrides = over.keys().asSequence().associateWith { over.getString(it) },
                medicines = (0 until meds.length()).map { i ->
                    val m = meds.getJSONObject(i)
                    val t = m.optJSONArray("times") ?: JSONArray()
                    Medicine(
                        id = m.getString("id"),
                        name = m.optString("name"),
                        dose = m.optString("dose"),
                        times = (0 until t.length()).map { t.getString(it) },
                        meal = runCatching { Meal.valueOf(m.optString("meal", "WITH")) }.getOrDefault(Meal.WITH),
                        pills = m.optInt("pills", 0)
                    )
                },
                readings = (0 until reads.length()).map { i ->
                    val r = reads.getJSONObject(i)
                    Reading(r.getLong("t"), r.getInt("v"), r.optBoolean("a", false))
                },
                taken = (0 until taken.length()).map { taken.getString(it) }.toSet(),
                counters = counters.keys().asSequence().associateWith { counters.getInt(it) },
                family = (0 until fam.length()).map { i ->
                    val c = fam.getJSONObject(i)
                    Contact(c.optString("name"), c.optString("phone"))
                }
            )
        } catch (e: Exception) {
            AppData()
        }
    }
}
