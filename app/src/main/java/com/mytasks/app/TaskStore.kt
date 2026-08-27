package com.mytasks.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * تخزين المهام محليًا على الجهاز (بدون إنترنت) باستخدام SharedPreferences + JSON.
 */
class TaskStore(context: Context) {

    private val prefs = context.getSharedPreferences("tasks_store", Context.MODE_PRIVATE)

    fun load(): MutableList<Task> {
        val raw = prefs.getString(KEY, "[]") ?: "[]"
        val list = mutableListOf<Task>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    Task(
                        id = o.getLong("id"),
                        title = o.getString("title"),
                        done = o.optBoolean("done", false)
                    )
                )
            }
        } catch (_: Exception) {
        }
        return list
    }

    fun save(tasks: List<Task>) {
        val arr = JSONArray()
        for (t in tasks) {
            val o = JSONObject()
            o.put("id", t.id)
            o.put("title", t.title)
            o.put("done", t.done)
            arr.put(o)
        }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    companion object {
        private const val KEY = "tasks_json"
    }
}
