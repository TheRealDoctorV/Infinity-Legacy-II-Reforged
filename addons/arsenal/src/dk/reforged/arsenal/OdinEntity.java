package dk.reforged.arsenal;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.syncher.*;
import net.neoforged.neoforge.network.PacketDistributor;
import ua.zentix.incoming.target.Target;
import ua.zentix.incoming.guidance.Route;
import ua.zentix.incoming.guidance.FlightController;
import ua.zentix.incoming.entity.FlightPhase;
/** Game-scale orbital sequence. The fixed warhead never derives damage from timing. */
public final class OdinEntity extends MissileEntity {
    private static final EntityDataAccessor<Integer> CAMERA_RELEASE=SynchedEntityData.defineId(OdinEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CAMERA_HEADING=SynchedEntityData.defineId(OdinEntity.class,EntityDataSerializers.INT);
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(CAMERA_RELEASE,-1);b.define(CAMERA_HEADING,0);}
    public int ticksUntilRelease(){return entityData.get(CAMERA_RELEASE);}
    public int cameraHeading(){return entityData.get(CAMERA_HEADING);}
    private OrbitalOptions options=OrbitalOptions.DEFAULT;
    private Vec3 orbitStart=Vec3.ZERO,releasePoint=Vec3.ZERO,lockedAim=Vec3.ZERO;
    private int elapsed,missionPhase,lastSent=-1;private UUID satellite;private boolean completed;
    public OdinEntity(EntityType<? extends MissileEntity> type,Level level){super(type,level,6,false);}
    public int orbitalPhase(){return missionPhase;}
    public OrbitalOptions orbitalOptions(){return options;}
    public void launch(Vec3 ignored,Target target,Vec3 aim,UUID owner){
        options=OrbitalOptions.CONTEXT.get();lockedAim=aim;
        double sky=Math.max(level().getMaxBuildHeight()+64,aim.y+180);
        releasePoint=new Vec3(aim.x,sky,aim.z);
        Vec3 side=switch(options.heading()){case 1->new Vec3(100,0,0);case 2->new Vec3(0,0,100);case 3->new Vec3(-100,0,0);default->new Vec3(0,0,-100);};
        orbitStart=releasePoint.add(side);
        var prior=FlightOptions.CONTEXT.get();try{FlightOptions.CONTEXT.set(FlightOptions.DEFAULT);super.launch(orbitStart,new Target.Point(aim),aim,owner);}finally{FlightOptions.CONTEXT.set(prior);}
        setPos(orbitStart);flight.set(0,90);speed=0;elapsed=0;missionPhase=0;completed=false;setPhase(FlightPhase.READY);
    }
    public void setRoute(Route ignored){super.setRoute(new Route(List.of(),position()));}
    public int etaTicks(){return Math.max(20,options.totalTicks()-elapsed);}
    protected void serverTick(ServerLevel level){
        if(isNuclear())setNuclear(null);
        int positioned=options.positioning()*20,released=positioned+options.releaseDelay()*20;
        entityData.set(CAMERA_RELEASE,Math.max(0,released-elapsed));entityData.set(CAMERA_HEADING,options.heading());
        int nextPhase=elapsed<positioned?0:elapsed<released?1:2;missionPhase=nextPhase;
        if(nextPhase<2){
            double t=Math.min(1,elapsed/(double)positioned),ease=t*t*(3-2*t);
            Vec3 next=orbitStart.lerp(releasePoint,ease);speed=position().distanceTo(next);flight.set(0,90);moveAlong(level,next,new Vec3(0,-1,0));setPhase(FlightPhase.READY);
        }else{
            setPhase(FlightPhase.TERMINAL);
            double t=Math.min(1,(elapsed-released+1)/(options.fallTime()*20.0));
            Vec3 next=releasePoint.lerp(lockedAim,t*t);
            float[] angles=FlightController.anglesTo(position(),next);flight.set(angles[0],angles[1]);speed=Math.max(.01,position().distanceTo(next));
            Vec3 before=position();super.advance(level,lockedAim,0);
            if(!isRemoved()&&position().distanceToSqr(before)<1e-10)return;
        }
        if(!isRemoved()){
            syncSatellite(level);
            if(elapsed%20==0||lastSent!=nextPhase){status(level,nextPhase,nextPhase==0?positioned-elapsed:nextPhase==1?released-elapsed:options.totalTicks()-elapsed);lastSent=nextPhase;}
            elapsed++;
        }
    }
    private void syncSatellite(ServerLevel level){
        if(isVirtual())return;
        var existing=satellite==null?null:level.getEntity(satellite);
        if(!(existing instanceof SatelliteEntity)&&missionPhase<2){
            var s=Arsenal.SATELLITE.get().create(level);s.follow(position().add(0,SatelliteEntity.ROD_OFFSET,0),options.heading(),false);
            if(level.addFreshEntity(s)){satellite=s.getUUID();existing=s;}
        }
        if(existing instanceof SatelliteEntity s){if(missionPhase<2){s.follow(position().add(0,SatelliteEntity.ROD_OFFSET,0),options.heading(),false);s.releaseIn(options.positioning()*20+options.releaseDelay()*20-elapsed);}else if(!s.released())s.depart();}
    }
    private void status(ServerLevel level,int phase,int ticks){
        var p=ownerId()==null?null:level.getServer().getPlayerList().getPlayer(ownerId());
        if(p!=null){
            var sat=satellite==null?null:level.getEntity(satellite);
            boolean present=sat instanceof SatelliteEntity&&!sat.isRemoved();
            PacketDistributor.sendToPlayer(p,new OrbitalStatus(getUUID(),phase,Math.max(0,ticks),Math.max(0,options.totalTicks()-elapsed),
                lockedAim,present?Optional.of(sat.getUUID()):Optional.empty(),present?sat.position():Vec3.ZERO));
        }
    }
    protected void impact(ServerLevel level,Vec3 point,Entity hit){
        if(completed||isRemoved())return;
        completed=true;lockedAim=point;status(level,3,0);discard();
        OdinImpact.queue(level,point,this,ownerId());
    }
    public void remove(RemovalReason reason){
        if(!level().isClientSide&&reason.shouldDestroy()&&level() instanceof ServerLevel s){
            // Native park() copies the mission before discarding this incarnation.
            boolean handedOver=ua.zentix.incoming.strike.VirtualFlights.get(s).flights().stream().anyMatch(p->p!=this&&!p.isRemoved()&&p.getUUID().equals(getUUID()));
            if(handedOver){super.remove(reason);return;}
            if(!completed)status(s,4,0);var e=satellite==null?null:s.getEntity(satellite);if(e instanceof SatelliteEntity sat){if(completed)sat.depart();else sat.discard();}
        }super.remove(reason);
    }
    public void tick(){super.tick();if(level().isClientSide&&flightPhase()==FlightPhase.TERMINAL&&tickCount%2==0)level().addParticle(ParticleTypes.END_ROD,getX(),getY()+3,getZ(),0,.03,0);}
    protected void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.put("odin_options",options.save());n.putInt("odin_elapsed",elapsed);n.putInt("odin_phase",missionPhase);put(n,"orbit_start",orbitStart);put(n,"release_point",releasePoint);put(n,"locked_aim",lockedAim);if(satellite!=null)n.putUUID("odin_satellite",satellite);}
    protected void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);options=OrbitalOptions.load(n.getCompound("odin_options"));elapsed=n.getInt("odin_elapsed");missionPhase=n.getInt("odin_phase");orbitStart=get(n,"orbit_start");releasePoint=get(n,"release_point");lockedAim=get(n,"locked_aim");satellite=n.hasUUID("odin_satellite")?n.getUUID("odin_satellite"):null;}
    private static void put(CompoundTag n,String k,Vec3 v){n.putDouble(k+"x",v.x);n.putDouble(k+"y",v.y);n.putDouble(k+"z",v.z);}
    private static Vec3 get(CompoundTag n,String k){return new Vec3(n.getDouble(k+"x"),n.getDouble(k+"y"),n.getDouble(k+"z"));}
}
