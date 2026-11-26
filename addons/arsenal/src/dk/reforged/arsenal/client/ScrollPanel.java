package dk.reforged.arsenal.client;

import java.util.*;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.events.*;
import net.minecraft.client.gui.narration.*;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import static dk.reforged.arsenal.client.MilitaryUi.*;

/** A clipped, independently scrollable group. Child positions remain in screen coordinates. */
public final class ScrollPanel extends AbstractContainerEventHandler implements Renderable,NarratableEntry {
    public final int x,y,width,height;
    private final List<AbstractWidget> widgets=new ArrayList<>();
    private final List<Integer> offsets=new ArrayList<>();
    private final String title;
    private int contentHeight,scroll;
    private boolean scrollbarDrag;
    public BiConsumer<GuiGraphics,Integer> decoration=(g,top)->{};
    public ScrollPanel(int x,int y,int width,int height,String title){this.x=x;this.y=y;this.width=width;this.height=height;this.title=title;}
    public <T extends AbstractWidget>T add(T widget,int offset){widgets.add(widget);offsets.add(offset);widget.setY(y+offset-scroll);contentHeight=Math.max(contentHeight,offset+widget.getHeight()+2);return widget;}
    public void contentHeight(int height){contentHeight=Math.max(contentHeight,height);setScroll(scroll);}
    public int scroll(){return scroll;}
    public int maxScroll(){return Math.max(0,contentHeight-height);}
    public void setScroll(int value){scroll=Math.max(0,Math.min(maxScroll(),value));for(int i=0;i<widgets.size();i++)widgets.get(i).setY(y+offsets.get(i)-scroll);}
    public boolean contains(double mx,double my){return mx>=x&&mx<x+width&&my>=y&&my<y+height;}
    @Override public boolean isMouseOver(double mx,double my){return contains(mx,my);}
    public boolean visible(AbstractWidget w){return w.visible&&w.getBottom()>y&&w.getY()<y+height;}
    public List<AbstractWidget> children(){return widgets;}
    public ScreenRectangle getRectangle(){return new ScreenRectangle(x,y,width,height);}
    @Override public void render(GuiGraphics g,int mx,int my,float pt){
        scissor(g,x,y,x+width,y+height);
        try{
            decoration.accept(g,y-scroll);boolean inside=contains(mx,my);
            for(var w:widgets){
                if(visible(w))w.render(g,inside?mx:-1000,inside?my:-1000,pt);
                else if(w instanceof HoverState hover)hover.clearHover();
            }
        }finally{g.disableScissor();}
        if(maxScroll()>0){
            g.fill(x+width-5,y,x+width-1,y+height,INSET);int thumb=thumbHeight();int top=y+(int)Math.round((height-thumb)*(double)scroll/maxScroll());
            g.fill(x+width-5,top,x+width-1,top+thumb,scrollbarDrag?ACCENT:EDGE);
        }
    }
    private int thumbHeight(){return Math.max(14,height*height/Math.max(height,contentHeight));}
    private void dragThumb(double my){int thumb=thumbHeight();setScroll((int)Math.round((my-y-thumb/2.0)/Math.max(1,height-thumb)*maxScroll()));}
    @Override public boolean mouseClicked(double mx,double my,int b){
        if(!contains(mx,my))return false;
        if(b==0&&maxScroll()>0&&mx>=x+width-8){scrollbarDrag=true;setDragging(true);dragThumb(my);return true;}
        super.mouseClicked(mx,my,b);return true;
    }
    @Override public boolean mouseReleased(double mx,double my,int b){
        boolean handled=scrollbarDrag||isDragging();scrollbarDrag=false;setDragging(false);
        if(getFocused()!=null)handled=getFocused().mouseReleased(mx,my,b)||handled;
        return handled;
    }
    @Override public boolean mouseDragged(double mx,double my,int b,double dx,double dy){
        if(scrollbarDrag){dragThumb(my);return true;}
        return super.mouseDragged(mx,my,b,dx,dy);
    }
    @Override public boolean mouseScrolled(double mx,double my,double sx,double sy){
        if(!contains(mx,my))return false;setScroll(scroll-(int)Math.round(sy*28));return true;
    }
    @Override public void setFocused(GuiEventListener child){
        super.setFocused(child);
        if(child instanceof AbstractWidget w){if(w.getY()<y)setScroll(scroll+w.getY()-y);else if(w.getBottom()>y+height)setScroll(scroll+w.getBottom()-y-height);}
    }
    public NarrationPriority narrationPriority(){return getFocused()!=null?NarrationPriority.FOCUSED:NarrationPriority.NONE;}
    public void updateNarration(NarrationElementOutput out){out.add(NarratedElementType.TITLE,Component.literal(title));if(getFocused() instanceof NarratableEntry entry)entry.updateNarration(out.nest());}
}
