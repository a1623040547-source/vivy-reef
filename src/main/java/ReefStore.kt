package app.vivy.android.reef

import android.content.SharedPreferences
import org.json.JSONObject

internal fun reefScores(prefs: SharedPreferences) = IntArray(missions.size) { prefs.getInt("stars$it", 0) }
internal fun reefProgress(scores: IntArray): JSONObject {
    val next = scores.indexOfFirst { it == 0 }
    return JSONObject().put("cleared", scores.count { it > 0 }).put("levels", scores.size)
        .put("stars", scores.sum()).put("maxStars", scores.size * 3)
        .put("next", names.getOrNull(next) ?: JSONObject.NULL)
        .put("byLevel", org.json.JSONArray(scores.toList()))
}
