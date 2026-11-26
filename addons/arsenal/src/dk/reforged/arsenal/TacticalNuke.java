package dk.reforged.arsenal;
import java.util.OptionalInt;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import ua.zentix.incoming.strike.Loadout;
import ua.zentix.incoming.strike.WeaponType;

/** A named sub-kiloton loadout of Incoming's native ICBM, using its ammo and launch pipeline. */
public final class TacticalNuke {
    private TacticalNuke(){}
    public static boolean is(Loadout l){return l.weapon()==WeaponType.NUKE&&SubkilotonYield.fractional(l.nuke().yieldKt());}
    public static Loadout select(Loadout l,boolean tactical){
        int value=l.nuke().yieldKt();
        if(tactical&&!SubkilotonYield.fractional(value))value=-25;
        if(!tactical&&SubkilotonYield.fractional(value))value=1;
        return l.withWeapon(WeaponType.NUKE).withNuke(l.nuke().withYield(value));
    }
    public static OptionalInt parse(String text,int cap,boolean tactical){
        var value=SubkilotonYield.parse(text,cap);
        return value.isPresent()&&SubkilotonYield.fractional(value.getAsInt())==tactical?value:OptionalInt.empty();
    }
    public static Component name(Loadout l){return is(l)?Component.translatable("reforged_arsenal.tactical_nuke"):l.weapon().displayName();}
}
