package dk.reforged.arsenal.client;

import java.util.function.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import ua.zentix.incoming.strike.WeaponType;

public final class MilitaryUi {
    public static final int BG=0xff101410,PANEL=0xff1b211c,INSET=0xff111812,EDGE=0xff59604b,
        LIGHT=0xffe2dfcd,DIM=0xffa3ac92,ACCENT=0xffd2b477,OLIVE=0xff414b31,RED=0xff973d32;
    public static Font font(){return Minecraft.getInstance().font;}
    public static void panel(GuiGraphics g,int x,int y,int w,int h,String title){
        g.fill(x,y,x+w,y+h,PANEL);g.renderOutline(x,y,w,h,EDGE);
        if(!title.isEmpty()){g.fill(x+1,y+1,x+w-1,y+22,0xff2c3426);text(g,title,x+8,y+7,ACCENT);g.hLine(x+1,x+w-2,y+22,EDGE);}
    }
    public static void text(GuiGraphics g,String s,int x,int y,int color){g.drawString(font(),s,x,y,color,false);}
    public static void fit(GuiGraphics g,String s,int x,int y,int w,int color){text(g,font().plainSubstrByWidth(s,w),x,y,color);}
    public static void scissor(GuiGraphics g,int x,int y,int right,int bottom){
        var matrix=g.pose().last().pose();var a=matrix.transformPosition(new org.joml.Vector3f(x,y,0));var b=matrix.transformPosition(new org.joml.Vector3f(right,bottom,0));
        g.enableScissor((int)Math.floor(a.x),(int)Math.floor(a.y),(int)Math.ceil(b.x),(int)Math.ceil(b.y));
    }
    /** Widget bounds use layout coordinates; GuiGraphics scissors use transformed GUI coordinates. */
    private static boolean hovered(GuiGraphics g,AbstractWidget widget,int mx,int my){
        if(!widget.visible||mx<widget.getX()||my<widget.getY()||mx>=widget.getRight()||my>=widget.getBottom())return false;
        var point=g.pose().last().pose().transformPosition(new org.joml.Vector3f(mx,my,0));
        return g.containsPointInScissor((int)Math.floor(point.x),(int)Math.floor(point.y));
    }
    public interface HoverState {void clearHover();}
    public static int wrap(GuiGraphics g,String s,int x,int y,int width,int color){
        for(var line:font().split(Component.literal(s),width)){g.drawString(font(),line,x,y,color,false);y+=11;}return y;
    }
    public static void item(GuiGraphics g,ItemStack stack,int x,int y,float size){
        g.pose().pushPose();g.pose().translate(x,y,100);g.pose().scale(size/16,size/16,1);g.renderItem(stack,0,0);g.pose().popPose();
    }
    public static ItemStack ammo(WeaponType w){return w.spec().munition().item().get().getDefaultInstance();}
    public static String name(WeaponType w){return w.getSerializedName().equals("reforged_bunker")?"Bunker":w.displayName().getString();}
    public static class Action extends Button implements HoverState {
        public BooleanSupplier selected=()->false;
        public ItemStack icon=ItemStack.EMPTY;
        public net.minecraft.resources.ResourceLocation iconTexture;
        public boolean danger;
        public Action(int x,int y,int w,int h,String label,Runnable action){
            super(x,y,w,h,Component.literal(label),b->action.run(),DEFAULT_NARRATION);
        }
        public void clearHover(){isHovered=false;}
        @Override public void renderWidget(GuiGraphics g,int mx,int my,float pt){
            isHovered=hovered(g,this,mx,my);
            int x=getX(),y=getY(),w=getWidth(),h=getHeight();boolean on=selected.getAsBoolean();boolean hover=isHoveredOrFocused();
            int fill=!active?INSET:danger?(hover?0xffb54c3b:RED):on?(hover?0xff6c643c:0xff55502f):hover?OLIVE:0xff293027;
            int edge=!active?0xff353b31:on||hover?ACCENT:EDGE;
            g.fill(x,y,x+w,y+h,fill);g.renderOutline(x,y,w,h,edge);g.hLine(x+1,x+w-2,y+1,0x307b8465);
            if(on)g.fill(x,y,x+2,y+h,ACCENT);
            int pad=6;
            if(iconTexture!=null){g.blit(iconTexture,x+5,y+(h-18)/2,18,18,0,0,64,64,64,64);pad=28;}
            else if(!icon.isEmpty()){item(g,icon,x+5,y+(h-18)/2,18);pad=28;}
            String s=font().plainSubstrByWidth(getMessage().getString(),w-pad-5);
            int tx=icon.isEmpty()&&iconTexture==null?x+(w-font().width(s))/2:x+pad;
            text(g,s,tx,y+(h-8)/2,!active?0xff737d68:on?0xffffe2a3:LIGHT);
        }
    }
    public static class Slider extends AbstractSliderButton implements HoverState {
        private final String label;private final int min,max;private final IntConsumer update;private int sent;
        public Slider(int x,int y,int w,String label,int min,int max,int current,IntConsumer update){
            super(x,y,w,26,Component.empty(),(double)(current-min)/(max-min));this.label=label;this.min=min;this.max=max;this.update=update;sent=current;updateMessage();
        }
        public int number(){return min+(int)Math.round(value*(max-min));}
        protected void updateMessage(){setMessage(Component.literal(label+": "+number()));}
        protected void applyValue(){}
        private void commit(){int n=number();if(n!=sent){sent=n;update.accept(n);}}
        public void onRelease(double x,double y){super.onRelease(x,y);commit();}
        public boolean keyPressed(int key,int scan,int mods){boolean b=super.keyPressed(key,scan,mods);if(b)commit();return b;}
        public void clearHover(){isHovered=false;}
        public void renderWidget(GuiGraphics g,int mx,int my,float pt){
            isHovered=hovered(g,this,mx,my);
            int x=getX(),y=getY(),w=getWidth();boolean highlight=active&&isHoveredOrFocused();
            if(highlight)g.fill(x,y,x+w,y+26,0xff293027);
            text(g,getMessage().getString(),x,y+2,!active?DIM:highlight?0xffffe2a3:LIGHT);
            g.fill(x,y+17,x+w,y+21,highlight?0xff8b9473:EDGE);int knob=x+(int)Math.round(value*(w-6));
            int accent=highlight?0xffffdea4:active?ACCENT:DIM;
            g.fill(x,y+17,knob+3,y+21,active?ACCENT:DIM);g.fill(knob,y+14,knob+6,y+24,accent);
            if(active&&isFocused())g.renderOutline(x-1,y-1,w+2,27,ACCENT);
        }
    }
}
