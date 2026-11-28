package fr.selii0z.emerxld.client;

import fr.selii0z.emerxld.network.ProfileNetwork;
import fr.selii0z.emerxld.progression.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ProfessionScreen extends Screen {
    private static final int W=600,H=340, BG=0xff101a15, PANEL=0xff192820, EDGE=0xff355645, GREEN=0xff35ce8b,
        GOLD=0xffd0b779, WHITE=0xffedf5ef, MUTED=0xffa3b9ab;
    private static final int ROW=28, VISIBLE=8, LIST_X=121, LIST_Y=83, LIST_W=215;
    private static final String[] TABS={"Métiers","Compétences","Collections","Récompenses","Classements","Paramètres"};
    private static final String[] ACTIONS={"Extraire des minerais","Couper du bois naturel","Récolter des cultures mûres","Pêcher",
        "Chasser des créatures","Récolter des plantes","Reproduire des animaux","Fabriquer armes et outils","Fabriquer des armures",
        "Brasser des potions","Préparer des aliments","Fabriquer des bijoux","Enchanter des objets","Fabriquer des mécanismes","Construire"};
    private static final Item[] ICONS={Items.DIAMOND_PICKAXE,Items.IRON_AXE,Items.WHEAT,Items.FISHING_ROD,Items.BOW,
        Items.POPPY,Items.WHEAT_SEEDS,Items.ANVIL,Items.IRON_CHESTPLATE,Items.BREWING_STAND,Items.COOKED_BEEF,
        Items.AMETHYST_SHARD,Items.ENCHANTED_BOOK,Items.REDSTONE,Items.BRICKS};
    private Profession selected=Profession.MINER;
    private int scroll=0, tab=0, ticks=0;
    private long[] xp = new long[Profession.values().length];
    private boolean received, available;
    public ProfessionScreen() { super(Component.literal("EMERXLD")); }
    @Override protected void init() { request(); }
    private void request() { if (minecraft != null && minecraft.getConnection()!=null) PacketDistributor.sendToServer(new ProfileNetwork.Request()); }
    @Override public void tick() { if (++ticks % 40 == 0) request(); }
    public void accept(ProfileNetwork.Snapshot snapshot) { received=true; available=snapshot.available(); xp=snapshot.xp(); }
    @Override public boolean isPauseScreen() { return false; }
    private float scale() { return Math.min((width-12f)/W,(height-12f)/H); }
    private float left() { return (width-W*scale())/2f; }
    private float top() { return (height-H*scale())/2f; }
    private int level(Profession p) { return LevelCurve.level(xp[p.ordinal()]); }
    private int total() { int sum=0; for(Profession p:Profession.values()) sum+=level(p); return sum; }
    private int mastered() { int sum=0; for(Profession p:Profession.values()) if(level(p)==200) sum++; return sum; }
    private float progress(Profession p) {
        int n=level(p); if(n==200)return 1;
        return (float)(xp[p.ordinal()]-LevelCurve.threshold(n))/(LevelCurve.threshold(n+1)-LevelCurve.threshold(n));
    }
    private void text(GuiGraphics g,String value,int x,int y,int c) { g.drawString(font,value,x,y,c,false); }
    private static void panel(GuiGraphics g,int x,int y,int w,int h,int fill,int edge) {
        g.fill(x+2,y,x+w-2,y+h,edge); g.fill(x,y+2,x+w,y+h-2,edge);
        g.fill(x+1,y+2,x+w-1,y+h-2,fill); g.fill(x+2,y+1,x+w-2,y+h-1,fill);
    }
    private static void bar(GuiGraphics g,int x,int y,int w,int h,float ratio) {
        g.fill(x,y,x+w,y+h,0xff0d1712);
        g.fill(x,y,x+(int)(w*Math.clamp(ratio,0f,1f)),y+h,GREEN);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float delta) {
        g.fill(0,0,width,height,0xc5000000);
        g.pose().pushPose(); g.pose().translate(left(),top(),0); g.pose().scale(scale(),scale(),1);
        panel(g,0,0,W,H,BG,EDGE);
        panel(g,7,7,586,53,0xff142e21,EDGE);
        g.renderItem(new ItemStack(Items.EMERALD),17,23);
        g.pose().pushPose(); g.pose().translate(42,17,0); g.pose().scale(1.7f,1.7f,1);
        text(g,"EMERXLD",0,0,GREEN); g.pose().popPose();
        text(g,"THE ART OF MASTERY",43,40,GOLD);
        text(g,received&&available ? "Maîtrise globale : "+total()+" / 3000" : received ? "Profil indisponible" : "Chargement du profil...",397,21,MUTED);
        if(available)text(g,mastered()+" / 15 métiers maîtrisés",397,38,GOLD);
        for(int i=0;i<TABS.length;i++){
            int y=70+i*29;
            panel(g,7,y,106,25,tab==i?0xff28543d:PANEL,tab==i?GREEN:EDGE);
            text(g,TABS[i],14,y+8,tab==i?WHITE:MUTED);
        }
        panel(g,7,252,106,80,PANEL,EDGE);
        text(g,"PROFIL ARTISAN",14,262,GOLD);
        g.renderItem(new ItemStack(Items.EMERALD),51,277);
        text(g,available?mastered()+" / 15 maîtrisés":"—",14,310,MUTED);
        panel(g,117,65,223,267,PANEL,EDGE);
        text(g,"MES MÉTIERS",124,71,GOLD);
        for(int row=0;row<VISIBLE;row++){
            Profession p=Profession.values()[scroll+row];
            int y=LIST_Y+row*ROW;
            panel(g,LIST_X,y,LIST_W-8,25,p==selected?0xff27523b:0xff1c2e24,p==selected?GREEN:EDGE);
            g.renderItem(new ItemStack(ICONS[p.ordinal()]),LIST_X+4,y+4);
            text(g,p.label(),LIST_X+24,y+4,WHITE);
            String n=available?"Niv. "+level(p):"—";
            text(g,n,LIST_X+200-font.width(n),y+4,MUTED);
            bar(g,LIST_X+24,y+17,176,3,available?progress(p):0f);
        }
        int track=VISIBLE*ROW;
        g.fill(331,LIST_Y,334,LIST_Y+track,0xff0d1712);
        int thumb=track*VISIBLE/Profession.values().length;
        int offset=(track-thumb)*scroll/(Profession.values().length-VISIBLE);
        g.fill(331,LIST_Y+offset,334,LIST_Y+offset+thumb,GREEN);
        text(g,"Molette : défiler",124,317,MUTED);
        panel(g,345,65,248,267,PANEL,EDGE);
        panel(g,351,71,236,48,0xff203d2c,EDGE);
        g.renderItem(new ItemStack(ICONS[selected.ordinal()]),358,86);
        text(g,selected.label().toUpperCase(java.util.Locale.ROOT),382,81,WHITE);
        text(g,available?"Niveau "+level(selected)+" / 200":"Niveau —",382,98,GREEN);
        if(tab==0) detail(g);
        else if(tab==1) {
            text(g,"SPÉCIALISATIONS",357,131,GOLD);
            for(int i=0;i<3;i++)text(g,selected.branches().get(i),357,151+i*17,WHITE);
            text(g,available?"Points acquis : "+LevelCurve.earnedSkillPoints(level(selected)):"Points : —",357,210,GREEN);
            text(g,"Arbre interactif à venir",357,235,MUTED);
        } else {
            text(g,TABS[tab].toUpperCase(java.util.Locale.ROOT),357,132,GOLD);
            text(g,"Module en développement",357,153,MUTED);
        }
        text(g,"Échap : fermer",510,317,MUTED);
        g.pose().popPose();
    }
    private void detail(GuiGraphics g) {
        text(g,"EXPÉRIENCE",357,129,GOLD);
        bar(g,357,144,222,6,available?progress(selected):0);
        if(available){
            int n=level(selected);
            String value=n==200?"Maîtrise maximale":(xp[selected.ordinal()]-LevelCurve.threshold(n))+" / "+(LevelCurve.threshold(n+1)-LevelCurve.threshold(n))+" XP";
            text(g,value,357,156,WHITE);
        } else text(g,"En attente du serveur",357,156,MUTED);
        text(g,"ACTIVITÉ",357,179,GOLD);
        text(g,ACTIONS[selected.ordinal()],357,193,WHITE);
        text(g,"SPÉCIALISATIONS",357,216,GOLD);
        for(int i=0;i<3;i++)text(g,"• "+selected.branches().get(i),357,230+i*12,MUTED);
        text(g,"Points acquis : "+(available?LevelCurve.earnedSkillPoints(level(selected)):"—"),357,277,GREEN);
        if(available)text(g,level(selected)==200?"Niveau maximum atteint":"Prochain point : niveau "+Math.min(200,(level(selected)/5+1)*5),357,294,MUTED);
    }
    @Override public boolean mouseClicked(double mx,double my,int button) {
        double x=(mx-left())/scale(),y=(my-top())/scale();
        if(button==0 && x>=7&&x<113&&y>=70&&y<244){
            int index=(int)(y-70)/29;
            if(index<TABS.length&&(y-70)%29<25){tab=index;return true;}
        }
        if(button==0 && x>=LIST_X&&x<LIST_X+LIST_W-8&&y>=LIST_Y&&y<LIST_Y+VISIBLE*ROW){
            int row=(int)(y-LIST_Y)/ROW;
            if((y-LIST_Y)%ROW<25){selected=Profession.values()[scroll+row];return true;}
        }
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean mouseScrolled(double mx,double my,double dx,double dy){
        double x=(mx-left())/scale(),y=(my-top())/scale();
        if(x>=117&&x<340&&y>=65&&y<332&&dy!=0){
            scroll=Math.clamp(scroll+(dy>0?-1:1),0,Profession.values().length-VISIBLE);return true;
        }
        return super.mouseScrolled(mx,my,dx,dy);
    }
}
