package dk.reforged.arsenal.client;
import dk.reforged.arsenal.*;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.PacketDistributor;
import ua.zentix.incoming.net.C2S;
public final class TestFlightClient {
    public static FlightOptions options=FlightOptions.DEFAULT;
    public static boolean permitted(){var p=Minecraft.getInstance().player;return p!=null&&(p.isCreative()||p.hasPermissions(2));}
    public static boolean fire(C2S.Fire fire){
        if(MissileSpecs.odin(fire.loadout().weapon())){PacketDistributor.sendToServer(new OrbitalPacket(fire,OrbitalClient.options));return true;}
        if((!options.enabled()&&!(fire.loadout().weapon().id()==7&&options.bunkerDepth()>0))||!permitted()||!MissileSpecs.ours(fire.loadout().weapon()))return false;
        var player=Minecraft.getInstance().player;
        for(var hand:net.minecraft.world.InteractionHand.values()){
            var stack=player.getItemInHand(hand);
            if(stack.getItem() instanceof ua.zentix.incoming.item.DesignatorItem&&!ua.zentix.incoming.launcher.LauncherLinks.of(stack).isEmpty())return false;
        }
        PacketDistributor.sendToServer(new TestFlightPacket(fire,options));return true;
    }
    public static void cancel(){LaunchCountdownHud.clear();if(Minecraft.getInstance().getConnection()!=null)PacketDistributor.sendToServer(new TestFlightPacket.Cancel());}
}
