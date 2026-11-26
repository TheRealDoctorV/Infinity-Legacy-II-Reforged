package dk.reforged.arsenal.client;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.Vec3;
import dk.reforged.arsenal.SatelliteEntity;
import ua.zentix.incoming.client.hud.ClientFlights;
import ua.zentix.incoming.client.render.ScreenProjection;

/** One small telemetry card and bracket markers for satellite, rod and fixed impact. */
final class OrbitalHud {
    static final int BG=0xee10191e,EDGE=0xff466367,TEXT=0xffe0e5df,DIM=0xff9aaeb1,
        SATELLITE=0xff80c5c2,ROD=0xffe4ba70,IMPACT=0xfff16d63;
    static final int WIDTH=206,HEIGHT=142;
    static int width(int guiWidth){return Math.min(WIDTH,Math.max(150,guiWidth/2-16));}
    static void text(GuiGraphics g,String s,int x,int y,int width,int color){
        var f=Minecraft.getInstance().font;g.drawString(f,f.plainSubstrByWidth(s,width),x,y,color,false);
    }
    static void right(GuiGraphics g,String s,int right,int y,int color){var f=Minecraft.getInstance().font;g.drawString(f,s,right-f.width(s),y,color,false);}
    static void panel(GuiGraphics g,OrbitalClient.Mission m,Collection<OrbitalClient.Mission> missions,long now){
        int x=8,y=24,w=width(g.guiWidth()),phase=m.status.phase();
        g.fill(x,y,x+w,y+HEIGHT,BG);g.renderOutline(x,y,w,HEIGHT,EDGE);
        g.fill(x,y,x+2,y+HEIGHT,SATELLITE);brackets(g,x+13,y+12,SATELLITE);
        text(g,"ODIN"+m.number(),x+25,y+8,w-95,SATELLITE);
        right(g,phase<3?"T-"+m.totalSeconds(now)+"s":phase==3?"IMPACT":"ABORTED",x+w-8,y+8,phase<3?ROD:phase==3?SATELLITE:IMPACT);
        g.hLine(x+8,x+w-9,y+21,EDGE);
        text(g,OrbitalDisplay.phaseLabel(phase),x+8,y+27,w-16,TEXT);
        double progress=m.progress(now+Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        int visualW=Math.min(100,w-65);
        OrbitalDisplay.globe(g,x+7,y+40,visualW,59,phase,progress,now/20d,true);
        int tx=x+visualW+14,tw=w-visualW-20;
        text(g,"PHASE",tx,y+47,tw,DIM);
        text(g,phase<3?m.phaseSeconds(now)+"s":phase==3?"DONE":"STOP",tx,y+62,tw,ROD);
        text(g,phase<2?"HELD":phase==2?"FREE":"END",tx,y+80,tw,SATELLITE);
        OrbitalDisplay.timeline(g,x+8,y+105,w-16,phase,progress);
        var target=m.status.target();long others=missions.stream().filter(v->v!=m&&v.status.phase()<3).count();
        text(g,"X "+(int)Math.floor(target.x)+"  Z "+(int)Math.floor(target.z),x+8,y+129,w-(others>0?40:16),DIM);
        if(others>0)right(g,"+"+others,x+w-8,y+129,SATELLITE);
    }

    record Mark(Vec3 position,String label,int color,int type){}
    static List<Mark> marks(OrbitalClient.Mission m,float pt){
        var out=new ArrayList<Mark>();var s=m.status;var mc=Minecraft.getInstance();
        if(s.phase()==4)return out;
        out.add(new Mark(s.target(),"IMPACT"+m.number(),IMPACT,2));
        if(s.phase()>=3)return out;
        if(s.satellite().isPresent()){
            Vec3 pos=s.satellitePosition();
            if(mc.level!=null)for(var e:mc.level.entitiesForRendering()){
                if(e instanceof SatelliteEntity&&e.getUUID().equals(s.satellite().get())&&!e.isRemoved()){pos=e.getPosition(pt);break;}
            }
            out.add(new Mark(pos,"SATELLITE"+m.number(),SATELLITE,0));
        }
        var flight=ClientFlights.find(s.mission());
        if(s.phase()==2&&flight!=null)out.add(new Mark(flight.position(pt),"ROD"+m.number()+"  "+m.totalSeconds(OrbitalClient.now())+"s",ROD,1));
        return out;
    }
    static void markers(GuiGraphics g,Collection<OrbitalClient.Mission> missions,float pt){
        List<int[]> labels=new ArrayList<>();labels.add(new int[]{6,22,width(g.guiWidth())+10,24+HEIGHT+2});
        for(var m:missions)for(var mark:marks(m,pt))drawMarker(g,mark,labels);
    }
    static boolean intersects(int[] a,int[] b){return a[0]<b[2]+2&&a[2]>b[0]-2&&a[1]<b[3]+2&&a[3]>b[1]-2;}
    static void drawMarker(GuiGraphics g,Mark mark,List<int[]> labels){
        var point=ScreenProjection.project(mark.position());if(point==null)return;
        int w=g.guiWidth(),h=g.guiHeight();
        int px=Math.round(point[0]*w),py=Math.round(point[1]*h);
        int x=Math.clamp(px,12,w-12),y=Math.clamp(py,12,h-45);
        int c=mark.color();brackets(g,x,y,c);
        var font=Minecraft.getInstance().font;String label=mark.label();int tw=font.width(label);
        int lx=0,ly=0;int[] rect=null;
        // Try beside the symbol before moving its label down; a nearby HUD must not
        // separate an edge satellite from its label by the full panel height.
        outer:for(int offset:new int[]{12,-22,25,-35,38,-48,51,-61}){
            for(int proposedX:new int[]{x-tw/2,x+12,x-tw-12}){
                int proposedY=y+offset;if(proposedY<3||proposedY>h-14)continue;
                lx=Math.clamp(proposedX,3,Math.max(3,w-tw-3));ly=proposedY;
                int[] box={lx-2,ly-2,lx+tw+2,ly+10};
                if(labels.stream().noneMatch(b->intersects(box,b))){rect=box;break outer;}
            }
        }
        if(rect==null)return;labels.add(rect);g.fill(rect[0],rect[1],rect[2],rect[3],0xe010191e);
        g.drawString(font,label,lx,ly,c,false);
    }
    static void brackets(GuiGraphics g,int x,int y,int c){
        g.fill(x-5,y-4,x-4,y+5,c);g.fill(x+4,y-4,x+5,y+5,c);
        g.fill(x-5,y-4,x-2,y-3,c);g.fill(x-5,y+4,x-2,y+5,c);
        g.fill(x+2,y-4,x+5,y-3,c);g.fill(x+2,y+4,x+5,y+5,c);
    }
}
