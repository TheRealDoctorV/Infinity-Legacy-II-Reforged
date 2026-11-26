package dk.reforged.arsenal.client;

import net.minecraft.client.gui.GuiGraphics;
import com.mojang.math.Axis;
import static dk.reforged.arsenal.client.MilitaryUi.*;

/** Lightweight, game-scale orbital schematic. Never claims to be terrain or orbital physics. */
final class OrbitalDisplay {
    static final int GRID=0xff354e43,BLUE=0xff78aeb0,GOLD=0xffe6c785;
    static final net.minecraft.resources.ResourceLocation EARTH=dk.reforged.arsenal.Arsenal.id("textures/gui/odin_pixel_earth.png");
    private OrbitalDisplay(){}
    static void line(GuiGraphics g,double x1,double y1,double x2,double y2,int c){
        double dx=x2-x1,dy=y2-y1;g.pose().pushPose();g.pose().translate(x1,y1,0);
        g.pose().mulPose(Axis.ZP.rotation((float)Math.atan2(dy,dx)));g.fill(0,0,(int)Math.ceil(Math.hypot(dx,dy)),1,c);g.pose().popPose();
    }
    static void ring(GuiGraphics g,double x,double y,double rx,double ry,int c,int segments){
        for(int i=0;i<segments;i++){double a=i*Math.PI*2/segments,b=(i+1)*Math.PI*2/segments;line(g,x+rx*Math.cos(a),y+ry*Math.sin(a),x+rx*Math.cos(b),y+ry*Math.sin(b),c);}
    }
    static double orbitAngle(int phase,double progress,double clock){return phase<0?clock*.09:phase==0?-2.4+2.4*progress:phase>=2?.15*progress:0;}
    static void globe(GuiGraphics g,int x,int y,int w,int h,int phase,double progress,double clock,boolean compact){
        scissor(g,x,y,x+w,y+h);g.fill(x,y,x+w,y+h,0xff10191b);
        try{
            if(!compact)for(int i=0;i<42;i++){
                int sx=x+Math.floorMod(i*137+29,w),sy=y+Math.floorMod(i*i*47+13,h);g.fill(sx,sy,sx+1,sy+1,i%5==0?0xff73847a:0xff35443f);
            }
            double r=Math.max(8,Math.min(w*.30,h*.35)),cx=x+w*.48,cy=y+h*.57;
            double rx=r*1.42,ry=r*.58,tilt=-.35;
            double angle=orbitAngle(phase,progress,clock);
            double[] lock=orbit(cx,cy,rx,ry,tilt,0),sat=orbit(cx,cy,rx,ry,tilt,angle);
            boolean front=Math.sin(angle)>=0;
            double opening=phase==1?Math.clamp((progress-.7)/.3,0,1):phase>=2?1:0;
            // Rear track is drawn behind the Earth; near track crosses in front.
            track(g,cx,cy,rx,ry,tilt,false);
            // Draw the entire far-side satellite first. Earth's opaque pixels
            // mask it at the limb; its exposed parts remain visible in space.
            if(!front)satellite(g,sat[0],sat[1],compact?.42:.8,opening,phase<2,phase==0);
            int diameter=(int)Math.ceil(r*2.45);
            // GuiGraphics.blit does not enable alpha blending itself. Flush the
            // geometry first, then composite the sprite without opaque alpha fringes.
            g.flush();com.mojang.blaze3d.systems.RenderSystem.enableBlend();com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
            g.blit(EARTH,(int)(cx-diameter/2d),(int)(cy-diameter/2d),diameter,diameter,0,0,1254,1254,1254,1254);
            g.flush();com.mojang.blaze3d.systems.RenderSystem.disableBlend();
            track(g,cx,cy,rx,ry,tilt,true);
            double tx=cx+r*.38,ty=cy-r*.35;
            if(phase>=0&&phase!=4){
                for(int i=0;i<12;i+=2){double t=i/12d,u=(i+1)/12d;line(g,lock[0]+(tx-lock[0])*t,lock[1]+(ty-lock[1])*t,lock[0]+(tx-lock[0])*u,lock[1]+(ty-lock[1])*u,GRID);}
                ring(g,tx,ty,4,4,GOLD,12);line(g,tx-7,ty,tx+7,ty,GOLD);line(g,tx,ty-7,tx,ty+7,GOLD);
            }
            if(front)satellite(g,sat[0],sat[1],compact?.42:.8,opening,phase<2,phase==0);
            if(phase==2){
                double drop=progress*progress,px=lock[0]+(tx-lock[0])*drop,py=lock[1]+(ty-lock[1])*drop;
                line(g,px,py,px-(tx-lock[0])*.09,py-(ty-lock[1])*.09,0xffb8cbd0);g.fill((int)px-1,(int)py-3,(int)px+2,(int)py+3,GOLD);
                if(progress<.18)ring(g,lock[0],lock[1],4+progress*80,4+progress*80,BLUE,20);
            }
            if(phase==3){ring(g,tx,ty,9,9,GOLD,24);ring(g,tx,ty,15,15,GRID,24);}
            if(!compact){
                fit(g,phase<0?"ORBIT PREVIEW":"ORBITAL TELEMETRY",x+10,y+10,w-20,BLUE);
                fit(g,"EARTH / ORBITAL SCHEMATIC",x+10,y+h-17,w-20,DIM);
                text(g,"N",(int)cx-2,(int)(cy-r-16),DIM);
                fit(g,phase==4?"LINK CLOSED":phase<0?"AWAITING ORDER":phase==0?"POSITIONING":phase==1?"RELEASE WINDOW":phase==2?"ROD IN TRANSIT":"IMPACT CONFIRMED",x+10,y+25,w-20,phase==4?0xffd88674:GOLD);
            }
        }finally{g.disableScissor();}
    }
    private static void track(GuiGraphics g,double cx,double cy,double rx,double ry,double tilt,boolean front){
        for(int i=0;i<80;i++){double a=i*Math.PI*2/80,b=(i+1)*Math.PI*2/80;
            if((Math.sin(a)>=0)==front&&(front||i%2==0)){double[] p=orbit(cx,cy,rx,ry,tilt,a),q=orbit(cx,cy,rx,ry,tilt,b);line(g,p[0],p[1],q[0],q[1],front?0xffd3c793:0xff66715c);}}
    }
    private static double[] orbit(double cx,double cy,double rx,double ry,double tilt,double a){double xx=rx*Math.cos(a),yy=ry*Math.sin(a);return new double[]{cx+xx*Math.cos(tilt)-yy*Math.sin(tilt),cy+xx*Math.sin(tilt)+yy*Math.cos(tilt)};}
    static void satellite(GuiGraphics g,double x,double y,double scale,double opening,boolean rod,boolean thrust){
        g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale((float)scale,(float)scale,1);
        try{
            g.fill(-32,-2,33,2,0xff9aaba4);
            for(int side:new int[]{-1,1}){
                int left=side<0?-31:11;g.fill(left,-11,left+21,12,0xff8a9275);g.fill(left+1,-10,left+20,11,0xff213d49);
                for(int i=0;i<4;i++)g.vLine(left+3+i*5,-9,10,0xff507884);g.hLine(left+1,left+19,0,0xff507884);
                int claw=(int)(3+opening*6);line(g,side*6,5,side*claw,14,0xffabb3a2);line(g,side*claw,14,side*(claw-2),14,0xffd5d1b9);
            }
            g.fill(-8,-8,9,8,0xff778069);g.renderOutline(-8,-8,17,16,0xffb5b79e);g.fill(-5,-5,6,5,0xff28342e);
            g.fill(-4,-3,0,1,BLUE);g.fill(3,-3,5,-1,GOLD);line(g,4,-8,9,-17,0xffbdc1ac);g.fill(7,-18,12,-16,0xffbdc1ac);
            if(rod){g.fill(-1,6,2,26,0xffc3c6b6);g.fill(0,8,1,27,0xffe4e6da);}
            if(thrust){line(g,-9,3,-17,5,BLUE);line(g,-9,4,-14,7,0xff476e76);}
        }finally{g.pose().popPose();}
    }
    static String phaseLabel(int phase){return switch(phase){case 0->"POSITIONING";case 1->"RELEASE WINDOW";case 2->"ROD DESCENT";case 3->"IMPACT CONFIRMED";case 4->"MISSION ABORTED";default->"AWAITING ORDER";};}
    static void timeline(GuiGraphics g,int x,int y,int w,int phase,double p){
        String[] labels=w<240?new String[]{"POS","RELEASE","DESCENT"}:new String[]{"01 POSITION","02 RELEASE","03 DESCENT"};int slot=w/3;
        for(int i=0;i<3;i++){int color=phase==4?EDGE:i<phase?BLUE:i==phase?GOLD:EDGE;
            g.fill(x+i*slot,y,x+(i+1)*slot-5,y+3,EDGE);
            if(i<=phase&&phase!=4)g.fill(x+i*slot,y,x+i*slot+(int)((slot-5)*(i<phase?1:p)),y+3,color);
            fit(g,labels[i],x+i*slot,y+8,slot-8,color);
        }
    }
}
