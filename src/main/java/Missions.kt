package app.vivy.android.reef

// Layouts use horizontal centre and height above the seabed, in world units.
data class Mission(val name:String,val objective:String,val stock:String,val budget:Int,val stages:List<Layout.()->Unit>,val linked:Boolean=false)
private fun mission(name:String,goal:String,stock:String,par:Int,vararg stages:Layout.()->Unit)=
    Mission(name,goal,stock,par,stages.toList())

class Layout {
    val blocks=mutableListOf<ReefBlock>()
    val currents=mutableListOf<Float>()
    fun part(k:Char,x:Int,base:Int,w:Int,h:Int):ReefBlock =
        ReefBlock(k,x.toFloat(),FLOOR-base-h/2f,w.toFloat(),h.toFloat()).also{blocks.add(it)}
    fun cage(x:Int,base:Int=0,armor:Int=0)=part('J',x,base,76,86).apply{shield=armor}
    fun platform(x:Int,h:Int){part('M',x,0,98,h);cage(x,h)}
    fun tower(x:Int,h:Int,material:Char='W'){
        for(d in listOf(-54,54))part(material,x+d,0,26,h)
        part('W',x,h,146,22);cage(x,h+22)
    }
    fun wall(x:Int,h:Int){part('M',x,0,38,h)}
    fun tank(x:Int){part('T',x,0,43,72)}
    fun key(x:Int){part('K',x,0,53,73)}
    fun current(x:Int){currents.add(x.toFloat())}
    fun ring(x:Int,alt:Int){part('R',x,alt,56,56)}
    fun gate(x:Int,alt:Int){part('O',x,alt,56,56)}
}

val missions=listOf(
    mission("Coral","Pull back to aim, then release","PPPP",2,{
        part('M',759,0,178,52);part('W',759,52,198,24);cage(759,76)
    }),
    mission("Timber","Break the supports","PPPE",2,{
        tower(733,145);wall(850,65)
    }),
    mission("Crystal","Shoot through glass","PPES",2,{
        part('G',511,0,25,155);cage(628);tower(792,97,'G')
    }),
    mission("Twins","Free one to rescue both","PPPEE",3,{
        platform(488,118);wall(689,208);cage(828)
    },{
        tower(487,73);cage(626);platform(837,166)
    }).copy(linked=true),
    mission("Pipes","Ride the current over the wall","PPPES",3,{
        current(441);wall(584,189);platform(790,128)
    },{
        current(527);cage(380);wall(665,167);tower(817,133,'G')
    }),
    mission("Armor","Pulse through the armor","PPEES",3,{
        cage(637,armor=1);wall(732,98);cage(811)
    },{
        tower(472,111,'G');cage(779,armor=1)
    }),
    mission("Fuse","Start a chain reaction","PPPEES",4,{
        tank(456);tank(597);wall(661,133);cage(734);platform(865,127)
    },{
        cage(381);current(471);tank(565);tank(712);tower(834,107)
    }),
    mission("Vault","Break the gold lock first","PPEESS",4,{
        key(490);platform(645,97);cage(822)
    },{
        tower(439,82,'G');key(622);wall(696,106);platform(839,151)
    }),
    mission("Backup","Green rings split your shot","PPPEES",4,{
        ring(392,125);platform(591,143);cage(721);platform(854,77)
    },{
        ring(418,209);tower(634,160,'G');cage(634);cage(850)
    }),
    mission("Depths","Watch the downward current","PPPEESS",4,{
        current(-485);tower(687,78,'G');cage(845)
    },{
        current(405);current(-646);platform(559,111);cage(794)
    },{
        current(-544);tank(666);cage(779);platform(391,67)
    }),
    mission("Portal","Use the purple gate","PPPEESS",4,{
        gate(405,115);gate(751,178);wall(578,298);cage(853)
    },{
        gate(473,204);gate(722,86);wall(595,285);cage(367);tower(839,108,'G')
    },{
        gate(384,100);gate(735,150);wall(620,331);platform(504,128);tank(794);cage(873)
    }),
    mission("Heart","Break both layers","PPPEESS",5,{
        current(404);tower(571,125);tank(704);cage(832,armor=1)
    },{
        ring(357,128);platform(518,160);tank(685);tower(819,87,'G');cage(819)
    },{
        key(332);gate(450,170);gate(707,126);wall(582,313);cage(843,armor=2)
    })
)
val names=missions.map{it.name}
val loads=missions.map{it.stock}
