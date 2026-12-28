package app.vivy.android.reef

import android.media.*
import kotlin.math.*

// Eight bars, 90 bpm. Mix into a circular buffer so the bell tails cross the loop point.
class Tide {
 private val rate=24000
 private val eighth=8000
 @Volatile private var active=false
 @Volatile private var samples:ShortArray?=null
 private var worker:Thread?=null
 private fun compose():ShortArray {
  val mix=FloatArray(64*eighth)
  fun voice(at:Int,note:Int,length:Int,level:Double,bell:Boolean=false){
   val hz=440.0*2.0.pow((note-69)/12.0);val frames=length*eighth
   for(i in 0 until frames){val t=i.toDouble()/rate;val phase=t*hz*2*PI
    val env=min(1.0,i/(if(bell)160.0 else 4300.0))*min(1.0,(frames-i)/5800.0)
    val wave=if(bell)exp(-3.6*t)*(sin(phase+.65*exp(-7*t)*sin(phase*2.01))+.18*sin(phase*3)) else sin(phase)+.28*sin(phase*1.004)+.12*sin(phase*2)
    val pos=(at*eighth+i)%mix.size;mix[pos]+=(level*env*wave).toFloat()
   }
  }
  val chords=arrayOf(intArrayOf(45,52,59,60),intArrayOf(41,48,55,57),intArrayOf(48,55,62,64),intArrayOf(43,50,57,59),intArrayOf(38,45,52,53),intArrayOf(45,52,55,60),intArrayOf(41,48,57,60),intArrayOf(43,50,57,62))
  val melody=intArrayOf(76,71,72,79, 69,76,72,0, 74,79,83,76, 71,69,74,0, 77,72,76,69, 67,71,76,79, 81,76,72,67, 74,71,69,0)
  for(bar in chords.indices){val c=chords[bar];val start=8*bar
   for(j in c.indices)voice(start,c[j],9,if(j==0).105 else .052)
   for(j in 0..3){val n=melody[4*bar+j];if(n!=0){val at=start+intArrayOf(0,3,4,6)[j];voice(at,n,4,.14,true);voice(at+3,n,3,.034,true)}}
   voice(start+5,c[1],3,.09,true)
  }
  return ShortArray(mix.size){(mix[it]*26000).toInt().coerceIn(-32767,32767).toShort()}
 }
 @Synchronized fun set(on:Boolean){
  if(active==on)return;active=on
  if(!on){worker?.interrupt();worker=null;return}
  worker=Thread({
   val thread=Thread.currentThread();var track:AudioTrack?=null
   try{
    val data=samples?:compose().also{samples=it};if(thread.isInterrupted)return@Thread
    val player=AudioTrack.Builder().setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).setAudioFormat(AudioFormat.Builder().setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build()).setBufferSizeInBytes(data.size*2).setTransferMode(AudioTrack.MODE_STATIC).build()
    track=player;check(player.write(data,0,data.size)==data.size);check(player.setLoopPoints(0,data.size,-1)==0);player.setVolume(.65f)
    if(!thread.isInterrupted)player.play();while(active&&!thread.isInterrupted)Thread.sleep(1000)
   }catch(_:InterruptedException){}catch(e:RuntimeException){android.util.Log.w("Tide","Audio unavailable",e)}finally{track?.release()}
  },"Tide synth").apply{start()}
 }
}
