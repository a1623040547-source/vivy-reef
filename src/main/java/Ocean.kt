package app.vivy.android.reef

import android.graphics.*
import kotlin.math.*
import kotlin.random.Random

const val INK=0x073455
const val ICE=0xb3ffff
const val SUN=0xffcb44
const val WHITE=0xffffff
class Ocean {
 lateinit var c:Canvas
 val p=Paint(Paint.ANTI_ALIAS_FLAG).apply{strokeCap=Paint.Cap.ROUND;strokeJoin=Paint.Join.ROUND;typeface=Typeface.DEFAULT_BOLD;textAlign=Paint.Align.CENTER}
 val path=Path()
 var time=0f
 fun color(k:Int)=k or -0x1000000
 fun pen(k:Int,a:Int=255,s:Float=0f):Paint{p.shader=null;p.color=color(k);p.alpha=a.coerceIn(0,255);p.style=if(s==0f)Paint.Style.FILL else Paint.Style.STROKE;p.strokeWidth=s;return p}
 fun dot(x:Float,y:Float,r:Float,k:Int,a:Int=255,s:Float=0f)=c.drawCircle(x,y,r,pen(k,a,s))
 fun oval(x:Float,y:Float,w:Float,h:Float,k:Int,a:Int=255)=c.drawOval(x-w,y-h,x+w,y+h,pen(k,a))
 fun box(x:Float,y:Float,w:Float,h:Float,r:Float,k:Int,a:Int=255,s:Float=0f)=c.drawRoundRect(x-w/2,y-h/2,x+w/2,y+h/2,r,r,pen(k,a,s))
 fun grad(x:Float,y:Float,w:Float,h:Float,r:Float,k:Int,l:Int){pen(k).shader=LinearGradient(x,y-h/2,x,y+h/2,color(k),color(l),Shader.TileMode.CLAMP);c.drawRoundRect(x-w/2,y-h/2,x+w/2,y+h/2,r,r,p)}
 fun line(x:Float,y:Float,u:Float,v:Float,s:Float,k:Int,a:Int=255)=c.drawLine(x,y,u,v,pen(k,a,s))
 fun text(t:String,x:Float,y:Float,size:Float,k:Int=WHITE,outline:Float=0f){p.textSize=size;val base=y-(p.ascent()+p.descent())*.5f;if(outline>0)c.drawText(t,x,base,pen(INK,255,outline));c.drawText(t,x,base,pen(k))}
 fun poly(k:Int,vararg pts:Float,a:Int=255){path.rewind();path.moveTo(pts[0],pts[1]);for(i in 2 until pts.size step 2)path.lineTo(pts[i],pts[i+1]);path.close();c.drawPath(path,pen(k,a))}
 fun star(x:Float,y:Float,r:Float,on:Boolean=true){path.rewind();repeat(10){val angle=it*PI/5-PI/2;val q=if(it%2==0)r else r*.53f;val xx=x+cos(angle).toFloat()*q;val yy=y+sin(angle).toFloat()*q;if(it==0)path.moveTo(xx,yy)else path.lineTo(xx,yy)};path.close();c.drawPath(path,pen(if(on)0xb05a28 else INK,255,r*.24f));c.drawPath(path,pen(if(on)SUN else 0x417498));if(on)line(x-r*.47f,y-r*.22f,x-r*.14f,y-r*.27f,r*.12f,0xfffaca)}
 fun bubble(x:Float,y:Float,r:Float){dot(x,y,r,ICE,24);dot(x,y,r,ICE,104,1.2f);dot(x-r*.35f,y-r*.48f,r*.18f,WHITE,184)}
 fun coral(x:Float,y:Float,sz:Float,k:Int,t:Float){c.save();c.translate(x,y);c.scale(sz,sz);c.rotate(sin(t+x)*3);for(j in -2..2){val u=j*18f;val h=-88f+abs(j)*18f+sin(x+j)*10;path.rewind();path.moveTo(0f,0f);path.cubicTo(0f,-43f,u,-19f,u,h);c.drawPath(path,pen(k,255,10f));line(u,h+19,u+if(j>0)13 else -12,h+9,7f,k);dot(u,h,4.3f,0xffd986,102)};c.restore()}
 fun scene(ch:Int,t:Float){
  val rnd=Random(250+ch);val top=intArrayOf(0x49e5ee,0x39cbc3,0x5386e6)[ch];val dark=intArrayOf(0x064686,0x07425b,0x231957)[ch]
  grad(480f,179f,2600f,800f,0f,top,dark)
  for(i in -6..11){val x=i*116f+sin(i+t*.24f)*19;poly(0xc5ffff,x,-130f,x+76,-130f,x-149,500f,x-328,500f,a=if(i%3==0)27 else 12)}
  repeat(62){oval(rnd.nextFloat()*1700-370,rnd.nextFloat()*48-10,rnd.nextFloat()*90+22,2+rnd.nextFloat()*6,0xbafffc,52)}
  for(layer in 0..1){for(i in -6..16){val x=i*95f+layer*52;val y=277+90f*layer+sin(i*3.4f+layer)*59+rnd.nextFloat()*50;val k=if(layer==0)0x115182 else 0x092f65
   oval(x,y+170,114f,177f,k,if(layer==0)51 else 94)
   if(ch>0||i%5==0){val h=40+rnd.nextFloat()*88;box(x,y,51f,h*2,12f,k,89);box(x,y-h,66f,18f,5f,k,104);repeat(3){dot(x,y-h+22+it*21,5f,ICE,76)};line(x,y-10,x+68,y-10,16f,k,105);line(x+68,y-10,x+68,y+80,16f,k,105)}
  }}
  repeat(15){val x=(it*29+t*13)%1500+263;val y=154+sin(it*42f)*31+(it%4)*13;val s=5+it%4f;oval(x,y,s,s*.42f,0x064977,91);poly(0x064977,x-s*.6f,y,x-s*1.6f,y-s*.56f,x-s*1.6f,y+s*.56f,a=91)}
  repeat(98){val x=rnd.nextFloat()*1640-330+sin(t+it)*7;val y=500-(rnd.nextFloat()*644+t*(6+it%13))%644;if(it%6==0)bubble(x,y,3f+it%7)else dot(x,y,1f+it%2,ICE,100)}
  for(i in -5..17){val x=i*75f;val size=if(x<78||x>886)1.35f else .32f+rnd.nextFloat()*.38f;coral(x,477f,size,if(i%3==0)0x066389 else 0x118b95,t)}
  coral(10f,466f,1.75f,0xf56b7e,t);coral(932f,470f,1.17f,0xff8277,t);coral(302f,470f,.52f,0xf59164,t)
  grad(480f,655f,2500f,386f,0f,0x19889e,INK);box(480f,465f,2500f,8f,1f,0x78e6cc)
  repeat(145){val x=rnd.nextFloat()*1580-320;val y=474+rnd.nextFloat()*80;oval(x,y,3+rnd.nextFloat()*14,2+rnd.nextFloat()*4,if(it%2==0)0x43b8b2 else 0x046484,170)}
  for(i in -8..25){val x=i*46f;val y=550+sin(i*5f)*13;oval(x,y,55f,27f,0x083559);oval(x-4,y-12,33f,11f,0x115275);if(i%4==0)coral(x,554f,.65f,0x075473,t)}
  coral(869f,556f,.72f,0xff756d,t);coral(80f,562f,.87f,0x32c8ac,t)
 }
 fun jelly(x:Float,y:Float,s:Float){c.save();c.translate(x,y);c.scale(s,s);dot(0f,0f,34f,0xff82de,47)
  for(i in -2..2){val u=i*9f;path.rewind();path.moveTo(u,2f);path.cubicTo(u-11,11f,u+10,18f,u+sin(time*4+i)*5,23f+cos(i*3f+time)*4);c.drawPath(path,pen(if(i%2==0)0xff8ccb else 0xffc7e9,255,6f))}
  box(0f,-6f,55f,42f,21f,0x972f87);grad(0f,-8f,52f,39f,19f,0xffd0e4,0xff55ae);oval(-9f,-20f,7f,3f,WHITE,204)
  for(i in listOf(-1f,1f)){oval(11*i,-6f,3.3f,4.6f,0x471c60);dot(11*i-1,-8f,1.3f,WHITE);oval(17*i,0f,4f,2f,0xff4281)};c.drawArc(-4f,-5f,4f,2f,10f,160f,false,pen(0x641451,255,2f));c.restore()}
 fun orb(x:Float,y:Float,r:Float,k:Char){c.save();c.translate(x,y);c.scale(r/24,r/24);dot(0f,0f,25f,INK,205);dot(0f,0f,23f,0x44dfea);dot(0f,0f,22f,ICE,255,2f);dot(0f,0f,19f,0x187ba9)
  if(k=='S'){for(i in -1..1){val u=i*8.5f;val v=if(i==0)-8f else 5f;dot(u,v,8f,0x42efa5);dot(u-2,v-2,3f,0xeaffbe)}}else{val light=if(k=='P')0xffea74 else 0xd8a5ff;grad(0f,0f,34f,34f,17f,light,if(k=='P')0xff851c else 0x7539eb);if(k=='E')poly(WHITE,3f,-15f,-10f,2f,-1f,2f,-4f,14f,10f,-4f,2f,-4f)else{for(i in listOf(-6f,6f)){oval(i,1f,2.2f,3.3f,INK)};c.drawArc(-3f,2f,3f,7f,0f,180f,false,pen(INK,255,1.7f))}}
  oval(-10f,-13f,6f,3.5f,WHITE,240);dot(13f,12f,2.2f,WHITE);c.restore()}
 fun block(b:ReefBlock){val w=b.w;val h=b.h;val u=w/2;val v=h/2;c.save();c.translate(b.x,b.y);c.rotate(b.spin)
  when(b.kind){
   'J'->{box(0f,0f,w,h,19f,INK);grad(0f,0f,w-6,h-7,16f,0x457898,0x234360);box(0f,0f,w-14,h-21,12f,0x342c68);box(0f,0f,w-14,h-21,12f,0x70e8ff,232,2f);jelly(0f,sin(time*3)*3,1f);for(i in listOf(-1,1)){val y=i*36f;box(0f,y,w+5,13f,4f,INK);grad(0f,y,w+1,9f,3f,0xffdd71,0xe7842b);for(x in listOf(-31f,31f))dot(x,y,2.5f,INK)};dot(0f,-37f,7f,INK);dot(0f,-37f,4.5f,0xff4566)}
   'T'->{box(0f,0f,w,h,13f,INK);grad(0f,0f,w-6,h-6,12f,0xff8b46,0xcf2542);for(i in listOf(-24f,24f))box(0f,i,w,7f,2f,0xffdf79);text("!",0f,0f,29f)}
   else->{val glass=b.kind=='G';val wood=b.kind=='W';box(0f,0f,w,h,5f,if(wood)0x703922 else INK);grad(0f,0f,w-5,h-5,4f,if(glass)0x99fffe else if(wood)0xffca61 else 0x6599ac,if(glass)0x27bfe5 else if(wood)0xd26a27 else 0x234661);line(-u+6,-v+4,u-6,-v+4,2f,WHITE,161)
    if(glass){for(i in -1..1)line(-u+4,i*20f+9,u-4,i*20f-10,5f,WHITE,172)}else{if(h>w)c.rotate(90f);val a=max(u,v);val d=min(u,v);if(wood){line(-a+10,4f,a-18,4f,2f,0xaf582c,167);oval(9f,-2f,7f,2f,0xb76526)}else{box(0f,0f,2*a-23,2*d-15,3f,INK,139);for(i in -2..2)line(i*9f-3,4f,i*9f+3,-4f,3f,0xffb843)};for(i in listOf(-1,1)){dot(i*(a-8),0f,3.8f,INK);dot(i*(a-8),-1f,2f,ICE)}}}
  };c.restore()}
}
