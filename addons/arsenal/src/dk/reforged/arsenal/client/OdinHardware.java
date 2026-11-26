package dk.reforged.arsenal.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.Util;
import java.util.function.IntConsumer;
import static dk.reforged.arsenal.client.MilitaryUi.*;

/** Recessed metal controls, scoped to Odin. No changes to the other consoles. */
final class OdinHardware {
    private OdinHardware(){}
    static void screw(GuiGraphics g,int x,int y){g.fill(x-1,y-1,x+2,y+2,0xff8c968a);g.hLine(x-1,x+1,y,0xff2b312d);}
    static void bezel(GuiGraphics g,int x,int y,int w,int h){
        g.fill(x,y,x+w,y+h,0xff0c100d);g.renderOutline(x,y,w,h,0xff727b70);
        g.hLine(x+1,x+w-2,y+1,0xffa1a796);g.vLine(x+1,y+1,y+h-2,0xff858e7e);
        g.hLine(x+1,x+w-2,y+h-2,0xff252c25);g.vLine(x+w-2,y+1,y+h-2,0xff252c25);
    }
    static final class Key extends Action {
        private boolean pressed;private int key=-1;private float depth;private long previous;
        Key(int x,int y,int w,int h,String text,Runnable action){super(x,y,w,h,text,action);}
        boolean depressed(){return pressed;}
        @Override public void onClick(double x,double y){pressed=true;}
        @Override public boolean mouseReleased(double x,double y,int button){
            if(button!=0||!pressed||key!=-1)return false;pressed=false;
            if(active&&visible&&isMouseOver(x,y))onPress();return true;
        }
        @Override public boolean keyPressed(int code,int scan,int mods){
            if(!active||!visible||!isFocused())return false;
            if(code==32||code==257||code==335){if(!pressed){pressed=true;key=code;}return true;}return false;
        }
        @Override public boolean keyReleased(int code,int scan,int mods){
            if(code!=key)return false;boolean perform=pressed&&active&&visible&&isFocused();pressed=false;key=-1;if(perform)onPress();return true;
        }
        @Override public void setFocused(boolean focused){super.setFocused(focused);if(!focused){pressed=false;key=-1;}}
        @Override public void renderWidget(GuiGraphics g,int mx,int my,float pt){
            long time=Util.getMillis();float dt=previous==0?0:Math.min(100,time-previous);previous=time;
            boolean over=isMouseOver(mx,my);if(!active){pressed=false;key=-1;}
            depth=net.minecraft.util.Mth.approach(depth,pressed?2.5f:0,dt/35f);
            int x=getX(),y=getY(),w=getWidth(),h=getHeight();bezel(g,x,y,w,h);
            int d=Math.round(depth),cx=x+4,cy=y+3+d,cw=w-8,ch=h-8;
            g.fill(cx,cy+3,cx+cw,cy+ch+3,0xff060906);
            int face=!active?0xff31372f:danger?pressed?0xff8a302a:over||isFocused()?0xffc45c48:0xffa74234:pressed?0xff424b3c:over||isFocused()?0xff626c54:0xff4c5744;
            g.fill(cx,cy,cx+cw,cy+ch,face);
            g.hLine(cx,cx+cw-1,cy,active?(danger?0xffe68a68:0xff9fa68c):EDGE);
            g.hLine(cx,cx+cw-1,cy+ch-1,danger?0xff63221c:0xff283025);g.vLine(cx+cw-1,cy,cy+ch-1,0xff242a23);
            screw(g,x+2,y+h-4);screw(g,x+w-3,y+h-4);
            if(danger){g.fill(cx+5,cy+ch/2-2,cx+9,cy+ch/2+2,active?0xffffc57a:0xff503c2c);g.fill(cx+5,cy+ch/2-2,cx+8,cy+ch/2-1,0xffffe3b0);}
            String label=font().plainSubstrByWidth(getMessage().getString(),cw-(danger?30:8));
            text(g,label,cx+(cw-font().width(label))/2,cy+(ch-8)/2,active?LIGHT:DIM);
            if(isFocused())g.renderOutline(x-1,y-1,w+2,h+2,ACCENT);
        }
    }
    static final class Fader extends Slider {
        Fader(int x,int y,int w,String label,int min,int max,int current,IntConsumer consumer){super(x,y,w,label,min,max,current,consumer);}
        @Override public void renderWidget(GuiGraphics g,int mx,int my,float pt){
            int x=getX(),y=getY(),w=getWidth();text(g,getMessage().getString(),x,y+1,active?LIGHT:DIM);
            g.fill(x,y+16,x+w,y+22,0xff070b08);g.hLine(x,x+w-1,y+15,0xff4f594b);g.hLine(x,x+w-1,y+22,0xff78816d);
            for(int i=0;i<=10;i++){int px=x+i*(w-1)/10;g.vLine(px,y+12,y+14,EDGE);}
            int knob=x+(int)Math.round(value*(w-10));g.fill(x+1,y+18,knob+5,y+20,0xffb69a61);
            g.fill(knob+1,y+13,knob+11,y+26,0xff070b08);g.fill(knob,y+11,knob+10,y+24,active?0xffa9ae96:EDGE);
            g.hLine(knob,knob+9,y+11,0xffe0dfc6);g.vLine(knob+9,y+11,y+23,0xff505b4b);
            for(int grip=0;grip<3;grip++)g.hLine(knob+2,knob+7,y+15+grip*3,0xff5b6553);
            if(isFocused())g.renderOutline(x-1,y-1,w+2,28,ACCENT);
        }
    }
    /** A local deliberate-action hold; Incoming still authorizes the resulting order. */
    static final class HoldKey extends Action {
        private final java.util.function.LongSupplier clock;
        private boolean held,fired;private int key=-1;private long began;
        HoldKey(int x,int y,int w,int h,Runnable action){this(x,y,w,h,action,Util::getMillis);}
        HoldKey(int x,int y,int w,int h,Runnable action,java.util.function.LongSupplier clock){
            super(x,y,w,h,"HOLD TO REQUEST / 3 SECONDS",action);this.clock=clock;
        }
        boolean depressed(){return held;}
        double progress(){return held?Math.clamp((clock.getAsLong()-began)/3000d,0,1):0;}
        void cancel(){held=false;}
        private void begin(){if(!held&&!fired&&active&&visible){began=clock.getAsLong();held=true;}}
        @Override public void onClick(double x,double y){begin();}
        @Override public boolean mouseReleased(double x,double y,int button){
            if(button!=0||key!=-1)return false;boolean was=held;cancel();fired=false;return was;
        }
        @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
            if(button!=0||key!=-1||!held)return false;if(!isMouseOver(x,y))cancel();return true;
        }
        @Override public boolean keyPressed(int code,int scan,int mods){
            if(!active||!visible||!isFocused()||(code!=32&&code!=257&&code!=335))return false;
            if(key==-1){key=code;begin();}return true;
        }
        @Override public boolean keyReleased(int code,int scan,int mods){
            if(code!=key)return false;cancel();key=-1;fired=false;return true;
        }
        @Override public void setFocused(boolean on){super.setFocused(on);if(!on)cancel();}
        void tick(boolean windowActive){
            if(!active||!visible||!isFocused()||!windowActive){cancel();return;}
            if(held&&progress()>=1){held=false;fired=true;onPress();}
        }
        private static void disc(GuiGraphics g,int x,int y,int radius,int color){
            for(int dy=-radius;dy<=radius;dy++){int dx=(int)Math.sqrt(radius*radius-dy*dy);g.fill(x-dx,y+dy,x+dx+1,y+dy+1,color);}
        }
        @Override public void renderWidget(GuiGraphics g,int mx,int my,float pt){
            int x=getX(),y=getY(),w=getWidth(),h=getHeight();bezel(g,x,y,w,h);g.fill(x+3,y+3,x+w-3,y+h-3,0xff30382b);
            screw(g,x+5,y+5);screw(g,x+w-6,y+5);screw(g,x+5,y+h-6);screw(g,x+w-6,y+h-6);
            int cx=x+34,cy=y+h/2;disc(g,cx,cy,27,0xff090e0b);disc(g,cx,cy,24,0xff65705a);disc(g,cx,cy,22,0xff11180f);
            int press=held?2:0;disc(g,cx,cy+3,20,0xff391913);disc(g,cx,cy-1+press,20,active?0xffdf8157:0xff727560);
            disc(g,cx,cy-1+press,18,active?(held?0xffa43c2e:0xffbf4c37):0xff4b5142);
            double p=progress();int lit=(int)Math.floor(p*24);
            for(int i=0;i<24;i++){double a=-Math.PI/2+i*Math.PI/12;int px=cx+(int)Math.round(Math.cos(a)*26),py=cy+(int)Math.round(Math.sin(a)*26);
                g.fill(px-1,py-1,px+2,py+2,i<lit?0xffffd480:0xff67724f);}
            text(g,"ODIN",cx-font().width("ODIN")/2,cy-5+press,active?0xffffecce:DIM);
            int tx=x+70;fit(g,!active?"SELECT A TARGET":held?"HOLD ACTIVE":"REQUEST STRIKE",tx,y+9,w-80,held?0xffffd480:LIGHT);
            String timer=String.format(java.util.Locale.ROOT,"%.1f s",3*(1-p));
            text(g,timer,tx,y+23,active?ACCENT:DIM);fit(g,held?"RELEASE TO CANCEL":"HOLD FOR 3 SECONDS",tx+39,y+24,w-119,DIM);
            int span=w-82;for(int i=0;i<20;i++){int sx=tx+i*span/20;g.fill(sx,y+h-17,sx+Math.max(2,span/20-2),y+h-9,i<(int)(p*20)?ACCENT:0xff10170f);}
            if(isFocused())g.renderOutline(x-1,y-1,w+2,h+2,ACCENT);
        }
    }
}
