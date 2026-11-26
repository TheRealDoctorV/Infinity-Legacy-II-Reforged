package dk.reforged.arsenal.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import ua.zentix.incoming.client.map.MapProjection;
import ua.zentix.incoming.client.map.TerrainTiles;
import ua.zentix.incoming.client.hud.HudDraw;
import ua.zentix.incoming.net.S2C;
import ua.zentix.incoming.nuclear.model.ImpactPreview;
import static dk.reforged.arsenal.client.MilitaryUi.*;

/** Read-only review map. Shares Incoming's bounded terrain cache and never requests world chunks. */
public final class NuclearImpactPlot {
    private NuclearImpactPlot(){}
    public static final class View { public boolean full; }
    public static double extent(ImpactPreview preview){double max=1;for(var c:preview.contours())max=Math.max(max,c.radius());return max;}
    public static MapProjection projection(int x,int y,int w,S2C.NuclearReview review,ImpactPreview preview,boolean full){
        return new MapProjection(x+w/2.0,y+125,review.target().x,review.target().z,80/(full?extent(preview):Math.min(128,extent(preview))));
    }
    public static final class ViewButton extends Button {
        private final NuclearReviewStyle.Layout layout;private final View view;private final boolean full;
        public ViewButton(NuclearReviewStyle.Layout l,View view,boolean full,Runnable release){
            super(l.px(l.plotX()+l.plotW()-(full?76:132)),l.px(l.bodyY()+3),l.px(52),l.px(16),
                Component.literal(full?"EFFECTS":"TARGET"),b->{release.run();view.full=full;},DEFAULT_NARRATION);
            this.layout=l;this.view=view;this.full=full;
        }
        @Override public void renderWidget(GuiGraphics g,int mx,int my,float pt){
            isHovered=isMouseOver(mx,my);boolean on=view.full==full;
            g.pose().pushPose();g.pose().translate(getX(),getY(),0);g.pose().scale(layout.scale(),layout.scale(),1);
            g.fill(0,0,52,16,on?OLIVE:INSET);g.renderOutline(0,0,52,16,on||isHoveredOrFocused()?ACCENT:EDGE);
            text(g,getMessage().getString(),(52-font().width(getMessage()))/2,4,on?ACCENT:LIGHT);g.pose().popPose();
        }
    }
    private static void label(GuiGraphics g,String s,int x,int y,int color){
        g.fill(x-3,y-2,x+font().width(s)+3,y+10,0xdf0b100d);text(g,s,x,y,color);
    }
    private static void line(GuiGraphics g,MapProjection m,double step,int left,int top,int right,int bottom){
        for(double wx=Math.ceil(m.worldX(left)/step)*step;wx<m.worldX(right);wx+=step)g.vLine(m.x(wx),top,bottom-1,0x553c6147);
        for(double wz=Math.ceil(m.worldZ(top)/step)*step;wz<m.worldZ(bottom);wz+=step)g.hLine(left,right-1,m.y(wz),0x553c6147);
    }
    private static double step(double k){for(double s:new double[]{10,20,50,100,200,500,1000,2000,5000,10000,20000,50000,100000})if(s*k>=32)return s;return 1000000;}
    /** Work is bounded by viewport height, even for a very large yield in target-detail mode. */
    private static void ring(GuiGraphics g,int cx,int cy,double radius,int color,int left,int top,int right,int bottom){
        double far=Math.hypot(Math.max(cx-left,right-cx),Math.max(cy-top,bottom-cy));
        if(radius>far+2)return;
        double outer=radius+.7,inner=Math.max(0,radius-.7);
        for(int py=top;py<bottom;py++){
            double dy=py-cy;if(Math.abs(dy)>outer)continue;
            int a=(int)Math.round(Math.sqrt(outer*outer-dy*dy));
            int b=(int)Math.round(Math.sqrt(Math.max(0,inner*inner-dy*dy)));
            segment(g,Math.max(left,cx-a),Math.min(right,cx-b+1),py,color);
            segment(g,Math.max(left,cx+b),Math.min(right,cx+a+1),py,color);
        }
    }
    private static void segment(GuiGraphics g,int left,int right,int y,int color){if(right>left)g.fill(left,y,right,y+1,color);}
    public static void draw(GuiGraphics g,int x,int y,int w,S2C.NuclearReview review,ImpactPreview preview,boolean full){
        var mc=Minecraft.getInstance();int left=x+8,top=y+29,right=x+w-8,bottom=y+222;
        var map=projection(x,y,w,review,preview,full);int cx=map.x(review.target().x),cy=map.y(review.target().z);
        g.fill(left,top,right,bottom,0xff0b1514);
        // Unknown tiles remain a distinct hatch; no synthetic land or buildings.
        scissor(g,left,top,right,bottom);
        for(int d=left-(bottom-top);d<right;d+=18)HudDraw.line(g,d,top,d+bottom-top,bottom,1,0xff182520);
        g.disableScissor();
        if(mc.level!=null)TerrainTiles.render(g,map,left,top,right,bottom);
        scissor(g,left,top,right,bottom);
        try{
            g.fill(left,top,right,bottom,0x35070c0a);
            double grid=step(map.k());line(g,map,grid,left,top,right,bottom);
            // Contours, target and player all use the very same world-to-map transform.
            for(var c:preview.contours())ring(g,cx,cy,Math.max(2,c.radius()*map.k()),c.color(),left,top,right,bottom);
            if(mc.player!=null){
                double dx=(mc.player.getX()-review.target().x)*map.k(),dz=(mc.player.getZ()-review.target().z)*map.k();
                double limit=Math.max(1,Math.max(Math.abs(dx)/(w/2.0-23),Math.abs(dz)/62));
                int px=cx+(int)Math.round(dx/limit),py=cy+(int)Math.round(dz/limit);
                g.fill(px-4,py-4,px+5,py+5,0xff0b100d);g.renderOutline(px-2,py-2,5,5,0xffe2dfcd);
                if(limit>1){g.hLine(px-4,px+4,py,0xffe2dfcd);g.vLine(px,py-4,py+4,0xffe2dfcd);}
                String player=(limit>1?"YOU > ":"YOU ")+ImpactPreview.distance(mc.player.position().distanceTo(review.target()));
                label(g,player,left+8,top+21,LIGHT);
            }
            g.fill(cx-5,cy-5,cx+6,cy+6,0xff0b100d);g.renderOutline(cx-3,cy-3,7,7,ACCENT);
            g.hLine(cx-9,cx-5,cy,ACCENT);g.hLine(cx+5,cx+9,cy,ACCENT);g.vLine(cx,cy-9,cy-5,ACCENT);g.vLine(cx,cy+5,cy+9,ACCENT);
            label(g,"TGT",cx+11,cy+7,LIGHT);
            label(g,full?"EFFECT RANGE":"TARGET DETAIL",left+8,top+7,ACCENT);
            label(g,"N",right-20,top+8,LIGHT);g.vLine(right-17,top+21,top+33,LIGHT);g.hLine(right-19,right-15,top+22,LIGHT);
            int bar=(int)Math.round(grid*map.k()),bx=left+9,by=bottom-22;
            g.fill(bx-3,by-12,bx+bar+4,by+5,0xdf0b100d);text(g,ImpactPreview.distance(grid),bx,by-10,LIGHT);
            g.hLine(bx,bx+bar,by,LIGHT);g.vLine(bx,by-3,by+2,LIGHT);g.vLine(bx+bar,by-3,by+2,LIGHT);
            boolean mapped=mc.level!=null&&TerrainTiles.height((int)Math.floor(review.target().x),(int)Math.floor(review.target().z)).isPresent();
            String source=mapped?"MAPPED TERRAIN":"TARGET TERRAIN UNAVAILABLE";
            label(g,source,right-font().width(source)-8,bottom-26,mapped?DIM:ACCENT);
            label(g,"HATCH = UNMAPPED",right-font().width("HATCH = UNMAPPED")-8,bottom-13,DIM);
        }finally{g.disableScissor();}
    }
}
