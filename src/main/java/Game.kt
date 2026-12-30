package app.vivy.android.reef
import android.graphics.Canvas
import kotlin.math.*

class Puff(val x:Float,val y:Float,val kind:Char,var t:Float=0f)
class Game(val scores:IntArray=IntArray(12),val save:(Int,Int,Int)->Unit={_,_,_->},val sound:(Char)->Unit={}){
 val art=Ocean();var n=scores.indexOfFirst{it==0}.let{if(it<0)11 else it};var r=Reef(n);var mode="play";var muted=false
 var clock=0f;var stamp=0f;var lag=0f;var zoom=1f;var pan=0f;var py=0f;var scale=1f;var ox=0f;var oy=0f;var dx=0f;var dy=0f;var aiming=false;var scrolling=false;var startX=0f;var startY=0f;var shake=0f;var buttons=mutableListOf<Triple<Float,Float,String>>();var pressed="";var page=n/4
 val puffs=mutableListOf<Puff>()
 init{reset(n)}
 var music=true;var tactile=true;var pulse:(Char)->Unit={};var waveAt=-5f
 fun beep(k:Char){if(!muted)sound(k);if(tactile)pulse(k)}
 fun reset(i:Int){n=i;page=n/4;r=Reef(i);puffs.clear();mode="play";aiming=false;scrolling=false;zoom=1f;pan=0f;py=0f;stamp=clock;lag=0f;waveAt=-5f;r.effect={x,y,k->if(k=='N'){waveAt=clock;puffs.clear()}else{puffs.add(Puff(x,y,k));shake=max(shake,when(k){'E','T'->10f;'F','O'->0f;else->4f})};beep(k)}}
 fun pause(){if(mode=="play"){mode="pause";aiming=false;scrolling=false;pressed=""}}
 fun back(){when(mode){"play"->pause();"pause"->mode="play";"map"->mode="home";else->mode="map"}}
 private var awardBeat=0
 fun step(dt:Float){
  if(mode=="pause")return
  clock+=dt
  if(mode=="end"&&r.result==1){
   while(awardBeat<=r.stars&&clock-stamp>=(awardBeat+1)*Cues.STEP){
    beep(if(awardBeat<r.stars)'1'+awardBeat else '!');awardBeat++
   }
  }
  if(mode!="play")return
  shake=max(0f,shake-dt*24);puffs.forEach{it.t+=dt};puffs.removeAll{it.t>1.1f}
  if(!r.flying)return
  lag+=dt*120;while(lag>=1){r.tick();lag--}
  if(zoom>1f){val p=r.shots.firstOrNull();pan+=((480-(p?.x?:SX))*zoom-pan)*min(1f,dt*8);py+=((270-(p?.y?:SY))*zoom-py)*min(1f,dt*8);clamp()}
  if(!r.flying){zoom=1f;pan=0f;py=0f}
  if(r.result!=0){stamp=clock;mode="end";if(r.result>0){scores[n]=max(scores[n],r.stars);save(n,scores[n],r.used);awardBeat=0;beep('V')}else beep('-')}
 }
 fun clamp(){pan=pan.coerceIn(-480*(zoom-1),480*(zoom-1));py=py.coerceIn(-270*(zoom-1),270*(zoom-1))}
 fun pinch(f:Float){if(mode=="play"&&!r.flying){aiming=false;scrolling=false;zoom=(zoom*f).coerceIn(1f,2f);clamp()}}
 fun action(id:String){when(id){"music"->{music=!music;save(-2,if(music)1 else 0,0)};"vibrate"->{tactile=!tactile;save(-3,if(tactile)1 else 0,0)};"P","S","E"->r.select(id.first());"pause"->pause();"play"->mode="play";"redo"->reset(n);"map"->{page=n/4;mode="map"};"home"->mode="home";"next"->if(n<11)reset(n+1)else mode="map";"sound"->{muted=!muted;save(-1,if(muted)1 else 0,0)};"left"->page=max(0,page-1);"right"->page=min(2,page+1);"start"->reset(scores.indexOfFirst{it==0}.let{if(it<0)0 else it});else->id.toIntOrNull()?.let{reset(it)}};beep('B')}
 var charged=false
 fun touch(a:Int,xx:Float,yy:Float){val x=(xx-ox)/scale;val y=(yy-oy)/scale
  val btn=buttons.lastOrNull{hypot(it.first-x,it.second-y)<39f}?.third?:""
  if(a==3){aiming=false;scrolling=false;pressed="";return}
  if(a==0){pressed=btn;if(btn!=""||mode!="play")return
   if(r.flying){r.skill();return}
   charged=false;startX=x;startY=y;aiming=hypot((x-480-pan)/zoom+480-SX,(y-270-py)/zoom+270-SY)<68;scrolling=!aiming;dx=0f;dy=0f
  }else if(a==2&&mode=="play"){
   if(aiming){dx=max(0f,(startX-x)/zoom);dy=(startY-y)/zoom;val f=max(1f,hypot(dx,dy)/106);if(f>1&&!charged)beep('L');charged=f>1;dx/=f;dy/=f}
   if(scrolling){pan+=x-startX;py+=y-startY;startX=x;startY=y;clamp()}
  }else if(a==1){if(pressed!=""&&pressed==btn)action(btn)else if(aiming&&mode=="play"&&r.shoot(dx,dy))beep(when(r.shots.first().type){'S'->'D';'E'->'Q';else->'P'});pressed="";aiming=false;scrolling=false}
 }
 fun button(x:Float,y:Float,id:String,big:Boolean=false)=with(art){buttons.add(Triple(x,y,id));c.save();c.translate(x,y);val z=(if(pressed==id).91f else 1f)*(if(big)1.45f else 1f);c.scale(z,z)
  dot(0f,3f,30f,INK,201);dot(0f,0f,29f,INK);dot(0f,0f,26f,if(big)0xfff6b2 else 0x99faff);grad(0f,0f,47f,47f,24f,if(big)0xffcd40 else 0x219fbd,if(big)0xf57618 else 0x065080)
  val k=WHITE
  when(id){"play","next","start"->poly(k,-7f,-13f,14f,0f,-7f,13f)
   "pause"->{box(-6f,0f,7f,23f,2f,k);box(6f,0f,7f,23f,2f,k)}
   "map"->for(i in listOf(-6f,6f))for(j in listOf(-6f,6f))box(i,j,9f,9f,2f,k)
   "redo"->{c.drawArc(-11f,-11f,11f,11f,-88f,305f,false,pen(k,255,4f));poly(k,-16f,-15f,-16f,0f,-2f,-3f)}
   "music"->{line(-5f,8f,-5f,-9f,3f,k);line(-5f,-9f,11f,-12f,5f,k);line(11f,-12f,11f,5f,3f,k);oval(-9f,8f,6f,4f,k);oval(7f,6f,6f,4f,k);if(!music)line(-14f,-15f,14f,15f,4f,0xff7148)}
   "vibrate"->{box(0f,0f,14f,24f,3f,k,255,3f);for(i in listOf(-1f,1f)){line(i*12,-7f,i*12,7f,2f,k);line(i*16,-4f,i*16,4f,2f,k)};if(!tactile)line(-14f,-15f,14f,15f,4f,0xff7148)}
   "sound"->{poly(k,-14f,-5f,-8f,-5f,0f,-12f,0f,12f,-8f,5f,-14f,5f);if(muted){line(5f,-5f,14f,5f,3f,k);line(5f,5f,14f,-5f,3f,k)}else for(i in listOf(8f,14f))c.drawArc(-i,-i,i,i,-43f,86f,false,pen(k,255,3f))}
   "home"->{poly(k,-15f,-1f,0f,-14f,15f,-1f);box(0f,4f,20f,14f,2f,k);box(0f,8f,6f,9f,1f,INK)}
   else->{val d=if(id=="left")-1f else 1f;line(-d*5,-11f,6*d,0f,5f,k);line(-d*5,11f,6*d,0f,5f,k)}
  };c.restore()}
 fun world()=with(art){c.save();c.translate(480+pan+shake*sin(clock*95),270+py);c.scale(zoom,zoom);c.translate(-480f,-270f)
  stage(r)
  oval(SX,462f,76f,9f,INK,106);box(SX,414f,43f,90f,14f,INK);grad(SX,410f,34f,79f,10f,0x29cdb5,0x12628e)
  for(i in listOf(-1f,1f)){val x=SX+i*34;line(SX,394f,x,331f,26f,INK);line(SX,394f,x,331f,17f,0xef8022);line(SX-2,391f,x-2,331f,6f,0xffcd5d);dot(x,330f,16f,INK);dot(x,330f,12f,SUN);dot(x,330f,7f,0x137287)}
  box(SX,447f,102f,30f,12f,INK);grad(SX,445f,96f,21f,9f,0xffda6b,0xf48024);for(i in -2..2)dot(SX+i*17,445f,4f,INK)
  dot(SX,397f,23f,INK);dot(SX,397f,18f,0x047386);star(SX,397f,14f)
  if(!r.flying&&r.result==0){val x=SX-if(aiming)dx else 0f;val y=SY-if(aiming)dy else 0f;for(i in listOf(-1f,1f))line(SX+i*33,SY,x,y,7f,INK)
   if(aiming&&dx>=8){val p=r.launch(dx,dy);for(i in 1..220){r.move(p);if(p.y>FLOOR-14||p.x>974||r.blocks.any{!it.dead&&!it.sensor&&it.touches(p.x,p.y,17f)}){dot(p.x,p.y,12f,WHITE,184,2f);break};if(i%4==0)dot(p.x,p.y,4f,WHITE,254-i)}}
   orb(x,y,27f,r.selected);if(!aiming&&n==0&&r.used==0){val f=(clock*.77f)%1;val u=SX-18-74*f;val v=SY+13+24*f;line(u+19,v+22,u,v,12f,INK,154);line(u+19,v+22,u,v,8f,WHITE,201);dot(u+19,v+22,10f,WHITE,218);dot(u,v,14f,WHITE,180,2f)}
  }
  for(p in r.shots){for(i in 1..5)dot(p.x-p.vx*i*.014f,p.y-p.vy*i*.014f,8f-i,ICE,165-i*26);orb(p.x,p.y,18f,p.type)}
  for(f in puffs){val t=f.t;if(f.kind=='J')jelly(f.x+sin(t*9)*12,f.y-t*243,1.1f);if(t<.52f){dot(f.x,f.y,10+t*(if(f.kind=='E')315 else 99),ICE,(222-t*400).toInt(),5f);for(i in 1..11){val x=f.x+sin(i*4f)*t*154;val y=f.y+cos(i*4f)*t*144+t*t*151;dot(x,y,6-t*10,if(f.kind=='W'||f.kind=='T')SUN else ICE)}}}
  c.restore()}
 fun inventory()=with(art){
  val kinds=loads[n].toSet()
  for((i,k) in kinds.withIndex()){
   val x=58f+i*82;val y=135f;val count=r.ammo.count{it==k};val chosen=r.selected==k&&count>0
   if(!r.flying&&count>0)buttons.add(Triple(x,y,k.toString()))
   dot(x,y,34f,INK,204);if(chosen)dot(x,y,32f,SUN,255,4f)
   orb(x,y,if(chosen)25f else 21f,k);if(count==0)dot(x,y,33f,INK,171)
   dot(x+22,y+20,14f,INK);text(count.toString(),x+22,y+20,18f,if(chosen)SUN else WHITE)
  }
  box(480f,98f,212f,34f,17f,INK,185);text("Wave ${r.wave+1}/${r.route.size}",436f,98f,17f);star(496f,98f,10f);text("${r.used}/${r.par+if(r.chain)1 else 0}",539f,98f,17f,if(r.chain)SUN else ICE)
  if(!aiming&&!r.flying&&clock-max(stamp,waveAt)<3.5f)text(r.mission.objective,480f,136f,19f,WHITE,5f)
  if(clock-waveAt<1.1f)text("Wave ${r.wave+1}",480f,182f,32f,WHITE,6f)
 }
 fun mapScreen()=with(art){button(61f,58f,"home");button(898f,58f,"sound");text(listOf("Coral Bay","Tide Factory","Deep Core")[page],480f,87f,39f,WHITE,8f);text("Chapter ${page+1}",480f,39f,18f,ICE,4f)
  if(page>0)button(68f,276f,"left");if(page<2)button(892f,276f,"right")
  repeat(57){val x=190+it*10f;dot(x,270+cos(it*PI.toFloat()/19)*40,4f,WHITE,185)}
  repeat(4){val i=page*4+it;val x=190+it*190f;val y=270+if(it%2==0)40f else -40f;val open=i==0||scores[i-1]>0;dot(x,y+5,51f,INK);dot(x,y,49f,if(open)ICE else 0x537395);grad(x,y,89f,89f,45f,if(open)0x2ddace else 0x306485,0x0b4373)
   if(open){buttons.add(Triple(x,y,i.toString()));text("${i+1}",x,y,37f,WHITE,4f)}else{dot(x,y-7,10f,ICE,190,5f);box(x,y+8,31f,23f,4f,ICE)};if(open)for(j in -1..1)star(x+j*29,y+46-abs(j)*6,14f,scores[i]>j+1);text(names[i],x,y+82,20f,WHITE,4f)}
  star(445f,479f,16f);text("${scores.sum()} / 36",503f,479f,21f,WHITE,4f)}
 fun draw(canvas:Canvas,w:Int,h:Int)=with(art){c=canvas;time=clock;buttons.clear();scale=min(w/960f,h/540f);ox=(w-960*scale)/2;oy=(h-540*scale)/2;c.save();c.translate(ox,oy);c.scale(scale,scale);c.drawColor(color(INK));scene(if(mode=="map")page else n/4,time)
  when(mode){"map"->mapScreen();"home"->{jelly(480f,133f+sin(clock*3)*9,2.1f);text("Reef",480f,234f,68f,SUN,16f);text("Reef",480f,228f,68f,WHITE,6f);button(480f,360f,"start",true);button(357f,360f,"map");button(603f,360f,"sound");button(681f,360f,"music");button(759f,360f,"vibrate")}
   else->{world();if(mode=="play"){button(53f,51f,"pause");button(126f,51f,"redo");box(480f,50f,208f,48f,24f,INK,191);text("${(n+1).toString().padStart(2,'0')}   ${names[n]}",480f,50f,23f);box(851f,50f,136f,49f,24f,INK,193);jelly(813f,51f,.69f);text("${r.total-r.left} / ${r.total}",869f,51f,23f)
    inventory();val p=r.shots.firstOrNull();if(p!=null&&!p.spent&&p.type!='P'){orb(169f,220f,39f+sin(clock*12)*3,p.type);text(if(p.type=='E')"Pulse" else "Split",169f,276f,21f,WHITE,5f)}
   }else{box(480f,270f,2400f,1400f,0f,0x001730,151);val pause=mode=="pause";val won=r.result==1;val dt=clock-stamp
    box(480f,268f,430f,310f,47f,INK);box(480f,264f,424f,302f,44f,ICE);grad(480f,264f,416f,294f,42f,0x1389a0,0x083866)
    text(if(pause)"Paused" else if(won)if(n==11)"All clear!" else "Rescued!" else "Out of bubbles",480f,165f,34f,WHITE,5f)
    if(won)awards(r.stars,dt)else jelly(480f,232f,1.31f)
    text(if(pause)"3 stars ≤ ${r.par} shots · Chain +1" else "Saved ${r.saved}    Shots ${r.used}${if(r.chain)"    Chain +1" else ""}",480f,296f,20f,ICE)
    if(pause){button(400f,235f,"music");button(560f,235f,"vibrate")};button(354f,358f,"map");button(480f,358f,if(pause)"play" else if(won)"next" else "redo",true);button(606f,358f,if(won)"redo" else "sound")
   }}
  };c.restore()}
}
