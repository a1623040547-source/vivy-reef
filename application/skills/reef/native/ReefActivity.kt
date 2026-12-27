package app.vivy.android

import app.vivy.android.reef.Game
import app.vivy.android.reef.Effects
import app.vivy.android.reef.Tide
import app.vivy.android.reef.reefScores
import app.vivy.android.reef.reefSpace

import android.os.Bundle

import android.view.*
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInteropFilter

class ReefActivity:ComponentActivity(){
 private lateinit var game:Game
 private val audio=Effects()
 private val tide=Tide()
 private var foreground=false
 private var lastBuzz=0L
 private fun buzz(kind:Char){
  if(!foreground)return
  val now=android.os.SystemClock.uptimeMillis()
  if(now-lastBuzz<78&&kind!='E')return
  lastBuzz=now
  window.decorView.performHapticFeedback(if(kind in "TE!") HapticFeedbackConstants.LONG_PRESS else HapticFeedbackConstants.KEYBOARD_TAP)
 }
 private fun syncMusic(){tide.set(foreground&&game.music&&game.mode!="pause")}

 @OptIn(ExperimentalComposeUiApi::class)
 override fun onCreate(state:Bundle?){super.onCreate(state)
  requestedOrientation=android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
  val space=reefSpace(this)
  val prefs=space.data
  val config=space.config
  game=Game(reefScores(prefs),{level,stars,used->
   if(level<0)config.edit().putBoolean(when(level){-2->"music";-3->"vibration";else->"mute"},stars==1).apply()
   else prefs.edit().putInt("stars$level",stars).putInt("best$level",minOf(used,prefs.getInt("best$level",99))).apply()
  },audio::play);game.muted=config.getBoolean("mute",false)
  game.music=config.getBoolean("music",!game.muted);game.tactile=config.getBoolean("vibration",true);game.pulse=::buzz
  if(prefs.contains("stars0"))game.mode="home"
  val detector=ScaleGestureDetector(this,object:ScaleGestureDetector.SimpleOnScaleGestureListener(){override fun onScale(d:ScaleGestureDetector):Boolean{game.pinch(d.scaleFactor);return true}})
  onBackPressedDispatcher.addCallback(this,object:OnBackPressedCallback(true){override fun handleOnBackPressed(){if(game.mode=="home")finish() else game.back()}})
  setContent{
   var frame by remember{mutableStateOf(0L)}
   LaunchedEffect(Unit){var last=0L;while(true){withFrameNanos{now->if(last!=0L)game.step(((now-last)/1e9f).coerceIn(0f,.05f));syncMusic();last=now;frame=now}}}
   Canvas(Modifier.fillMaxSize().pointerInteropFilter{e->detector.onTouchEvent(e);if(e.pointerCount>1)game.touch(3,0f,0f) else game.touch(e.actionMasked,e.x,e.y);true}){
    if(frame>=0)game.draw(drawContext.canvas.nativeCanvas,size.width.toInt(),size.height.toInt())
   }
  }
 }
 override fun onResume(){super.onResume();foreground=true;syncMusic();audio.start()}
 override fun onPause(){foreground=false;game.pause();syncMusic();audio.stop();super.onPause()}
 @Suppress("DEPRECATION") override fun onWindowFocusChanged(focus:Boolean){super.onWindowFocusChanged(focus);if(focus)window.decorView.systemUiVisibility=View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION}
}
