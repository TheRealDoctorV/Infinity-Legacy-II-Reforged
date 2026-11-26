package dk.reforged.arsenal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
/** Fictional game sequence durations, not an orbital physics simulation. */
public record OrbitalOptions(int positioning,int releaseDelay,int fallTime,int heading){
    public static final OrbitalOptions DEFAULT=new OrbitalOptions(12,3,8,0);
    public static final ThreadLocal<OrbitalOptions> CONTEXT=ThreadLocal.withInitial(()->DEFAULT);
    public OrbitalOptions{positioning=Math.clamp(positioning,3,60);releaseDelay=Math.clamp(releaseDelay,0,30);fallTime=Math.clamp(fallTime,2,30);heading=Math.clamp(heading,0,3);}
    public OrbitalOptions value(int field,int value){return new OrbitalOptions(field==0?value:positioning,field==1?value:releaseDelay,field==2?value:fallTime,field==3?value:heading);}
    public int totalTicks(){return (positioning+releaseDelay+fallTime)*20;}
    public void write(FriendlyByteBuf b){b.writeVarInt(positioning);b.writeVarInt(releaseDelay);b.writeVarInt(fallTime);b.writeVarInt(heading);}
    public static OrbitalOptions read(FriendlyByteBuf b){return new OrbitalOptions(b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt());}
    public CompoundTag save(){var n=new CompoundTag();n.putInt("positioning",positioning);n.putInt("release",releaseDelay);n.putInt("fall",fallTime);n.putInt("heading",heading);return n;}
    public static OrbitalOptions load(CompoundTag n){return n.contains("positioning")?new OrbitalOptions(n.getInt("positioning"),n.getInt("release"),n.getInt("fall"),n.getInt("heading")):DEFAULT;}
}
