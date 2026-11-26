package dk.reforged.workshop;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

final class BenchFinish {
    private record Texture(String name, int width, int height) {
        void draw(GuiGraphics g, int x, int y, int w, int h) {
            g.blit(ResourceLocation.fromNamespaceAndPath("reforged_workshop","textures/gui/"+name+".png"),
                    x,y,w,h,0,0,width,height,width,height);
        }
    }
    private static final Texture BRASS = new Texture("brass",256,24), PAPER = new Texture("paper",192,96),
            MAT = new Texture("mat",224,100), ANVIL = new Texture("anvil",23,18), VISE = new Texture("vise",100,61),
            PRESS = new Texture("ammo_press",100,61), CRADLE = new Texture("optic_cradle",100,61);
    private static final ResourceLocation AMMO_TABLE = ResourceLocation.fromNamespaceAndPath("tacz","ammo_workbench");
    private static final ResourceLocation ATTACHMENT_TABLE = ResourceLocation.fromNamespaceAndPath("tacz","attachment_workbench");
    private BenchFinish() {}

    static void fastener(GuiGraphics g,int x,int y) {
        g.fill(x,y+1,x+5,y+4,0xFF503E2B);
        g.fill(x+1,y,x+4,y+4,0xFFC6A774);
        g.fill(x+1,y+1,x+4,y+2,0xFF675841);
    }

    static void housing(GuiGraphics g,int x,int y,int r,int b) {
        g.fill(x-2,y-2,r+2,b+3,0xFF121918);
        g.renderOutline(x-1,y-1,r-x+2,b-y+2,0xFF8D806A);
        g.fillGradient(x,y,r,b,0xFF324337,0xFF1A241F);
        g.fill(x,y+21,r,y+23,0xFF0F1917);
        int end=r-166;
        BRASS.draw(g,x+1,y+1,end-x-1,19);
        g.fill(x+1,y+1,end,y+2,0xFFEBD09D);
        g.fill(end-1,y+1,end,y+20,0xFF5F4933);
        ANVIL.draw(g,x+8,y+2,23,17);
        fastener(g,x+1,y+8);
        fastener(g,end-7,y+8);
    }

    static void vignette(GuiGraphics g,ResourceLocation table,int x,int r,int minY,int bottom) {
        int w=Math.min(100,r-x-12), h=Math.round(w*61f/100f);
        if(w<=0 || bottom-minY<h+6)return;
        Texture picture = AMMO_TABLE.equals(table) ? PRESS : ATTACHMENT_TABLE.equals(table) ? CRADLE : VISE;
        picture.draw(g,x+(r-x-w)/2,bottom-h,w,h);
    }

    static void drawingBoard(GuiGraphics g,int x,int y,int w,int h) {
        MAT.draw(g,x,y,w,h);
        g.renderOutline(x,y,w,h,0xFF162923);
        for(int end:new int[]{x,x+w-11}) {
            g.fill(end,y,end+11,y+2,0xFFAF9368);
            g.fill(end,y+h-2,end+11,y+h,0xFF867554);
        }
    }

    static void partsSheet(GuiGraphics g,int x,int y,int r,int b,int firstRow) {
        if(b<=y)return;
        g.fill(x+1,y+2,r+1,b+2,0xFF0F1916);
        PAPER.draw(g,x,y,r-x,b-y);
        g.fill(x,y,r,y+1,0xFFF2E4BF);
        g.fill(x,b-2,r,b-1,0xFFB6A381);
        g.fill(x+20,y+16,x+21,b-2,0x448F5646);
        for (int row=firstRow-1;row<b-2;row+=16) g.fill(x+2,row,r-2,row+1,0x405A7770);
        for (int clip:new int[]{x+4,r-13}) {
            g.fill(clip,y-3,clip+9,y+2,0xFF3A3D31);
            g.fill(clip+1,y-2,clip+8,y,0xFFC5AA7B);
        }
    }

    static void actionPlate(GuiGraphics g,int x,int y,int w,int h,boolean hover) {
        BRASS.draw(g,x,y,w,h);
        if(hover)g.fill(x,y,x+w,y+h,0x2CFFE8B9);
        g.fill(x,y,x+w,y+1,0xFFF3DCAC);
        g.fill(x,y+h-2,x+w,y+h,0xFF715638);
        fastener(g,x+5,y+(h-4)/2);
        fastener(g,x+w-10,y+(h-4)/2);
    }
}
