package dk.reforged.arsenal.client;

import java.util.List;
import ua.zentix.incoming.client.ClientWeaponSpec;
import ua.zentix.incoming.client.render.WeaponModels;

/** Original models, including coarse meshes, driven by Incoming's native pose. */
public final class FieldModels {
    private static final String[] NAMES={"HEAVY","BUNKER","CLUSTER","SIEGE","AIRBURST","INCENDIARY","ODIN","HYDROGEN","CHARGE"};
    private static final double[] LENGTH={6.38,7.33,4.32,7.78,5.2,5.5,8.4,7.78};
    private static final double[] AREA={4.3,2.4,3.4,6.3,3.8,3.2,1.6,6.3};
    private static final double[] EXHAUST_Z={-3.23,-3.51,-2.30,-3.89,-2.55,-2.75,-4.1,-3.89};
    private static final int[] COLORS={0x596140,0x717B7B,0x707950,0x596140,0x3fa8a0,0xcb8039,0xb3b7b6,0xd2c7aa};
    private static final WeaponModels.Look[] LOOKS=createLooks();
    private FieldModels() {}
    private static WeaponModels.Look[] createLooks(){
        WeaponModels.Look[] result=new WeaponModels.Look[NAMES.length];
        for(int i=0;i<NAMES.length;i++){
            WeaponModels.Mesh mesh=WeaponModels.Mesh.valueOf("REFORGED_"+NAMES[i]);
            final int index=i;result[i]=(flight,pose,parts)->{if(index!=6||flight.phase==ua.zentix.incoming.entity.FlightPhase.TERMINAL)parts.part(mesh,pose,flight.coarse);};
        }
        return result;
    }
    public static WeaponModels.Look model(int index){return LOOKS[index];}
    public static WeaponModels.Look charge(){return LOOKS[8];}
    public static ClientWeaponSpec spec(int index){
        var base=ClientWeaponSpec.MISSILE;var airframe=base.airframe();var far=airframe.far();
        if(index==6){var stage=ClientWeaponSpec.Stage.NONE;var f=new ClientWeaponSpec.FarLook(LENGTH[index],AREA[index],COLORS[index],stage,stage,stage,stage);var own=new ClientWeaponSpec.ClientAirframe(model(index),List.of(),List.of(new ClientWeaponSpec.At(0,0,0)),null,0,f);return new ClientWeaponSpec(own,null,ClientWeaponSpec.BoosterVoice.NONE,ClientWeaponSpec.LaunchCue.NONE,false,null,base.explosive(),base.ceilingLufs());}
        var newFar=new ClientWeaponSpec.FarLook(LENGTH[index],AREA[index],COLORS[index],far.ignition(),far.boost(),far.cruise(),far.terminal());
        var exhaust=new ClientWeaponSpec.At(0,0,EXHAUST_Z[index]);
        var own=new ClientWeaponSpec.ClientAirframe(model(index),airframe.layers(),List.of(exhaust),exhaust,airframe.boosterSmoke(),newFar);
        // A single-piece model: suppress a detached stock cruise-booster model.
        // Flight phases, propulsion sounds and particle engines stay native.
        return new ClientWeaponSpec(own,null,base.booster(),base.launch(),false,null,base.explosive(),base.ceilingLufs());
    }
}
