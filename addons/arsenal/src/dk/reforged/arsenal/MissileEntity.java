package dk.reforged.arsenal;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import ua.zentix.incoming.entity.CruiseMissileEntity;
import ua.zentix.incoming.strike.*;
import ua.zentix.incoming.target.Target;
import ua.zentix.incoming.warhead.Warheads;
import ua.zentix.incoming.guidance.Route;
import ua.zentix.incoming.guidance.FlightController;
import java.util.*;

public class MissileEntity extends CruiseMissileEntity {
    public final int variant;
    public final boolean bomblet;
    private int drillLeft=-1;
    private Vec3 drillStep=Vec3.ZERO;
    private Vec3 entry=Vec3.ZERO;
    private double drillBudget;
    private int drillAir;
    private boolean drillEntered;
    private boolean drillLimit;
    private Vec3 fallVelocity=Vec3.ZERO;
    private int fallTicks;
    private FlightOptions tuning=FlightOptions.DEFAULT;
    private int flightStarted=-1;
    private boolean overheadReached;
    private int topAltitude=224;
    private TopAttackPath topPath;
    @Override public void launch(Vec3 pos,Target target,Vec3 aim,UUID owner){
        if(variant==4){aim=aim.add(0,14,0);target=new Target.Point(aim);}
        tuning=bomblet?FlightOptions.DEFAULT:FlightOptions.CONTEXT.get();
        // Flight planning is server-authoritative; clients render native synced poses.
        if(!level().isClientSide)topAltitude=ArsenalConfig.topAttackAltitude();
        super.launch(pos,target,aim,owner);flightStarted=-1;overheadReached=false;topPath=null;
        // From-afar flights begin at cruise altitude. A physical launcher subsequently
        // resets this position to its rail in native placeOnLauncher(), as before.
        if(!bomblet&&tuning.enabled()&&tuning.profile()==2){
            double height=overheadPoint(aim).y;setPos(getX(),height,getZ());altitude.reset(height);flight.set(flight.yaw(),0);
        }
    }
    @Override public void setRoute(Route supplied){
        // The approach side is part of the native launch course. Appending a
        // waypoint here left the spawn on the old side and caused a late detour.
        if(!bomblet&&tuning.enabled()&&tuning.profile()==2&&flightPhase().launching()
            &&(supplied==null||supplied.points().isEmpty())&&aimPoint()!=null){
            // A short physical launch still needs room to climb and level before the dive.
            Vec3 aim=aimPoint(),direction=aim.subtract(position()).multiply(1,0,1).normalize();
            if(direction.lengthSqr()<1e-8)direction=flight.forward().multiply(1,0,1).normalize();
            supplied=new Route(List.of(aim.subtract(direction.scale(topEntryDistance(aim)+Math.max(200,weapon().spec().capture()*2)))),position());
        }
        super.setRoute(supplied);
    }
    @Override protected double extraRange(){return tuning.enabled()?1200:super.extraRange();}
    private double customMaxSpeed(){return WeaponSpec.MISSILE.airframe().cruiseSpeed()*3.0;}
    private double customSpeed(){return Math.max(0.15,Math.min(customMaxSpeed(),WeaponSpec.MISSILE.airframe().cruiseSpeed()*tuning.speed()/100.0));}
    public boolean lowApproach(){return tuning.enabled()&&tuning.profile()==1;}
    private Vec3 overheadPoint(Vec3 aim){return new Vec3(aim.x,CruiseAltitude.limit(level(),Math.max(topAltitude,aim.y+90)),aim.z);}
    private double topEntryDistance(Vec3 aim){return Math.max(160,(overheadPoint(aim).y-aim.y)*1.25);}
    private double customPath(Vec3 aim){
        if(tuning.profile()!=2)return pathToAim();
        if(topPath!=null)return topPath.remaining();
        Vec3 high=overheadPoint(aim);
        double length=0;Vec3 from=position();
        if(!onFinalLeg()){
            var route=route();var points=route.points();
            for(int i=route.index();i<points.size();i++){
                var p=points.get(i);Vec3 next=new Vec3(p.x,high.y,p.z);length+=from.distanceTo(next);from=next;
            }
        }
        Vec3 approach=high.subtract(from).multiply(1,0,1).normalize();
        if(approach.lengthSqr()<1e-8)approach=flight.forward().multiply(1,0,1).normalize();
        double entry=Math.min(topEntryDistance(aim),from.subtract(aim).horizontalDistance());
        Vec3 bend=high.subtract(approach.scale(entry));
        return length+from.distanceTo(bend)+TopAttackPath.estimate(entry,high.y-aim.y);
    }
    @Override public int etaTicks(){
        if(bomblet||!tuning.enabled())return super.etaTicks();
        double path=customPath(aimPoint());
        int travel=(int)Math.ceil(path/(tuning.seconds()>0?customMaxSpeed():customSpeed()));
        int scheduled=tuning.seconds()>0?Math.max(0,tuning.seconds()*20-(flightStarted<0?0:age-flightStarted)):0;
        // A requested duration is not a teleport deadline. The native HUD floors ticks
        // to seconds: never show 0:00 while the projectile is still in transit.
        return Math.max(20,Math.max(travel,scheduled))+launchTicksLeft();
    }
    /** Slow for a heading/height change instead of circling past the waypoint.
     * User speed is the straight-line cruise speed, not a minimum while turning. */
    private double turnLimitedSpeed(Vec3 gate,double requested,double yawRate,double pitchRate){
        Vec3 delta=gate.subtract(position());
        float[] angle=FlightController.anglesTo(position(),gate);
        double yaw=Math.abs(net.minecraft.util.Mth.wrapDegrees(angle[0]-flight.yaw()));
        double pitch=Math.abs(angle[1]-flight.pitch());
        double limit=requested;
        if(yaw>4){
            double lateral=Math.sin(Math.toRadians(Math.min(90,yaw)));
            limit=Math.min(limit,delta.horizontalDistance()*Math.toRadians(yawRate)*.30/Math.max(.07,lateral));
            limit=Math.min(limit,requested*Math.max(.01,Math.pow(Math.max(0,Math.cos(Math.toRadians(yaw))),2)));
        }
        if(pitch>4){
            double lateral=Math.sin(Math.toRadians(Math.min(90,pitch)));
            limit=Math.min(limit,delta.length()*Math.toRadians(pitchRate)*.30/Math.max(.07,lateral));
        }
        return Math.max(.15,limit);
    }
    @Override protected boolean advance(ServerLevel level,Vec3 aim,double reachPad){
        double curveStep=0;Vec3 previous=position();
        if(!bomblet&&tuning.enabled()&&!flightPhase().launching()){
            if(flightStarted<0)flightStarted=age;
            double wanted=customSpeed();
            if(tuning.seconds()>0){
                double remaining=Math.max(1,tuning.seconds()*20-(age-flightStarted));
                wanted=customPath(aim)/remaining;
            }
            speed=Math.max(0.15,Math.min(customMaxSpeed(),wanted));
            if(tuning.profile()==2){
                Vec3 high=overheadPoint(aim),towards=aim.subtract(position()).multiply(1,0,1).normalize();
                double horizontal=position().subtract(aim).horizontalDistance();
                if(topPath==null&&onFinalLeg()&&horizontal<=topEntryDistance(aim)&&getY()>=high.y-12
                    &&flight.forward().multiply(1,0,1).normalize().dot(towards)>.8){
                    topPath=new TopAttackPath(position(),flight.forward(),aim);overheadReached=true;
                }
                if(topPath!=null&&topPath.target.distanceTo(aim)>8)topPath=new TopAttackPath(position(),flight.forward(),aim);
                if(topPath!=null){
                    curveStep=Math.min(speed,topPath.remaining());Vec3 next=topPath.atDistance(topPath.travelled+curveStep);
                    float[] angle=FlightController.anglesTo(position(),next);flight.set(angle[0],angle[1]);
                    speed=position().distanceTo(next);setPhase(ua.zentix.incoming.entity.FlightPhase.TERMINAL);
                }else{
                    Vec3 gate=onFinalLeg()?high:new Vec3(route().current().x,high.y,route().current().z);
                    float[] angle=FlightController.anglesTo(position(),gate);
                    double rate=Math.max(3,Math.min(9,3*speed/WeaponSpec.MISSILE.airframe().cruiseSpeed()));
                    flight.steerYaw(angle[0],.15,rate,.6);flight.holdPitch(angle[1],.18,3,.4);
                    speed=turnLimitedSpeed(gate,speed,rate,3);
                    setPhase(ua.zentix.incoming.entity.FlightPhase.CRUISE);
                }
            }else if(onFinalLeg()&&tuning.profile()==1){
                double h=position().subtract(aim).horizontalDistance(),blend=Math.min(1,h/96);
                Vec3 nav=aim.add(0,8*blend*blend*(3-2*blend),0);
                float[] angle=FlightController.anglesTo(position(),nav);flight.set(angle[0],angle[1]);
            }
            if(tuning.profile()!=2){
                Vec3 nav=onFinalLeg()?aim:route().current();
                // Low already steers directly at its approach point. Applying a
                // second turn limit toward a different point made it brake on descent.
                if(!(onFinalLeg()&&tuning.profile()==1)){
                    Vec3 delta=aim.subtract(position());
                    boolean finalCapture=onFinalLeg()&&flightPhase()==ua.zentix.incoming.entity.FlightPhase.TERMINAL
                        &&delta.length()<=Math.max(96,speed*6)&&flight.forward().dot(delta.normalize())>.82;
                    if(finalCapture){
                        // Once lined up, commit to the hit. Native swept collision
                        // still prevents fast missiles passing through terrain.
                        float[] angle=FlightController.anglesTo(position(),aim);flight.set(angle[0],angle[1]);
                    }else speed=turnLimitedSpeed(nav,speed,4,3);
                }
            }
        }
        boolean advanced=super.advance(level,aim,reachPad);
        if(topPath!=null&&curveStep>0&&position().distanceToSqr(previous)>1e-8)topPath.travelled=Math.min(topPath.length(),topPath.travelled+curveStep);
        return advanced;
    }
    public MissileEntity(EntityType<? extends MissileEntity> type,Level level,int variant,boolean bomblet){
        super(type,level);this.variant=variant;this.bomblet=bomblet;
    }
    @Override public WeaponType weapon(){return MissileSpecs.weapon(variant);}
    @Override public void setNuclear(Loadout.Nuke ignored){super.setNuclear(null);}
    @Override protected void serverTick(ServerLevel level){
        // Even edited item/NBT data cannot turn an addon missile into a nuclear carrier.
        if(nuclear!=null)setNuclear(null);
        if(bomblet){tickCharge(level);return;}
        if(drillLeft>=0){tickDrill(level);return;}
        Vec3 aim=aimPoint();
        if(variant==2&&aim!=null&&onFinalLeg()&&armed()&&!isVirtual()){
            double height=getY()-aim.y, horizontal=position().subtract(aim).horizontalDistanceSqr();
            if(height>5&&height<55&&horizontal<32*32){split(level,position());return;}
        }
        if(tuning.enabled()&&tuning.profile()==2){
            Vec3 target=updateTarget(level);if(launchTick(level))return;navPoint(target);advance(level,target,WeaponSpec.MISSILE.airframe().reachPad());
        }else super.serverTick(level);
    }
    @Override protected void impact(ServerLevel level,Vec3 point,Entity hit){
        if(bomblet){detonate(level,point);return;}
        if(variant==2){split(level,point);return;}
        if(variant==1&&drillLeft<0){
            Vec3 v=flight.forward();
            drillStep=new Vec3(v.x*.18,-1,v.z*.18).normalize();
            entry=point;drillLeft=160;drillBudget=24;drillAir=0;drillEntered=false;setPos(point);return;
        }
        detonate(level,point);
    }
    public double penetrationDepth(){return drillEntered?Math.max(0,entry.y-getY()):0;}
    public int requestedDepth(){return tuning.bunkerDepth();}
    public boolean penetrating(){return variant==1&&drillEntered&&drillLeft>=0&&!isRemoved();}
    private void reportDepth(ServerLevel level,int state){
        if(ownerId()==null)return;var player=level.getServer().getPlayerList().getPlayer(ownerId());
        if(player==null||player.level()!=level)return;
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,new BunkerStatus(getUUID(),state,penetrationDepth(),tuning.bunkerDepth()));
    }
    private void tickDrill(ServerLevel level){
        // All measurements use the first real solid contact, never the air approach.
        boolean fixed=tuning.bunkerDepth()>0;
        for(int i=0;i<3&&!isRemoved();i++){
            Vec3 from=position(),next=from.add(drillStep);
            if(fixed&&drillEntered){
                double remaining=tuning.bunkerDepth()-penetrationDepth();
                if(remaining<=1e-6){detonate(level,from);return;}
                if(-drillStep.y>remaining)next=from.add(drillStep.scale(remaining/-drillStep.y));
            }
            BlockPos pos=BlockPos.containing(next);
            if(drillLeft--<=0||!level.isInWorldBounds(pos)||!level.getWorldBorder().isWithinBounds(pos)){
                drillLimit=true;detonate(level,from);return;
            }
            if(!level.hasChunkAt(pos)){drillLeft++;holdChunks(level);reportDepth(level,BunkerStatus.PENETRATING);return;}
            var state=level.getBlockState(pos);
            if(state.getDestroySpeed(level,pos)<0){drillLimit=true;detonate(level,from);return;}
            boolean solid=!state.isAir()&&!state.getCollisionShape(level,pos).isEmpty();
            if(solid){
                if(!drillEntered){
                    var contact=level.clip(new ClipContext(from,next,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));
                    entry=contact.getType()==HitResult.Type.MISS?from:contact.getLocation();drillEntered=true;
                    Warheads.bunkerEntry(level,entry,speed(),this,ownerId());
                    if(fixed&&entry.y-next.y>tuning.bunkerDepth())next=entry.add(drillStep.scale(tuning.bunkerDepth()/-drillStep.y));
                }
                if(!fixed){
                    var probe=new Explosion(level,this,next.x,next.y,next.z,10,false,Explosion.BlockInteraction.DESTROY);
                    double cost=Math.max(1,StructuralBlast.BLOCKS_ONLY.getBlockExplosionResistance(probe,level,pos,state,state.getFluidState()).orElse(0f)/6.0);
                    if(drillBudget<cost){detonate(level,from);return;}
                    drillBudget-=cost;
                }
                drillAir=0;
            }else if(drillEntered&&!fixed&&++drillAir>=2){setPos(next);detonate(level,next);return;}
            moveAlong(level,next,drillStep);
            if(fixed&&drillEntered&&penetrationDepth()>=tuning.bunkerDepth()-1e-6){detonate(level,position());return;}
        }
        if(drillEntered)reportDepth(level,BunkerStatus.PENETRATING);
    }
    private void detonate(ServerLevel level,Vec3 point){
        if(variant==7){discard();HydrogenImpact.queue(level,point,this,ownerId());return;}
        if(variant==1&&drillEntered)reportDepth(level,drillLimit?BunkerStatus.LIMIT:BunkerStatus.DETONATED);
        discard();
        if(variant==1&&drillEntered)BunkerBreach.queueTrack(level,entry,point,this);
        if(variant==5)IncendiaryField.queue(level,point);
        if(variant==1)Warheads.bunker(level,point,entry,this,ownerId());
        else Warheads.detonate(level,weapon(),point,this,ownerId());
        StructuralBlast.queue(level,point,variant,this,ownerId()==null?null:level.getPlayerByUUID(ownerId()));
    }
    private void split(ServerLevel level,Vec3 point){
        if(isRemoved())return;
        Vec3 target=aimPoint();if(target==null)target=point;
        for(int i=0;i<12;i++){
            double angle=i*Math.PI*2/12;double radius=(i%3==0)?12:27;
            Vec3 end=target.add(Math.cos(angle)*radius,0,Math.sin(angle)*radius);
            MissileEntity child=Arsenal.CHARGE.get().create(level);if(child==null)continue;
            child.launch(point,new Target.Point(end),end,ownerId());child.setPos(point);
            child.tuning=tuning;
            double ticks=Math.max(12,Math.sqrt(Math.max(1,point.y-end.y)*2/0.055));
            child.fallVelocity=new Vec3((end.x-point.x)/ticks,0.12,(end.z-point.z)/ticks);
            child.setDeltaMovement(child.fallVelocity);level.addFreshEntity(child);
        }
        discard();
    }
    private void tickCharge(ServerLevel level){
        Vec3 from=position();fallVelocity=fallVelocity.add(0,-0.055,0);Vec3 to=from.add(fallVelocity);
        BlockPos p=BlockPos.containing(to);
        if(!level.isInWorldBounds(p)||!level.getWorldBorder().isWithinBounds(p)||++fallTicks>240){discard();return;}
        if(!level.hasChunkAt(p)){holdChunks(level);return;}
        var hit=level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,this));
        if(hit.getType()!=HitResult.Type.MISS){detonate(level,hit.getLocation());return;}
        setPos(to);setDeltaMovement(fallVelocity);
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);tag.putInt("reforged_drill",drillLeft);tag.putInt("reforged_fall_ticks",fallTicks);
        putVec(tag,"reforged_step",drillStep);putVec(tag,"reforged_fall",fallVelocity);putVec(tag,"reforged_entry",entry);
        tag.putDouble("reforged_drill_budget",drillBudget);tag.putInt("reforged_drill_air",drillAir);tag.putBoolean("reforged_drill_entered",drillEntered);
        tag.put("reforged_flight",tuning.save());tag.putInt("reforged_flight_started",flightStarted);tag.putBoolean("reforged_overhead",overheadReached);
        tag.putInt("reforged_top_altitude",topAltitude);
        if(topPath!=null)tag.put("reforged_top_path",topPath.save());
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);setNuclear(null);drillLeft=tag.contains("reforged_drill")?tag.getInt("reforged_drill"):-1;
        fallTicks=tag.getInt("reforged_fall_ticks");drillStep=getVec(tag,"reforged_step");fallVelocity=getVec(tag,"reforged_fall");entry=getVec(tag,"reforged_entry");
        drillBudget=tag.contains("reforged_drill_budget")?tag.getDouble("reforged_drill_budget"):24;drillAir=tag.getInt("reforged_drill_air");drillEntered=tag.getBoolean("reforged_drill_entered");
        tuning=FlightOptions.load(tag.getCompound("reforged_flight"));flightStarted=tag.contains("reforged_flight_started")?tag.getInt("reforged_flight_started"):-1;overheadReached=tag.getBoolean("reforged_overhead");
        topAltitude=tag.contains("reforged_top_altitude")?Math.max(64,Math.min(512,tag.getInt("reforged_top_altitude"))):level().isClientSide?224:ArsenalConfig.topAttackAltitude();
        topPath=tag.contains("reforged_top_path")?TopAttackPath.load(tag.getCompound("reforged_top_path")):null;
    }
    private static void putVec(CompoundTag t,String k,Vec3 v){t.putDouble(k+"x",v.x);t.putDouble(k+"y",v.y);t.putDouble(k+"z",v.z);}
    private static Vec3 getVec(CompoundTag t,String k){return new Vec3(t.getDouble(k+"x"),t.getDouble(k+"y"),t.getDouble(k+"z"));}
}
