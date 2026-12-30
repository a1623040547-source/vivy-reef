package app.vivy.android.reef

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ArrayBlockingQueue
import kotlin.math.*
import kotlin.random.Random

// A bank of short original PCM cues. Each voice has its own playhead.
object Cues {
    const val RATE=24000
    const val STEP=.24f
    fun sample(id:Char):ShortArray {
        val pcm=DoubleArray(RATE*2)
        var size=0
        val noise=Random(id.code)
        fun tone(hz:Int,end:Int,ms:Int,gain:Double,delay:Int=0,hiss:Double=0.0){
            val start=delay*24
            val length=ms*24
            size=max(size,start+length)
            var phase=0.0
            var air=0.0
            for(i in 0 until length){
                val u=i.toDouble()/length
                phase+=2*PI*(hz+(end-hz)*u)/RATE
                val env=min(1.0,i/96.0)*(1-u)*(1-u)
                air=air*.65+noise.nextDouble(-1.0,1.0)*.35
                pcm[start+i]+=gain*env*(sin(phase)+.16*sin(phase*2.01)+hiss*air)
            }
        }
        fun bell(hz:Int,delay:Int=0,volume:Double=.42){
            tone(hz,hz,590,volume,delay)
            tone(hz*3,hz*3,180,volume*.24,delay)
        }
        when(id){
            'L'->tone(305,520,93,.22)
            'P'->{tone(270,1060,185,.41);tone(1490,224,220,.14,16,1.5)}
            'Q'->{tone(162,1110,280,.39);tone(340,1860,224,.19,25)}
            'D'->repeat(3){tone(300+it*145,890+it*162,124,.25,it*39)}
            'W'->{tone(245,83,178,.45,0,1.65);tone(420,213,84,.22,41,2.0)}
            'G'->repeat(6){tone(1220+it*328,1080+it*303,284-it*16,.2,it*23,.3)}
            'M','A'->{tone(522,508,293,.31,0,.6);tone(1289,1260,250,.2);tone(220,93,95,.34)}
            'T'->{tone(178,43,583,.65,0,2.1);tone(336,63,280,.31,40,2.5)}
            'E'->{tone(1448,85,369,.44,0,.8);tone(210,39,465,.49,36);tone(930,144,185,.21,98)}
            'S'->repeat(3){tone(453+it*260,1690+it*190,151,.33,it*47)}
            'O'->{tone(980,126,180,.28);tone(126,1290,260,.39,91)}
            'K'->{bell(988);bell(1480,98)}
            'F'->tone(340,81,161,.21,0,1.4)
            'J'->{tone(488,922,135,.29);bell(1319,83,.24)}
            'N'->{bell(587);bell(880,107)}
            'V'->{tone(131,262,410,.45);bell(392);bell(523,76)}
            '1','2','3'->{val f=when(id){'1'->659;'2'->784;else->1047};bell(f);bell(f*2,52,.12)}
            '!'->{bell(523,0,.27);bell(659,36,.24);bell(784,72,.25);bell(1047,111,.3);bell(1568,212,.17);tone(262,262,965,.23)}
            '-'->tone(455,222,314,.25)
            else->tone(718,924,72,.21)
        }
        return ShortArray(size){(pcm[it]*19000).toInt().coerceIn(-32767,32767).toShort()}
    }
}

class Effects {
    private class Voice(val data:ShortArray,var cursor:Int=0)
    private val events=ArrayBlockingQueue<Char>(48)
    private val last=mutableMapOf<Char,Long>()
    private var worker:Thread?=null
    fun play(id:Char){
        if(worker==null)return
        val now=android.os.SystemClock.uptimeMillis()
        if(now-(last[id]?:-100L)<45)return
        last[id]=now
        events.offer(id)
    }
    fun start(){
        if(worker!=null)return
        worker=Thread({mix()},"Reef effects").apply{start()}
    }
    fun stop(){worker?.interrupt();worker=null;events.clear();last.clear()}
    private fun mix(){
        var output:AudioTrack?=null
        try {
            val bank="BLPQDWMAGTESOKFJNV123!-".associateWith{Cues.sample(it)}
            val minBytes=AudioTrack.getMinBufferSize(Cues.RATE,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT)
            val track=AudioTrack.Builder().setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                .setAudioFormat(AudioFormat.Builder().setSampleRate(Cues.RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build())
                .setTransferMode(AudioTrack.MODE_STREAM).setBufferSizeInBytes(max(1920,minBytes)).build()
            output=track
            val voices=mutableListOf<Voice>()
            val frame=ShortArray(240)
            var tail=0
            val sum=IntArray(frame.size)
            track.play()
            while(!Thread.currentThread().isInterrupted){
                var event:Char?=if(voices.isEmpty()&&tail<=0)events.take() else events.poll()
                tail--
                while(event!=null){
                    tail=20
                    if(event=='V')voices.clear()
                    if(voices.size>=10)voices.removeAt(0)
                    voices.add(Voice(bank.getValue(event)))
                    event=events.poll()
                }
                sum.fill(0)
                val iter=voices.iterator()
                while(iter.hasNext()){
                    val v=iter.next()
                    for(i in 0 until min(frame.size,v.data.size-v.cursor))sum[i]=sum[i]+v.data[v.cursor++].toInt()
                    if(v.cursor>=v.data.size)iter.remove()
                }
                for(i in frame.indices)frame[i]=sum[i].coerceIn(-32000,32000).toShort()
                if(track.write(frame,0,frame.size)<0)break
            }
        }catch(_:InterruptedException){}catch(e:RuntimeException){android.util.Log.w("Reef","Effects unavailable",e)}finally{output?.release()}
    }
}
