package dk.reforged.arsenal.client;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import com.mojang.math.Axis;
import dk.reforged.arsenal.TacticalNuke;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import ua.zentix.incoming.net.S2C;
import ua.zentix.incoming.nuclear.model.ImpactPreview;
import ua.zentix.incoming.client.hud.HudDraw;
import ua.zentix.incoming.util.Wind;
import static dk.reforged.arsenal.client.MilitaryUi.*;

/** Instrument-style presentation. Incoming owns inputs, hold ticks, review UUID and launch. */
public final class NuclearReviewStyle {
    private static final int METAL=0xff394136, BLACK=0xff0b100d, GREEN=0xff9ab879;
    private NuclearReviewStyle(){}
    public record Layout(float scale,int x,int y,int w,int h) {
        public int bodyY(){return y+48;}
        public int bodyH(){return 400;}
        public int leftW(){return 208;}
        public int plotX(){return x+220;}
        public int plotW(){return 388;}
        public int controlX(){return x+620;}
        public int controlW(){return 280;}
        public int launchX(){return controlX()+12;}
        public int launchY(){return bodyY()+232;}
        public int launchW(){return controlW()-24;}
        public int launchH(){return 112;}
        public int keyY(){return bodyY()+123;}
        public int keyH(){return 90;}
        public int buttonY(){return y+h-30;}
        public int px(int value){return Math.round(value*scale);}
    }
    public static Layout layout(int width,int height){
        float s=Math.min(1f,Math.min(width/924f,height/524f));
        return new Layout(s,Math.round((width/s-900)/2),Math.round((height/s-500)/2),900,500);
    }
    public static String holdLabel(boolean holding,int held){
        if(!holding)return "HOLD TO LAUNCH / 3 SECONDS";
        if(held>=60)return "CONFIRMING STRIKE...";
        return String.format(Locale.ROOT,"HOLD TO LAUNCH / %.1f s",Math.max(0,60-held)/20.0);
    }
    public static String timerText(boolean holding,int held){return String.format(Locale.ROOT,"%04.1f",holding?Math.max(0,60-held)/20.0:3.0);}
    /** Elapsed-time easing; animation duration is independent of frame rate. */
    public static final class Transition {
        private final long duration;private long started;private float from,target;
        public Transition(long duration){this.duration=duration;}
        public float at(long now){float t=Math.max(0,Math.min(1,(now-started)/(float)duration));return from+(target-from)*t*t*(3-2*t);}
        public void target(float value,long now){if(value!=target){from=at(now);target=value;started=now;}}
        public void reset(){from=target=0;started=0;}
    }
    private static void bolt(GuiGraphics g,int x,int y){g.fill(x-2,y-2,x+3,y+3,METAL);g.fill(x-1,y-1,x+2,y+2,0xff6f7861);g.hLine(x-1,x+1,y,BLACK);}
    private static void plate(GuiGraphics g,int x,int y,int w,int h,String title){
        panel(g,x,y,w,h,title);g.hLine(x+2,x+w-3,y+1,0xff778065);g.vLine(x+1,y+1,y+h-2,0xff454f3d);
        bolt(g,x+w-10,y+11);g.hLine(x+2,x+w-3,y+h-2,BLACK);
    }
    private static void disc(GuiGraphics g,int cx,int cy,int radius,int color){
        for(int dy=-radius;dy<=radius;dy++){int dx=(int)Math.sqrt(radius*radius-dy*dy);g.fill(cx-dx,cy+dy,cx+dx+1,cy+dy+1,color);}
    }
    private static void ring(GuiGraphics g,int cx,int cy,double radius,int color){
        // Scanline outline: ordinary batched GUI fills, no shader or per-segment transforms.
        double outer=radius+.6,inner=Math.max(0,radius-.6);
        for(int dy=-(int)Math.ceil(outer);dy<=(int)Math.ceil(outer);dy++){
            if(Math.abs(dy)>outer)continue;
            int a=(int)Math.round(Math.sqrt(outer*outer-dy*dy)),b=(int)Math.round(Math.sqrt(Math.max(0,inner*inner-dy*dy)));
            if(b==0)g.fill(cx-a,cy+dy,cx+a+1,cy+dy+1,color);
            else {g.fill(cx-a,cy+dy,cx-b+1,cy+dy+1,color);g.fill(cx+b,cy+dy,cx+a+1,cy+dy+1,color);}
        }
    }
    private static void lamp(GuiGraphics g,int x,int y,boolean on,int color,String label){
        disc(g,x+3,y+4,4,BLACK);disc(g,x+3,y+4,2,on?color:METAL);if(on)g.fill(x+2,y+2,x+4,y+3,0xffe5ead3);text(g,label,x+16,y,on?LIGHT:DIM);
    }
    private static void digital(GuiGraphics g,String value,int x,int y,int height,int color){
        int w=height*6/11,t=Math.max(2,height/12),gap=5;int[] masks={63,6,91,79,102,109,125,7,127,111};
        for(char c:value.toCharArray()){
            if(c=='.'){g.fill(x,y+height-t,x+t,y+height,color);x+=t+gap;continue;}
            int mask=c>='0'&&c<='9'?masks[c-'0']:0;
            int[][] seg={{t,0,w-t,t},{w-t,t,w,height/2},{w-t,height/2,w,height-t},{t,height-t,w-t,height},{0,height/2,t,height-t},{0,t,t,height/2},{t,height/2-t/2,w-t,height/2+t/2}};
            for(int i=0;i<7;i++){var r=seg[i];g.fill(x+r[0],y+r[1],x+r[2],y+r[3],(mask&(1<<i))!=0?color:0xff202b20);}x+=w+gap;
        }
    }
    public static final class KeyButton extends Button {
        private final Layout layout;private final Transition turn=new Transition(360_000_000L);
        private boolean armed,keyDown;
        public KeyButton(Layout l,Runnable action){
            super(l.px(l.launchX()),l.px(l.keyY()),l.px(l.launchX()+l.launchW())-l.px(l.launchX()),
                l.px(l.keyY()+l.keyH())-l.px(l.keyY()),Component.literal("TURN KEY TO ARM"),b->action.run(),DEFAULT_NARRATION);layout=l;
        }
        public boolean isArmed(){return armed;}
        public boolean isArmedReady(){return armed&&turn.at(System.nanoTime())>=1;}
        public void releaseKeyLatch(){keyDown=false;}
        public void disarm(){armed=false;keyDown=false;turn.reset();setMessage(Component.literal("TURN KEY TO ARM"));}
        @Override public void onPress(){armed=!armed;turn.target(armed?1:0,System.nanoTime());setMessage(Component.literal(armed?"TURN KEY TO SAFE":"TURN KEY TO ARM"));super.onPress();}
        @Override public boolean keyPressed(int key,int scan,int modifiers){
            if(key==257||key==32){if(keyDown)return true;keyDown=true;}return super.keyPressed(key,scan,modifiers);
        }
        @Override public boolean keyReleased(int key,int scan,int modifiers){if(key==257||key==32)keyDown=false;return super.keyReleased(key,scan,modifiers);}
        @Override public void setFocused(boolean focused){super.setFocused(focused);if(!focused)keyDown=false;}
        @Override public void renderWidget(GuiGraphics g,int mx,int my,float partial){
            isHovered=isMouseOver(mx,my);float s=layout.scale(),angle=turn.at(System.nanoTime())*90;int w=Math.round(getWidth()/s),h=Math.round(getHeight()/s);
            g.pose().pushPose();g.pose().translate(getX(),getY(),0);g.pose().scale(s,s,1);
            try{
                g.fill(0,0,w,h,INSET);g.renderOutline(0,0,w,h,isHoveredOrFocused()?ACCENT:EDGE);bolt(g,8,8);bolt(g,w-9,h-9);
                int cx=47,cy=49;disc(g,cx,cy+2,29,BLACK);disc(g,cx,cy,27,0xff72796a);ring(g,cx,cy,24,0xffadb09b);disc(g,cx,cy,21,0xff343e34);ring(g,cx,cy,16,BLACK);
                text(g,"SAFE",cx-12,9,!armed?GREEN:DIM);text(g,"ARM",cx+31,44,armed?ACCENT:DIM);
                // Fixed detents are exactly a quarter-turn apart; the outer bezel never moves.
                g.fill(cx-1,cy-30,cx+2,cy-26,!armed?ACCENT:EDGE);g.fill(cx+26,cy-1,cx+30,cy+2,armed?ACCENT:EDGE);
                g.pose().pushPose();g.pose().translate(cx,cy,0);g.pose().mulPose(Axis.ZP.rotationDegrees(angle));
                // End-on view of an inserted key: the bow is centred over its shaft.
                // Plug, slot and rigid bow share ONE pivot/rotation, so the handle turns
                // vertically to horizontally instead of orbiting or bending around the lock.
                disc(g,0,0,17,0xff8c9183);ring(g,0,0,16,0xffc0c1ac);g.fill(-3,-12,4,13,BLACK);
                disc(g,0,0,7,0xff494d42);g.fill(-5,-19,11,22,BLACK); // raised bow's depth shadow
                g.fill(-9,-17,10,18,0xff596366);g.fill(-7,-20,8,21,0xff596366);
                g.fill(-7,-17,7,17,0xff7d2f32);g.fill(-5,-19,5,19,0xff7d2f32);
                g.hLine(-4,4,-18,0xffc7cecb);g.vLine(-6,-16,16,0xffaab4b2);
                g.fill(-3,-12,3,12,BLACK);g.hLine(-3,2,12,0xff9da7a5);
                g.fill(-5,-2,5,3,0xff672a2e);g.hLine(-4,4,-2,0xffae5552);
                g.fill(-2,-23,3,-20,0xffd0d6d1);g.pose().popPose();
                text(g,"NUCLEAR KEY",103,16,LIGHT);lamp(g,103,35,armed,ACCENT,armed?"ARMED":"SAFE");
                text(g,armed?"CLICK TO DISARM":"CLICK TO ARM",103,56,armed?ACCENT:DIM);
                text(g,"1 / TURN 90 DEG",103,73,DIM);
            }finally{g.pose().popPose();}
        }
    }
    public static final class ReviewButton extends Button {
        private final Layout layout;private final boolean launch;private final IntSupplier held;private final BooleanSupplier holding,armed;
        private final Transition press=new Transition(180_000_000L);
        public ReviewButton(Layout l,int x,int width,boolean launch,Runnable action,BooleanSupplier holding,IntSupplier held,BooleanSupplier armed){
            super(l.px(x),l.px(launch?l.launchY():l.buttonY()),l.px(x+width)-l.px(x),
                l.px((launch?l.launchY():l.buttonY())+(launch?l.launchH():30))-l.px(launch?l.launchY():l.buttonY()),
                Component.literal(launch?holdLabel(false,0):"CANCEL / RETURN"),b->action.run(),DEFAULT_NARRATION);
            this.layout=l;this.launch=launch;this.held=held;this.holding=holding;this.armed=armed;
        }
        @Override public void renderWidget(GuiGraphics g,int mx,int my,float partial){
            isHovered=isMouseOver(mx,my);boolean hover=isHoveredOrFocused(),down=launch&&holding.getAsBoolean(),ready=armed.getAsBoolean();
            long now=System.nanoTime();press.target(down?1:0,now);float depression=press.at(now);
            if(launch)setMessage(Component.literal(ready?holdLabel(down,held.getAsInt()):"TURN KEY TO ARM BEFORE HOLDING TO LAUNCH"));
            float s=layout.scale();int w=Math.round(getWidth()/s),h=Math.round(getHeight()/s);
            g.pose().pushPose();g.pose().translate(getX(),getY(),0);g.pose().scale(s,s,1);
            try{
                g.fill(0,0,w,h,hover?0xff343c2d:0xff252d23);g.renderOutline(0,0,w,h,hover?ACCENT:EDGE);g.hLine(2,w-3,2,0xff687158);g.hLine(2,w-3,h-3,BLACK);
                if(!launch){text(g,"<  CANCEL / RETURN",12,11,LIGHT);return;}
                // The complete outlined button housing is the native hit target.
                for(int i=4;i<w-4;i+=12)g.fill(i,4,Math.min(i+6,w-4),7,0xff84784b);
                int cx=52,cy=53+Math.round(depression*8),radius=35-Math.round(depression*2);
                // The lamp carrier is fixed outside the cap's complete travel envelope.
                disc(g,cx,60,48,0xff424c3c);ring(g,cx,60,48,0xff7d876e);disc(g,cx,60,44,BLACK);
                disc(g,cx,63,44,BLACK);disc(g,cx,60,42,0xff646c58);disc(g,cx,61,38,BLACK);
                disc(g,cx,63,35,ready?0xff60271f:0xff37372b);disc(g,cx,cy,radius,!ready?0xff635c43:down?0xffb9442b:hover?0xffcf5036:0xffa23e2d);
                ring(g,cx,cy,radius-3,!ready?EDGE:down?0xffffab5b:0xffe78153);g.hLine(cx-14,cx+14,cy-21,ready?0xffdb7650:EDGE);
                text(g,ready?"LAUNCH":"LOCKED",cx-font().width(ready?"LAUNCH":"LOCKED")/2,cy-3,ready?0xffffe2bc:DIM);
                // A segmented ring fills from native held ticks, with a small moving lead light.
                int lit=down?Math.min(24,Math.max(0,held.getAsInt())*24/60):0;
                for(int i=0;i<24;i++){
                    double a=-Math.PI/2+i*Math.PI*2/24;int sx=cx+(int)Math.round(Math.cos(a)*46),sy=60+(int)Math.round(Math.sin(a)*46);
                    disc(g,sx,sy,2,BLACK);g.fill(sx-1,sy-1,sx+2,sy+2,i<lit?(i==lit-1?0xffffe2a3:0xffe49843):0xff657153);
                    if(i<lit)g.fill(sx-1,sy-1,sx+1,sy,0xffffefbe);
                }
                text(g,!ready?"KEY REQUIRED":down?"HOLD ACTIVE":"PRESS & HOLD",102,24,down?ACCENT:LIGHT);text(g,!ready?"TURN KEY TO ARM":held.getAsInt()>=60?"CONFIRMING...":"3 SECOND CONFIRM",102,40,DIM);
                int progress=down?Math.min(20,Math.max(0,held.getAsInt())/3):0;
                for(int i=0;i<20;i++)g.fill(102+i*6,59,106+i*6,69,i<progress?ACCENT:BLACK);
                text(g,down?"RELEASE TO CANCEL":"2 / HOLD TO LAUNCH",102,81,DIM);bolt(g,10,101);bolt(g,w-10,101);
            }finally{g.pose().popPose();}
        }
    }
    private static String burst(S2C.NuclearReview review,ImpactPreview preview){
        return Component.translatable(!review.order().loadout().weapon().spec().warhead().chooseBurst()?"incoming.nuke.preview.buried":preview.air()?"incoming.nuke.preview.air":"incoming.nuke.preview.ground",ImpactPreview.distance(preview.height())).getString();
    }
    private static void payload(GuiGraphics g,Layout l,S2C.NuclearReview review,ImpactPreview preview){
        int x=l.x(),y=l.bodyY(),w=l.leftW();var load=review.order().loadout();plate(g,x,y,w,172,"01 / PAYLOAD");g.fill(x+12,y+36,x+64,y+88,BLACK);g.renderOutline(x+12,y+36,52,52,EDGE);
        if(TacticalNuke.is(load))TacticalIcon.draw(g,x+16,y+40,44);else item(g,ammo(load.weapon()),x+16,y+40,44);
        wrap(g,TacticalNuke.name(load).getString(),x+76,y+38,w-88,LIGHT);text(g,ImpactPreview.yieldText(load.nuke().yieldKt()),x+76,y+69,ACCENT);
        g.hLine(x+12,x+w-13,y+101,EDGE);text(g,"BURST PROFILE",x+12,y+112,DIM);wrap(g,burst(review,preview),x+12,y+127,w-24,LIGHT);text(g,"NUCLEAR / REVIEW REQUIRED",x+12,y+154,0xffc48366);
    }
    private static void target(GuiGraphics g,Layout l,S2C.NuclearReview review){
        var mc=Minecraft.getInstance();int x=l.x(),y=l.bodyY()+184,w=l.leftW();plate(g,x,y,w,216,"TARGET SOLUTION");String[] axes={"X","Y","Z"};double[] values={review.target().x,review.target().y,review.target().z};
        for(int i=0;i<3;i++){int ry=y+34+i*23;g.fill(x+12,ry-4,x+w-12,ry+15,INSET);text(g,axes[i],x+19,ry,ACCENT);text(g,String.format(Locale.ROOT,"%.0f",values[i]),x+43,ry,LIGHT);}
        text(g,"YOUR DISTANCE",x+12,y+111,DIM);text(g,mc.player==null?"--":ImpactPreview.distance(mc.player.position().distanceTo(review.target())),x+12,y+126,ACCENT);g.hLine(x+12,x+w-13,y+145,EDGE);text(g,"WIND DIRECTION",x+12,y+158,DIM);
        if(mc.level!=null){Wind wind=Wind.at(mc.level.getGameTime());int cx=x+w-36,cy=y+180;ring(g,cx,cy,19,EDGE);g.hLine(cx-16,cx+16,cy,0xff30392c);g.vLine(cx,cy-16,cy+16,0xff30392c);
            float tx=cx+(float)wind.x()*15,ty=cy+(float)wind.z()*15;HudDraw.haloLine(g,cx,cy,tx,ty,1,0xff81ccdd);
            for(int sign:new int[]{-1,1})HudDraw.haloLine(g,tx,ty,tx-(float)wind.x()*6+sign*(float)wind.z()*4,ty-(float)wind.z()*6-sign*(float)wind.x()*4,1,0xff81ccdd);
            int bearing=Math.floorMod((int)Math.round(Math.toDegrees(Math.atan2(wind.x(),-wind.z()))),360);text(g,String.format(Locale.ROOT,"%03d DEG",bearing),x+12,y+179,LIGHT);
        }else text(g,"--",x+12,y+179,DIM);
        text(g,"Ground Y may be estimated.",x+12,y+201,DIM);
    }
    private static String effectLabel(String key){return switch(key){case "ball_air","ball_ground"->"Fireball";case "psi5"->"Strong blast / 5 psi";case "psi1"->"Blast / 1 psi";case "glass"->"Glass / 0.5 psi";case "burn"->"Thermal / 1st-degree";default->key;};}
    private static void effects(GuiGraphics g,Layout l,S2C.NuclearReview review,ImpactPreview preview,boolean full){
        int x=l.plotX(),y=l.bodyY(),w=l.plotW();plate(g,x,y,w,232,"02 / IMPACT PLOT");
        NuclearImpactPlot.draw(g,x,y,w,review,preview,full);double max=NuclearImpactPlot.extent(preview);
        int by=y+244;plate(g,x,by,w,156,"ESTIMATED EFFECTS");int row=by+32;
        for(var c:preview.contours()){g.fill(x+11,row-1,x+14,row+9,c.color());text(g,effectLabel(c.key()),x+22,row,LIGHT);int bx=x+w-133;g.fill(bx,row+2,bx+58,row+5,BLACK);g.fill(bx,row+2,bx+Math.max(1,(int)(58*c.radius()/max)),row+5,c.color());String radius=ImpactPreview.distance(c.radius());text(g,radius,x+w-12-font().width(radius),row,c.color());row+=20;}
        text(g,"Flat-ground estimate / terrain and shelter matter.",x+12,by+139,DIM);
    }
    private static void control(GuiGraphics g,Layout l,boolean holding,int held,boolean inputReady,boolean armed,boolean ready){
        int x=l.controlX(),y=l.bodyY(),w=l.controlW();plate(g,x,y,w,l.bodyH(),"03 / LAUNCH CONTROL");
        text(g,"CONFIRMATION TIMER",x+15,y+34,DIM);g.fill(x+12,y+49,x+w-12,y+113,BLACK);g.renderOutline(x+12,y+49,w-24,64,EDGE);
        text(g,"T-",x+26,y+77,DIM);digital(g,timerText(holding,held),x+77,y+59,44,held>=60?GREEN:holding?0xffffc664:0xffb7c78e);text(g,"SEC",x+w-44,y+91,DIM);
        lamp(g,x+17,y+220,ready&&inputReady,holding?ACCENT:GREEN,!armed?"TURN THE KEY TO ARM":!ready?"TURNING KEY...":!inputReady?"RELEASE KEY / THEN HOLD":held>=62?"WAITING FOR SERVER":holding?"HOLD IN PROGRESS":"ARMED / READY TO HOLD");
        text(g,"MOUSE  /  SPACE  /  ENTER",x+16,y+360,LIGHT);wrap(g,"Release the input to reset the timer.",x+16,y+378,w-32,DIM);
    }
    public static void draw(GuiGraphics g,int width,int height,S2C.NuclearReview review,ImpactPreview preview,boolean holding,int held,boolean inputReady,boolean armed,boolean ready,boolean full){
        var l=layout(width,height);g.fill(0,0,width,height,BG);g.pose().pushPose();g.pose().scale(l.scale(),l.scale(),1);
        try{plate(g,l.x(),l.y(),l.w(),36,"");text(g,"+ INCOMING  /  LAUNCH CONTROL",l.x()+12,l.y()+13,ACCENT);
            String mode=TacticalNuke.is(review.order().loadout())?"TACTICAL / STRIKE REVIEW":"NUCLEAR / STRIKE REVIEW";text(g,mode,l.x()+l.w()-font().width(mode)-28,l.y()+13,0xffda8b72);
            payload(g,l,review,preview);target(g,l,review);effects(g,l,review,preview,full);control(g,l,holding,held,inputReady,armed,ready);g.hLine(l.x(),l.x()+l.w()-1,l.y()+458,EDGE);
            String ref="REVIEW "+review.id().toString().substring(0,8).toUpperCase(Locale.ROOT);text(g,ref,l.x()+162,l.buttonY()+11,DIM);String note="3-second hold confirmation / release cancels";text(g,note,l.x()+l.w()-font().width(note),l.buttonY()+11,DIM);
        }finally{g.pose().popPose();}
    }
}
