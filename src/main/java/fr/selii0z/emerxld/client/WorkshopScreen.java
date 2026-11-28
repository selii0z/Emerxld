package fr.selii0z.emerxld.client;

import fr.selii0z.emerxld.equipment.*;
import fr.selii0z.emerxld.progression.Profession;
import fr.selii0z.emerxld.quality.*;
import fr.selii0z.emerxld.workshop.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.Locale;

public final class WorkshopScreen extends Screen{
    private static final int W=560,H=330, BG=0xff101a15,PANEL=0xff192820,EDGE=0xff355645,GREEN=0xff35ce8b,GOLD=0xffd0b779,WHITE=0xffedf5ef,MUTED=0xffa3b9ab;
    private WorkshopNetwork.View view;
    private int selected,ticks,pendingAt=-1;
    public WorkshopScreen(WorkshopNetwork.View view){super(Component.literal("EMERXLD — Atelier"));this.view=view;selected=Math.max(0,view.target());}
    public void accept(WorkshopNetwork.View next){
        if(next.profession()!=view.profession())return;
        view=next;selected=Math.max(0,next.target());pendingAt=-1;
    }
    @Override public void tick(){ticks++;if(pendingAt>=0&&ticks-pendingAt>80)pendingAt=-1;}
    @Override public boolean isPauseScreen(){return false;}
    private float scale(){return Math.max(.1f,Math.min((width-12f)/W,(height-12f)/H));}
    private float left(){return (width-W*scale())/2;}
    private float top(){return (height-H*scale())/2;}
    private void text(GuiGraphics g,String text,int x,int y,int c){g.drawString(font,text,x,y,c,false);}
    private static void panel(GuiGraphics g,int x,int y,int w,int h,int fill,int edge){
        g.fill(x+2,y,x+w-2,y+h,edge);g.fill(x,y+2,x+w,y+h-2,edge);
        g.fill(x+1,y+2,x+w-1,y+h-2,fill);g.fill(x+2,y+1,x+w-2,y+h-1,fill);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        g.fill(0,0,width,height,0xc5000000);g.pose().pushPose();g.pose().translate(left(),top(),0);g.pose().scale(scale(),scale(),1);
        Profession p=Profession.values()[view.profession()];
        panel(g,0,0,W,H,BG,EDGE);panel(g,7,7,546,47,0xff142e21,EDGE);
        EmerxldArt.banner(g,8,8,544,45);
        EmerxldArt.logo(g,14,15,28);
        EmerxldArt.profession(g,p,238,9,175,43);
        text(g,"EMERXLD / ATELIER",49,17,GREEN);text(g,p.label().toUpperCase(Locale.ROOT),49,34,GOLD);
        text(g,"Niveau "+view.level()+" / 200",432,24,WHITE);
        panel(g,7,60,205,244,PANEL,EDGE);text(g,"PALIERS DE FABRICATION",15,68,GOLD);
        for(EquipmentTier t:EquipmentTier.values()){
            int i=t.ordinal(),y=84+i*42;
            panel(g,14,y,191,38,selected==i?0xff28543d:PANEL,selected==i?GREEN:EDGE);
            ItemStack item=view.tool()?ProfessionalTools.stack(p,t):ProfessionalEquipment.stack(p,t);
            g.renderItem(item,20,y+10);
            text(g,font.plainSubstrByWidth(item.getHoverName().getString(),157),40,y+6,WHITE);
            text(g,"Niveau "+t.level()+(view.target()==i?"  •  Prochain":""),40,y+23,view.level()>=t.level()?GREEN:MUTED);
        }
        panel(g,218,60,335,244,PANEL,EDGE);
        EquipmentTier tier=EquipmentTier.values()[selected];
        ItemStack result=view.tool()?ProfessionalTools.stack(p,tier):ProfessionalEquipment.stack(p,tier);
        g.renderItem(result,227,69);text(g,font.plainSubstrByWidth(result.getHoverName().getString(),295),249,69,WHITE);
        text(g,"Niveau requis : "+tier.level()+"   |   XP : +"+tier.xpPercent()+" %",249,83,GREEN);
        boolean current=selected==view.target();
        text(g,"INGRÉDIENTS",227,102,GOLD);
        if(current&&view.mode()==WorkshopNetwork.CONVERT){
            text(g,"Insigne + outil de base en seconde main",227,121,WHITE);
            text(g,"Qualité et signature conservées",227,136,MUTED);
        }else{
            int i=0;
            for(var cost:WorkshopRecipes.costs(p,tier)){
                int y=116+i*20;
                g.renderItem(new ItemStack(cost.item()),227,y);
                text(g,font.plainSubstrByWidth(new ItemStack(cost.item()).getHoverName().getString(),190),249,y+4,WHITE);
                int have=i==0?view.availableA():view.availableB();
                String count=current?have+" / "+cost.count():"× "+cost.count();
                text(g,count,541-font.width(count),y+4,current&&have<cost.count()?0xffe78a7b:GREEN);
                i++;
            }
        }
        text(g,"QUALITÉ DU RÉSULTAT",227,158,GOLD);
        double[] probabilities=WorkshopPreview.probabilities(view.level(),view.points(),current?view.floor():0,current&&view.mode()==WorkshopNetwork.CONVERT);
        int[] colors={0xffa8aca9,0xff5dce88,0xff65a9f4,0xffb18bf1,0xffe0b65f,0xffefd35d,0xff75e4e6};
        for(int i=0;i<7;i++){
            int y=173+i*12;
            String name=Component.translatable(CraftQuality.values()[i].translationKey()).getString();
            text(g,name,227,y,colors[i]);
            g.fill(337,y+2,484,y+8,0xff0d1712);
            g.fill(337,y+2,337+(int)Math.round(147*probabilities[i]/100),y+8,colors[i]);
            String pct=String.format(Locale.FRANCE,"%.1f %%",probabilities[i]);text(g,pct,541-font.width(pct),y,MUTED);
        }
        String status=current||view.target()<0?view.status():"Aperçu du palier — non sélectionnable pour fabriquer";
        text(g,font.plainSubstrByWidth(status,310),227,260,current&&view.ready()?GREEN:MUTED);
        boolean enabled=current&&view.ready()&&pendingAt<0;
        panel(g,227,273,318,24,enabled?0xff28543d:PANEL,enabled?GREEN:EDGE);
        String action=pendingAt>=0?"Validation serveur...":view.mode()==WorkshopNetwork.CONVERT?"Convertir":view.mode()==WorkshopNetwork.UPGRADE?"Améliorer":"Fabriquer";
        text(g,action,386-font.width(action)/2,281,enabled?WHITE:MUTED);
        text(g,"Échap : fermer",15,314,MUTED);text(g,"Actualiser",480,314,GREEN);
        g.pose().popPose();
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        double x=(mx-left())/scale(),y=(my-top())/scale();
        if(button==0&&x>=14&&x<205&&y>=84&&y<294){
            selected=Math.min(4,(int)(y-84)/42);return true;
        }
        if(button==0&&x>=227&&x<545&&y>=273&&y<297){
            if(pendingAt<0&&ticks>=4&&selected==view.target()&&view.ready())send(true);
            return true;
        }
        if(button==0&&x>=470&&x<553&&y>=307&&y<329){if(pendingAt<0&&ticks>=4)send(false);return true;}
        return super.mouseClicked(mx,my,button);
    }
    private void send(boolean craft){if(minecraft!=null&&minecraft.getConnection()!=null){pendingAt=ticks;PacketDistributor.sendToServer(new WorkshopNetwork.Action(view.nonce(),craft));}}
}
