package dk.reforged.arsenal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
/** Visible fictional platform. It never creates damage; its owner rod does that. */
public final class SatelliteEntity extends Entity {
    public static final double ROD_OFFSET=6.3;
    private static final EntityDataAccessor<Boolean> RELEASED=SynchedEntityData.defineId(SatelliteEntity.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> RELEASE_IN=SynchedEntityData.defineId(SatelliteEntity.class,EntityDataSerializers.INT);
    private int idle;private boolean leaving;
    private float previousClaw,visualClaw;private boolean releaseSeen;
    public SatelliteEntity(EntityType<? extends SatelliteEntity> type,Level level){super(type,level);noPhysics=true;}
    protected void defineSynchedData(SynchedEntityData.Builder b){b.define(RELEASED,false);b.define(RELEASE_IN,60);}
    public void releaseIn(int ticks){entityData.set(RELEASE_IN,Math.max(0,ticks));}
    public float clawOpening(){float p=released()?1:net.minecraft.util.Mth.clamp(1-entityData.get(RELEASE_IN)/10f,0,1);return p*p*(3-2*p);}
    public float clawOpening(float partial){return level().isClientSide?net.minecraft.util.Mth.lerp(partial,previousClaw,visualClaw):clawOpening();}
    @Override public net.minecraft.world.phys.AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(12);}
    public boolean released(){return entityData.get(RELEASED);}
    public void follow(Vec3 pos,int heading,boolean released){setPos(pos);setYRot(heading*90);entityData.set(RELEASED,released);idle=0;}
    public void depart(){leaving=true;entityData.set(RELEASED,true);idle=0;}
    public void tick(){super.tick();if(level().isClientSide){
        previousClaw=visualClaw;visualClaw=net.minecraft.util.Mth.approach(visualClaw,clawOpening(),.2f);
        // A brief cold-gas separation puff, local and bounded. No persistent smoke.
        if(released()&&!releaseSeen){
            releaseSeen=true;
            for(int i=0;i<8;i++){double a=i*Math.PI/4;level().addParticle(net.minecraft.core.particles.ParticleTypes.CLOUD,
                getX()+Math.cos(a)*.7,getY()-3.6,getZ()+Math.sin(a)*.7,Math.cos(a)*.06,-.025,Math.sin(a)*.06);}
        }
        return;
    }
        if(leaving)setPos(position().add(.5,.02,.2));
        if(++idle>(leaving?160:60))discard();
    }
    public boolean shouldRenderAtSqrDistance(double d){return d<1024*1024;}
    protected void addAdditionalSaveData(CompoundTag n){n.putInt("idle",idle);n.putBoolean("leaving",leaving);n.putBoolean("released",released());}
    protected void readAdditionalSaveData(CompoundTag n){idle=n.getInt("idle");leaving=n.getBoolean("leaving");entityData.set(RELEASED,n.getBoolean("released"));}
}
