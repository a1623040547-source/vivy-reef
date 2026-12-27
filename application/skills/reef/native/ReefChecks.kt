package app.vivy.android.reef

import androidx.compose.runtime.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import org.json.JSONObject

@Composable fun ReefFrame(data: JSONObject) {
    val game = remember { Game().apply { mode = data.optString("mode", "play"); clock = 2f } }
    Canvas(Modifier.fillMaxSize()) {
        game.draw(drawContext.canvas.nativeCanvas, size.width.toInt(), size.height.toInt())
    }
}

fun reefCheck(): Boolean {
    val scores = IntArray(12)
    val game = Game(save = { level, stars, _ -> scores[level] = stars })
    for (i in missions.indices) {
        game.reset(i)
        check(game.r.left > 0 && game.r.ammo == missions[i].stock)
    }
    game.action("start")
    game.touch(0, SX, SY); game.touch(2, 66f, 350f); game.touch(3, 0f, 0f)
    check(game.r.used == 0)
    game.touch(0, SX, SY); game.touch(2, 66f, 350f); game.touch(1, 66f, 350f)
    game.pause(); game.step(1f); check(game.r.age == 0)
    game.action("play"); repeat(360) { game.step(1f / 60) }
    check(game.mode == "end" && reefProgress(scores).getInt("stars") == 3)
    check(reefProgress(scores).getString("next") == names[1])
    val resumed = Game(scores)
    resumed.action("start"); check(resumed.n == 1)
    resumed.back(); check(resumed.mode == "pause")
    resumed.back(); check(resumed.mode == "play" && resumed.n == 1)
    resumed.action("map"); check(resumed.mode == "map")
    resumed.back(); check(resumed.mode == "home")
    return reefProgress(IntArray(12) { 3 }).isNull("next")
}
