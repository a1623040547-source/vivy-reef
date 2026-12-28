package app.vivy.android.reef

import kotlin.math.*

fun Ocean.stage(reef:Reef){
    for(jet in reef.jets){
        val x=abs(jet)
        val tint=if(jet<0)0xffb28a else ICE
        box(x,286f,100f,352f,24f,tint,44)
        for(i in 0..5){
            val f=(i*55+time*90)%324
            val y=if(jet<0)112+f else 450-f
            for(side in listOf(-1,1))line(x+side*19,y,x,y-sign(jet)*13,5f,tint,185)
            bubble(x+sin(i*4f)*38,y-5,5f)
        }
        box(x,453f,107f,17f,5f,INK)
        for(i in -3..3)box(x+i*13,453f,7f,9f,2f,tint)
    }
    if(reef.mission.linked){
        val pair=reef.blocks.filter{it.kind=='J'}
        val a=pair.first();val b=pair.last()
        if(!a.dead&&!b.dead){
            line(a.x,a.y,b.x,b.y,8f,INK);line(a.x,a.y,b.x,b.y,4f,0xff7ece)
            for(i in 0..9){val t=(i+time*2)%10/10;dot(a.x+(b.x-a.x)*t,a.y+(b.y-a.y)*t,4f,WHITE)}
        }
    }
    val locked=reef.locked
    for(b in reef.blocks){
        if(b.dead)continue
        val x=b.x;val y=b.y
        when(b.kind){
            'O','R'->{
                val portal=b.kind=='O';val tint=if(portal)0xd095ff else 0x65ffbd
                dot(x,y,34f,INK,184);dot(x,y,29f,tint,255,5f)
                for(i in 0..5){val a=i*PI.toFloat()/3+time*2;dot(x+29*cos(a),y+29*sin(a),3f,WHITE)}
                if(portal){for(d in listOf(-1,1))line(x-6,y+d*12,x+7,y,5f,tint)}
                else for(i in -1..1)dot(x+i*11,y+if(i==0)-6 else 6,6f,tint)
            }
            'K'->{
                dot(x,y-11,18f,INK,255,10f);dot(x,y-11,18f,SUN,255,5f)
                box(x,y+10,54f,49f,9f,INK);grad(x,y+9,48f,42f,7f,0xfff895,0xff992e)
                dot(x,y+5,7f,INK);box(x,y+14,7f,13f,3f,INK)
            }
            else->{
                block(b)
                if(b.kind=='J'&&(locked||b.shield>0)){
                    val tint=if(locked)SUN else ICE
                    box(x,y,b.w+5,b.h+5,17f,tint,200,4f)
                    dot(x,y-42,15f,INK);text(if(locked)"锁" else "${b.shield}",x,y-42,17f,tint)
                }
            }
        }
    }
}

fun Ocean.awards(stars:Int,elapsed:Float){
    for(i in 0..2){
        val x=402f+78*i;val y=if(i==1)234f else 247f
        val age=elapsed-Cues.STEP*(i+1)
        val lit=i<stars&&age>=0
        val pop=if(lit)sin(min(1f,age/.21f)*PI).toFloat() else 0f
        if(lit&&age<.48f){
            val t=age/.48f
            for(j in 0..11){
                val a=j*PI.toFloat()/6
                dot(x+(32+55*t)*cos(a),y+(32+55*t)*sin(a),4f*(1-t),if(j%2==0)SUN else WHITE)
            }
        }
        star(x,y,(if(i==1)40f else 33f)*(1+.23f*pop),lit)
    }
    val t=elapsed-Cues.STEP*(stars+1)
    if(t in 0f..1.55f)for(j in 0..47){
        val side=if(j%2==0)1 else -1
        val age=t-(j*17%31)*.004f
        if(age<0)continue
        val x=480+side*(196+age*(45+215*abs(sin(j*2.37f))))
        val y=292-age*(198+327*abs(cos(j*1.79f)))+342*age*age
        c.save();c.rotate(j*47+age*320,x,y)
        box(x,y,4f+j%3,8f+j%6,2f,when(j%3){0->ICE;1->SUN;else->0xff89bc},min(255,((1.55f-t)*350).toInt()))
        c.restore()
    }
}
