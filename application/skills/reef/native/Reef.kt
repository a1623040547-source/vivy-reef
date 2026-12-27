package app.vivy.android.reef

import kotlin.math.*

const val FLOOR=462f
const val SX=172f
const val SY=330f
class ReefBlock(val kind:Char,var x:Float,var y:Float,val w:Float,val h:Float){
    var dead=false
    var vy=0f
    var spin=0f
    var drift=0f
    var shield=0
    val bottom get()=y+h/2
    val top get()=y-h/2
    val sensor get()=kind=='O'||kind=='R'
    fun touches(a:Float,b:Float,r:Float):Boolean {
        val u=max(0f,abs(a-x)-w/2)
        val v=max(0f,abs(b-y)-h/2)
        return u*u+v*v<=r*r
    }
}
class Pearl(var x:Float,var y:Float,var vx:Float,var vy:Float,val type:Char){
    var life=0
    var spent=false
    var warped=false
}

class Reef(val index:Int){
    val mission=missions[index]
    val route=mission.stages
    val par=mission.budget
    val blocks=mutableListOf<ReefBlock>()
    val shots=mutableListOf<Pearl>()
    val jets=mutableListOf<Float>()
    var used=0
    var age=0
    private var quiet=0
    var flying=false
    var result=0
    var total=0
    var effect:(Float,Float,Char)->Unit={_,_,_->}
    var ammo=mission.stock; private set
    var selected=ammo.first(); private set
    var wave=0
    var saved=0
    private var before=0
    var chain=false
    val left get()=blocks.count{!it.dead&&it.kind=='J'}
    val locked get()=blocks.any{!it.dead&&it.kind=='K'}
    val budget get()=par+if(chain)1 else 0
    val stars get()=if(result!=1)0 else (3-max(0,used-budget)).coerceAtLeast(1)
    init { buildWave() }
    private fun buildWave(){
        val layout=Layout().apply(route[wave])
        blocks.clear();blocks.addAll(layout.blocks)
        jets.clear();jets.addAll(layout.currents)
        total=left
    }
    fun select(k:Char):Boolean{
        if(flying||result!=0||k !in ammo)return false
        selected=k
        return true
    }
    fun shoot(dx:Float,dy:Float):Boolean{
        if(flying||result!=0||ammo.isEmpty()||dx<8)return false
        before=left
        shots.add(launch(dx,dy))
        ammo=ammo.replaceFirst(selected.toString(),"")
        if(selected !in ammo&&ammo.isNotEmpty())selected=ammo.first()
        used++;age=0;quiet=0;flying=true
        return true
    }
    fun launch(dx:Float,dy:Float):Pearl {
        val m=8.6f*min(1f,106f/hypot(dx,dy))
        return Pearl(SX,SY,m*dx,m*dy,selected)
    }
    // Prediction calls this same integrator without emitting effects.
    fun move(p:Pearl){
        p.life++
        val jet=jets.firstOrNull{abs(abs(it)-p.x)<50&&p.y>110}
        val acceleration=when{jet==null->965f;jet<0->2630f;else->-920f}
        p.vy+=acceleration/120;p.y+=p.vy/120;p.x+=p.vx/120
        if(!p.warped){
            val entrance=blocks.firstOrNull{it.kind=='O'}?:return
            if(hypot(p.x-entrance.x,p.y-entrance.y)<39){
                val exit=blocks.last{it.kind=='O'}
                p.x=exit.x;p.y=exit.y;p.warped=true
            }
        }
    }
    fun skill(){
        val p=shots.firstOrNull()?:return
        if(p.spent)return
        when(p.type){
            'E'->{shots.clear();blast(p.x,p.y,159f,true)}
            'S'->{p.spent=true;split(p,shots)}
        }
    }
    private fun split(p:Pearl,target:MutableList<Pearl>){
        for(i in listOf(-1,1))target.add(Pearl(p.x,p.y,p.vx,p.vy+i*266,'P').also{it.warped=p.warped})
        effect(p.x,p.y,'S')
    }
    private fun blast(x:Float,y:Float,r:Float,pulse:Boolean){
        if(pulse)effect(x,y,'E')
        for(b in blocks)if(!b.dead&&!b.sensor&&b.touches(x,y,r))strike(b,pulse)
    }
    private fun strike(b:ReefBlock,pulse:Boolean=false){
        if(b.dead||b.sensor||b.kind=='M')return
        if(b.kind=='J'){
            if(locked){effect(b.x,b.y,'M');return}
            if(b.shield>0){
                b.shield=max(0,b.shield-if(pulse)2 else 1)
                effect(b.x,b.y,'A')
                if(!pulse||b.shield>0)return
            }
        }
        b.dead=true;effect(b.x,b.y,b.kind)
        if(b.kind=='T')blast(b.x,b.y,145f,false)
        if(b.kind=='J'&&mission.linked){
            val pair=blocks.filter{it.kind=='J'}
            if(b===pair.first()||b===pair.last())strike(if(b===pair.first())pair.last() else pair.first())
        }
    }
    private val children=mutableListOf<Pearl>()
    private fun advanceShots(){
        children.clear()
        val iter=shots.iterator()
        while(iter.hasNext()){
            val p=iter.next();val warped=p.warped
            move(p)
            if(!warped&&p.warped)effect(p.x,p.y,'O')
            if(p.x>990||p.x<0||p.y>FLOOR-14||p.life>360){
                if(p.y>FLOOR-14)effect(p.x,FLOOR,'F')
                iter.remove();continue
            }
            val ring=blocks.firstOrNull{it.kind=='R'&&!it.dead&&hypot(p.x-it.x,p.y-it.y)<39}
            if(ring!=null){ring.dead=true;split(p,children)}
            val b=blocks.firstOrNull{!it.dead&&!it.sensor&&it.touches(p.x,p.y,17f)}?:continue
            if(b.kind=='M'){
                effect(p.x,p.y,'M')
                if(p.spent||p.vy<0||p.y>b.top-7){iter.remove();continue}
                p.spent=true;p.vy=-abs(p.vy)*.57f;p.vx*=.78f;p.y=b.top-18
                continue
            }
            strike(b)
            if(b.dead&&b.kind in "GJK"){p.vx*=.83f;p.vy*=.83f}else iter.remove()
        }
        shots.addAll(children)
    }
    private fun settle():Boolean{
        var moving=false
        for(b in blocks){
            if(b.dead||b.sensor||b.kind=='M')continue
            var rest=FLOOR;var support:ReefBlock?=null;var lo=999f;var hi=-999f
            for(c in blocks){
                if(c===b||c.dead||c.sensor||c.top<b.bottom-.2f||abs(c.x-b.x)>=(c.w+b.w)/2-.1f)continue
                if(c.top<rest){rest=c.top;support=c}
                if(c.top<=b.bottom+.2f){lo=min(lo,c.x-c.w/2);hi=max(hi,c.x+c.w/2)}
            }
            if(b.w>100&&hi>lo&&(b.x<lo||b.x>hi)&&b.drift==0f)b.drift=if(b.x<lo)-205f else 205f
            if(b.drift!=0f){
                b.x+=b.drift/120;b.spin+=b.drift/100;moving=true
                for(c in blocks)if(!c.dead&&c.kind=='J'&&abs(c.x-b.x)<102&&abs(c.y-b.y)<77)strike(c)
                if(abs(b.spin)>59)strike(b)
            }
            if(b.bottom<rest-.05f){b.vy+=8f;b.y=min(rest-b.h/2,b.y+b.vy/120);moving=true}
            if(b.bottom>=rest-.05f){if(b.vy>168){support?.let{strike(it)};strike(b)};b.vy=0f}
        }
        return moving
    }
    fun tick(){
        if(!flying)return
        age++;advanceShots()
        quiet=if(!settle()&&shots.isEmpty())quiet+1 else 0
        if(quiet<40&&age<600)return
        shots.clear();flying=false
        if(before-left>=2)chain=true
        saved+=before-left
        when{
            left==0&&wave==route.lastIndex->result=1
            ammo.isEmpty()->result=-1
            left==0->{wave++;buildWave();effect(480f,181f,'N')}
        }
    }
}
