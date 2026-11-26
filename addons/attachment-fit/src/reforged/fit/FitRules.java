package reforged.fit;

import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.util.SlotAdapterHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.common.Mod;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Mod("reforged_attachment_fit")
public final class FitRules {
    public record Delta(float x, float y, float z) {
        static Delta parse(String[] f, int i) {
            return new Delta(number(f[i]), number(f[i+1]), number(f[i+2]));
        }
        // Multiple obstructions in the same direction need one movement from the original anchor.
        static Delta combine(Delta a, Delta b) {
            return new Delta(outer(a.x,b.x), outer(a.y,b.y), outer(a.z,b.z));
        }
        private static float outer(float a, float b) {
            if (Math.abs(a) == Math.abs(b)) return Math.max(a,b);
            return Math.abs(a) > Math.abs(b) ? a : b;
        }
    }
    public record Support(Delta start, float width, float height) {}
    public record Placement(AttachmentType slot, Delta delta, Support support) {}
    private record Choice(AttachmentType slot, String part, String adapter) {
        static Choice parse(String[] row, int i) {return new Choice(FitRules.slot(row[i]), row[i+1], row[i+2]);}
    }
    private record Pair(ResourceLocation gun, Choice left, Choice right, AttachmentType moved) {
        static Pair parse(String[] row) {
            return new Pair(ResourceLocation.parse(row[0]), Choice.parse(row,1), Choice.parse(row,4),slot(row[7]));
        }
    }
    private record Rule(List<Choice> conditions, Placement placement, int order) {}
    private static final class Host {
        final EnumSet<AttachmentType> slots = EnumSet.noneOf(AttachmentType.class);
        final Map<Choice,List<Rule>> rules = new HashMap<>();
        final Map<Choice,List<Rule>> overrides = new HashMap<>();
        int nextOrder;
        void add(List<Choice> conditions, Placement placement, boolean override) {
            for (Choice c : conditions) slots.add(c.slot);
            var table = override ? overrides : rules;
            table.computeIfAbsent(conditions.getFirst(), k -> new ArrayList<>()).add(new Rule(conditions,placement,nextOrder++));
        }
        void indexOverrides() {
            var all=new ArrayList<Rule>();
            for(var group:overrides.values())all.addAll(group);
            Map<Choice,Integer> counts=new HashMap<>();
            for(var rule:all)for(var choice:rule.conditions)counts.merge(choice,1,Integer::sum);
            overrides.clear();
            for(var rule:all){
                var key=Collections.min(rule.conditions,Comparator.comparingInt(counts::get));
                overrides.computeIfAbsent(key,k->new ArrayList<>()).add(rule);
            }
        }
    }
    private static final Map<ResourceLocation,Host> HOSTS = load();
    private static AttachmentType slot(String key) {return AttachmentType.valueOf(key.toUpperCase(Locale.ROOT));}
    private static float number(String text) {
        float f = Float.parseFloat(text);
        if (!Float.isFinite(f)) throw new IllegalArgumentException(text);
        return f;
    }
    private static List<String[]> rows(String file, int width) {
        List<String[]> out = new ArrayList<>();
        try (var raw = Objects.requireNonNull(FitRules.class.getResourceAsStream("/"+file));
             var lines = new BufferedReader(new InputStreamReader(raw,StandardCharsets.UTF_8))) {
            lines.readLine();
            for (String s; (s=lines.readLine())!=null;) {
                if (s.isBlank() || s.startsWith("#")) continue;
                var fields = s.split("\t",-1);
                if (fields.length != width && !(file.equals("fit-overrides.tsv") && fields.length==11))
                    throw new IllegalStateException(file+" invalid row: "+s);
                out.add(fields);
            }
        } catch(IOException e) {throw new UncheckedIOException(e);}
        return out;
    }
    private static Map<ResourceLocation,Host> load() {
        Map<ResourceLocation,Host> hosts = new HashMap<>();
        Map<Pair,Support> supports = new HashMap<>();
        for (var r : rows("fit-supports.tsv",13))
            supports.put(Pair.parse(r), new Support(Delta.parse(r,8),number(r[11]),number(r[12])));
        Set<Pair> seen = new HashSet<>();
        for (var r : rows("fit-offsets.tsv",11)) {
            var p = Pair.parse(r);
            if (!seen.add(p) || p.left.slot == p.right.slot ||
                p.moved != p.left.slot && p.moved != p.right.slot) throw new IllegalStateException(p.toString());
            hosts.computeIfAbsent(p.gun,k -> new Host()).add(List.of(p.left,p.right),
                new Placement(p.moved,Delta.parse(r,8),supports.remove(p)),false);
        }
        if (!supports.isEmpty()) throw new IllegalStateException("Orphan display supports: "+supports.keySet());
        for (var r : rows("fit-overrides.tsv",6)) {
            var conditions = new ArrayList<Choice>();
            for (String s : r[1].split(";")) {
                String[] fields = s.split("[=@]",-1);
                if (fields.length != 3) throw new IllegalStateException(s);
                conditions.add(Choice.parse(fields,0));
            }
            Support support = r.length==11 ? new Support(Delta.parse(r,6),number(r[9]),number(r[10])) : null;
            hosts.computeIfAbsent(ResourceLocation.parse(r[0]),k -> new Host()).add(conditions,
                new Placement(slot(r[2]),Delta.parse(r,3),support),true);
        }
        for(var host:hosts.values())host.indexOverrides();
        return hosts;
    }
    private static boolean present(ResourceLocation id) {return id!=null && !id.getPath().equals("empty");}
    private static Choice equipped(IGun api,ItemStack stack,AttachmentType slot) {
        var id = api.getAttachmentId(stack,slot);
        if (!present(id)) id = api.getBuiltInAttachmentId(stack,slot);
        if (!present(id)) return new Choice(slot,slot==AttachmentType.EXTENDED_MAG?"<standard>":"-","-");
        var adapter = SlotAdapterHelper.getEffectiveSlotAdapter(stack,slot,id);
        return new Choice(slot,id.toString(),adapter==null?"-":adapter.toString());
    }
    public static List<Placement> placements(ItemStack stack) {
        var gun = IGun.getIGunOrNull(stack);
        if (gun == null) return List.of();
        var host = HOSTS.get(gun.getGunId(stack));
        if (host == null) return List.of();
        EnumMap<AttachmentType,Choice> selected = new EnumMap<>(AttachmentType.class);
        for (var s:host.slots) selected.put(s,equipped(gun,stack,s));
        EnumMap<AttachmentType,Placement> result = new EnumMap<>(AttachmentType.class);
        for (var part:selected.values()) {
            var candidates = host.rules.get(part);
            if(candidates==null) continue;
            for (Rule rule:candidates) {
                var other = rule.conditions.get(1);
                if (!other.equals(selected.get(other.slot))) continue;
                var p=rule.placement;
                result.merge(p.slot,p,(a,b)->new Placement(a.slot,Delta.combine(a.delta,b.delta),
                    a.support!=null ? a.support : b.support));
            }
        }
        if (!host.overrides.isEmpty()) {
            var matching=new ArrayList<Rule>();
            for (var part:selected.values()) {
                var candidates=host.overrides.get(part);
                if (candidates==null) continue;
                for (Rule r:candidates) if (matches(r,selected)) matching.add(r);
            }
            matching.sort(Comparator.<Rule>comparingInt(r->r.conditions.size()).thenComparingInt(Rule::order));
            for (Rule rule:matching) {
                var p = rule.placement;
                var previous = result.get(p.slot);
                var support = p.support != null ? p.support : previous==null ? null : previous.support;
                result.put(p.slot,new Placement(p.slot,p.delta,support));
            }
        }
        return List.copyOf(result.values());
    }
    private static boolean matches(Rule rule, EnumMap<AttachmentType,Choice> selected) {
        for (Choice c:rule.conditions) if (!c.equals(selected.get(c.slot))) return false;
        return true;
    }
}
