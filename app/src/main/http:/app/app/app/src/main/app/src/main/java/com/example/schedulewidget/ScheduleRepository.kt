package com.example.schedulewidget

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

data class TimeSlot(val start: String, val end: String)

data class Lesson(
    val name: String,
    val teacher: String,
    val room: String
) {
    val isEmpty: Boolean get() = name.isBlank()
}

object ScheduleRepository {

    private const val PREFS = "schedule_prefs"
    private const val KEY_SLOTS = "time_slots"
    private const val KEY_DAYS = "days"

    private fun prefs(ctx: Context): SharedPreferences =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun loadSlots(ctx: Context): MutableList<TimeSlot> {
        val raw = prefs(ctx).getString(KEY_SLOTS, null)
        val result = mutableListOf<TimeSlot>()
        if (raw == null) {
            result.addAll(defaultSlots())
        } else {
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    result.add(TimeSlot(o.getString("start"), o.getString("end")))
                }
            } catch (_: Exception) {
                result.addAll(defaultSlots())
            }
        }
        return result
    }

    fun saveSlots(ctx: Context, slots: List<TimeSlot>) {
        val arr = JSONArray()
        slots.forEach {
            arr.put(JSONObject().apply {
                put("start", it.start)
                put("end", it.end)
            })
        }
        prefs(ctx).edit().putString(KEY_SLOTS, arr.toString()).apply()
    }

    private fun defaultSlots(): List<TimeSlot> = listOf(
        TimeSlot("08:00", "08:40"),
        TimeSlot("08:50", "09:30"),
        TimeSlot("09:50", "10:30"),
        TimeSlot("10:50", "11:30"),
        TimeSlot("11:40", "12:20"),
        TimeSlot("12:30", "13:10"),
        TimeSlot("13:20", "14:00"),
        TimeSlot("14:20", "15:00"),
        TimeSlot("15:20", "16:00")
    )

    fun loadDays(ctx: Context): MutableList<MutableList<Lesson>> {
        val raw = prefs(ctx).getString(KEY_DAYS, null)
        val days = MutableList(7) { mutableListOf<Lesson>() }
        if (raw != null) {
            try {
                val root = JSONObject(raw)
                for (d in 0..6) {
                    val dayArr = root.optJSONArray("day_$d") ?: JSONArray()
                    val list = mutableListOf<Lesson>()
                    for (i in 0 until dayArr.length()) {
                        val o = dayArr.getJSONObject(i)
                        list.add(
                            Lesson(
                                name = o.optString("name", ""),
                                teacher = o.optString("teacher", ""),
                                room = o.optString("room", "")
                            )
                        )
                    }
                    days[d] = list
                }
            } catch (_: Exception) { }
        }
        return days
    }

    fun saveDays(ctx: Context, days: List<List<Lesson>>) {
        val root = JSONObject()
        for (d in 0..6) {
            val arr = JSONArray()
            days[d].forEach { l ->
                arr.put(JSONObject().apply {
                    put("name", l.name)
                    put("teacher", l.teacher)
                    put("room", l.room)
                })
            }
            root.put("day_$d", arr)
        }
        prefs(ctx).edit().putString(KEY_DAYS, root.toString()).apply()
    }

    data class WidgetState(
        val currentLesson: Lesson?,
        val currentSlot: TimeSlot?,
        val nextLessonName: String?,
        val statusText: String,
        val isHome: Boolean
    )

    fun currentDayIndex(): Int {
        val cal = Calendar.getInstance()
        val jsDay = cal.get(Calendar.DAY_OF_WEEK)
        return if (jsDay == Calendar.SUNDAY) 6 else jsDay - 2
    }

    fun minutesNow(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun parseMinutes(t: String): Int {
        val parts = t.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h * 60 + m
    }

    fun computeState(ctx: Context): WidgetState {
        val dayIdx = currentDayIndex()
        val days = loadDays(ctx)
        val slots = loadSlots(ctx)
        val today = days[dayIdx]
        val now = minutesNow()

        var current: Lesson? = null
        var currentSlot: TimeSlot? = null
        var nextName: String? = null

        for (i in today.indices) {
            val l = today[i]
            if (l.isEmpty) continue
            val slot = slots.getOrNull(i) ?: continue
            val s = parseMinutes(slot.start)
            val e = parseMinutes(slot.end)
            if (now in s..e) {
                current = l
                currentSlot = slot
            }
            if (nextName == null && now < s) {
                nextName = l.name
            }
        }

        val isHome = current == null && nextName == null
        val status = when {
            current != null -> current.name
            nextName != null -> "Скоро: $nextName"
            else -> "Домой"
        }

        return WidgetState(
            currentLesson = current,
            currentSlot = currentSlot,
            nextLessonName = nextName,
            statusText = status,
            isHome = isHome
        )
    }
}
