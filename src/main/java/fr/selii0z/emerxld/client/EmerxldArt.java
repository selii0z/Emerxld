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
    private EmerxldArt(){}
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("emerxld","textures/"+path+".png");}
    private static void draw(GuiGraphics g,ResourceLocation id,int x,int y,int w,int h,int sw,int sh){
        g.blit(id,x,y,w,h,0f,0f,sw,sh,sw,sh);
    }
    static void banner(GuiGraphics g,int x,int y,int w,int h){draw(g,BANNER,x,y,w,h,584,52);}
    static void logo(GuiGraphics g,int x,int y,int size){draw(g,LOGO,x,y,size,size,32,32);}
    static void profession(GuiGraphics g,Profession p,int x,int y,int w,int h){draw(g,SCENES[p.ordinal()],x,y,w,h,234,46);}
    static void icon(GuiGraphics g,Profession p,int x,int y,int size){draw(g,ICONS[p.ordinal()],x,y,size,size,16,16);}
    static void nav(GuiGraphics g,int i,int x,int y,int size){draw(g,NAV[i],x,y,size,size,16,16);}
}
