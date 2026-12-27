package app.vivy.android

import android.content.Intent
import app.vivy.android.reef.*
import org.json.JSONObject

internal class ReefModule : SkillModule, SkillPages {
    override val id = "reef"
    override val routes = setOf("dive")
    override val actions = setOf("status", "play")

    override fun launchActivity(host: Main, route: String): Boolean {
        if (route != "dive") return false
        host.startActivity(Intent(host, ReefActivity::class.java))
        return true
    }

    override fun status(host: Main) = JSONObject().put("ok", true)
        .put("data", reefProgress(reefScores(reefSpace(host).data)))

    override fun execute(guide: SkillGuide, request: JSONObject) {
        if (request.optString("action") != "play") return guide.fail("invalid")
        guide.confirm(guide.t("Deep Sea Bubble Factory", "深海泡泡工厂"),
            guide.t("Open the game in landscape?", "横屏打开游戏？"), guide.t("Play", "开始游戏")) {
            if (!guide.current()) return@confirm
            try {
                launchActivity(guide.host, "dive")
                guide.finish(JSONObject().put("ok", true).put("data", JSONObject().put("launchRequested", true)))
            } catch (_: RuntimeException) {
                guide.fail("unavailable")
            }
        }
    }
}
