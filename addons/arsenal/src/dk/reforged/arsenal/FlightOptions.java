package dk.reforged.arsenal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

/** Immutable, bounded game tuning; captured per launch and persisted with the missile. */
public record FlightOptions(boolean enabled,int power,int speed,int seconds,int delay,int profile,int direction,int bunkerDepth) {
    public FlightOptions(boolean enabled,int power,int speed,int seconds,int delay,int profile,int direction){this(enabled,power,speed,seconds,delay,profile,direction,0);}
    public static final int MAX_DEPTH=48;
    public static final FlightOptions DEFAULT=new FlightOptions(false,100,100,0,0,0,0);
    public FlightOptions {
        // Keep the legacy field in packets/NBT, but missile type now fixes its warhead.
        power=100;speed=bound(speed,25,300);seconds=seconds==0?0:bound(seconds,5,180);
        delay=bound(delay,0,60);profile=bound(profile,0,2);direction=bound(direction,0,4);bunkerDepth=bound(bunkerDepth,0,MAX_DEPTH);
    }
    private static int bound(int n,int min,int max){return Math.max(min,Math.min(max,n));}
    public FlightOptions enable(boolean b){return new FlightOptions(b,power,speed,seconds,delay,profile,direction,bunkerDepth);}
    public FlightOptions value(int field,int v){return new FlightOptions(enabled,field==0?v:power,field==1?v:speed,field==2?v:seconds,field==3?v:delay,field==4?v:profile,field==5?v:direction,field==6?v:bunkerDepth);}
    public void write(FriendlyByteBuf b){b.writeBoolean(enabled);b.writeVarInt(power);b.writeVarInt(speed);b.writeVarInt(seconds);b.writeVarInt(delay);b.writeVarInt(profile);b.writeVarInt(direction);b.writeVarInt(bunkerDepth);}
    public static FlightOptions read(FriendlyByteBuf b){return new FlightOptions(b.readBoolean(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt());}
    public CompoundTag save(){CompoundTag t=new CompoundTag();t.putBoolean("enabled",enabled);t.putInt("power",power);t.putInt("speed",speed);t.putInt("seconds",seconds);t.putInt("delay",delay);t.putInt("profile",profile);t.putInt("direction",direction);t.putInt("bunkerDepth",bunkerDepth);return t;}
    public static FlightOptions load(CompoundTag t){return !t.contains("power")?DEFAULT:new FlightOptions(t.getBoolean("enabled"),t.getInt("power"),t.getInt("speed"),t.getInt("seconds"),t.getInt("delay"),t.getInt("profile"),t.getInt("direction"),t.getInt("bunkerDepth"));}
    public static final ThreadLocal<FlightOptions> CONTEXT=ThreadLocal.withInitial(()->DEFAULT);
}
