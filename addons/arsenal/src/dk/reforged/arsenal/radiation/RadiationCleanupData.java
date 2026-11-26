package dk.reforged.arsenal.radiation;

import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import ua.zentix.incoming.nuclear.Detonation;
import ua.zentix.incoming.nuclear.NuclearEvents;

/** Per-dimension cleanup masks for exact, already-existing sources. Never matches future launches. */
public final class RadiationCleanupData extends SavedData {
    public static final String NAME="reforged_radiation_cleanup";
    public static final int MAX_RADIUS=2048;
    private static final int FORMAT=1;
    private static final Factory<RadiationCleanupData> FACTORY=new Factory<>(RadiationCleanupData::new,RadiationCleanupData::load,null);
    // Native withWave/withRain copies preserve these fields; a reused/imported numeric id alone is insufficient.
    private record Source(int id,long time,long seed) {
        static Source of(Detonation d){return new Source(d.id(),d.gameTime(),d.seed());}
    }
    private record Area(double x,double z,int radius) {
        boolean contains(double px,double pz){return Math.hypot(px-x,pz-z)<=radius;}
        boolean covers(Area a){return Math.hypot(a.x-x,a.z-z)+a.radius<=radius;}
    }
    private final Map<Source,List<Area>> sources=new LinkedHashMap<>();
    public static RadiationCleanupData get(ServerLevel level){return level.getDataStorage().computeIfAbsent(FACTORY,NAME);}
    public static boolean cleaned(ServerLevel level,Detonation d,double x,double z){return get(level).contains(d,x,z);}
    public boolean contains(Detonation d,double x,double z){
        var areas=sources.get(Source.of(d));
        return areas!=null&&areas.stream().anyMatch(a->a.contains(x,z));
    }
    /** Also snapshot past sources: native late exposure may revisit them when chunks/entities load. */
    public int clean(ServerLevel level,double x,double z,int radius){
        if(!Double.isFinite(x)||!Double.isFinite(z)||radius<1||radius>MAX_RADIUS)throw new IllegalArgumentException("Invalid cleanup area");
        var events=NuclearEvents.get(level);var existing=new LinkedHashSet<Source>();
        for(var d:events.detonations())existing.add(Source.of(d));
        for(var d:events.past())existing.add(Source.of(d));
        Area area=new Area(x,z,radius);int changed=0;
        for(var source:existing){
            var list=sources.computeIfAbsent(source,k->new ArrayList<>());
            if(list.stream().anyMatch(old->old.covers(area)))continue;
            list.removeIf(area::covers);list.add(area);changed++;
        }
        if(changed>0)setDirty();
        return changed;
    }
    public int sourceCount(){return sources.size();}
    public int areaCount(){return sources.values().stream().mapToInt(List::size).sum();}
    private static RadiationCleanupData load(CompoundTag tag,HolderLookup.Provider registries){
        if(tag.getInt("format")!=FORMAT)throw new IllegalStateException("Unsupported Reforged radiation cleanup format: "+tag.getInt("format"));
        var result=new RadiationCleanupData();
        for(var entry:tag.getList("sources",Tag.TAG_COMPOUND)){
            var source=(CompoundTag)entry;
            if(!source.contains("id",Tag.TAG_INT)||!source.contains("time",Tag.TAG_LONG)||!source.contains("seed",Tag.TAG_LONG))
                throw new IllegalStateException("Incomplete Reforged radiation source identity");
            var key=new Source(source.getInt("id"),source.getLong("time"),source.getLong("seed"));
            var areas=result.sources.computeIfAbsent(key,k->new ArrayList<>());
            for(var value:source.getList("areas",Tag.TAG_COMPOUND)){
                var a=(CompoundTag)value;double x=a.getDouble("x"),z=a.getDouble("z");int r=a.getInt("radius");
                if(!a.contains("x",Tag.TAG_DOUBLE)||!a.contains("z",Tag.TAG_DOUBLE)||!Double.isFinite(x)||!Double.isFinite(z)||r<1||r>MAX_RADIUS)
                    throw new IllegalStateException("Invalid saved Reforged radiation cleanup area");
                areas.add(new Area(x,z,r));
            }
        }
        return result;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider registries){
        tag.putInt("format",FORMAT);var entries=new ListTag();
        for(var e:sources.entrySet()){
            var source=new CompoundTag();source.putInt("id",e.getKey().id);source.putLong("time",e.getKey().time);source.putLong("seed",e.getKey().seed);
            var areas=new ListTag();for(var a:e.getValue()){
                var value=new CompoundTag();value.putDouble("x",a.x);value.putDouble("z",a.z);value.putInt("radius",a.radius);areas.add(value);
            }
            source.put("areas",areas);entries.add(source);
        }
        tag.put("sources",entries);return tag;
    }
}
