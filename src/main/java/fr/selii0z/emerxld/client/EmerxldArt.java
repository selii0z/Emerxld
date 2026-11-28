package fr.selii0z.emerxld.client;
import fr.selii0z.emerxld.progression.Profession;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

final class EmerxldArt{
    private static final ResourceLocation BANNER=id("gui/banner"),LOGO=id("gui/logo");
    private static final ResourceLocation[] SCENES=new ResourceLocation[Profession.values().length],ICONS=new ResourceLocation[SCENES.length],NAV=new ResourceLocation[6];
    static{
        for(Profession p:Profession.values()){
            SCENES[p.ordinal()]=id("gui/profession/"+p.id());
            ICONS[p.ordinal()]=id("item/"+p.id()+"_tool_emerald");
        }
        for(int i=0;i<NAV.length;i++)NAV[i]=id("gui/nav/"+i);
    }
    private static final ResourceLocation[] FRAMES={id("gui/frame/outer"),id("gui/frame/normal"),id("gui/frame/selected"),id("gui/frame/danger"),id("gui/frame/track"),id("gui/frame/header")};
    private EmerxldArt(){}
    // Nine slices from a 96px texture retain the corner proportions.
    static void panel(GuiGraphics g,int x,int y,int w,int h,int fill,int edge){
        if(w<=0||h<=0)return;
        int style=fill==0xff101a15?0:edge==0xff35ce8b||fill==0xff28543d||fill==0xff27523b?2:fill==0xff552c2b?3:fill==0xff0d1712?4:fill==0xff142e21||fill==0xff203d2c?5:1;
        int c=Math.min(style==0?8:5,Math.min(w/2,h/2));
        if(c==0){g.fill(x,y,x+w,y+h,edge);return;}
        int[] dx={x,x+c,x+w-c,x+w},dy={y,y+c,y+h-c,y+h};
        for(int iy=0;iy<3;iy++)for(int ix=0;ix<3;ix++){
            int dw=dx[ix+1]-dx[ix],dh=dy[iy+1]-dy[iy];
            if(dw>0&&dh>0)g.blit(FRAMES[style],dx[ix],dy[iy],dw,dh,32f*ix,32f*iy,32,32,96,96);
        }
    }
    static void bar(GuiGraphics g,int x,int y,int w,int h,float ratio,int color){
        panel(g,x,y,w,h,0xff0d1712,0xff355645);
        int inner=(int)((w-2)*Math.clamp(ratio,0f,1f));
        if(inner>0&&h>2)g.fill(x+1,y+1,x+1+inner,y+h-1,color);
    }
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("emerxld","textures/"+path+".png");}
    private static void draw(GuiGraphics g,ResourceLocation id,int x,int y,int w,int h,int sw,int sh){
        g.blit(id,x,y,w,h,0f,0f,sw,sh,sw,sh);
    }
    static void banner(GuiGraphics g,int x,int y,int w,int h){draw(g,BANNER,x,y,w,h,2336,208);}
    static void logo(GuiGraphics g,int x,int y,int size){draw(g,LOGO,x,y,size,size,128,128);}
    static void profession(GuiGraphics g,Profession p,int x,int y,int w,int h){scene(g,SCENES[p.ordinal()],x,y,w,h);}
    static void icon(GuiGraphics g,Profession p,int x,int y,int size){draw(g,ICONS[p.ordinal()],x,y,size,size,16,16);}
    static void nav(GuiGraphics g,int i,int x,int y,int w,int h){scene(g,NAV[i],x,y,w,h);}
    private static void scene(GuiGraphics g,ResourceLocation id,int x,int y,int w,int h){
        int sw=Math.min(384,Math.max(1,Math.round(144f*w/h)));
        int sh=Math.min(144,Math.max(1,Math.round(384f*h/w)));
        g.blit(id,x,y,w,h,(384-sw)/2f,(144-sh)/2f,sw,sh,384,144);
    }
}
