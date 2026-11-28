package fr.selii0z.emerxld.client;

import fr.selii0z.emerxld.network.ProfileNetwork;
import fr.selii0z.emerxld.equipment.ProfessionalEquipment;
import fr.selii0z.emerxld.equipment.EquipmentTier;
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
    private boolean received, available, confirmReset, wipeAllowed,confirmWipe,globalRanking=true;
    private fr.selii0z.emerxld.ranking.RankingNetwork.Result ranking;
    private int branch, collectionPage,rewardPage;
    private long[] rewardMasks=new long[Profession.values().length];
    private int[] collectionClaims=new int[Profession.values().length];
    private long[] discoveries=new long[Profession.values().length];
    private int[] ranks=new int[Profession.values().length*SkillCatalog.COUNT];
    public ProfessionScreen() { super(Component.literal("EMERXLD")); }
    @Override protected void init() { request(); }
    private void request() { if (minecraft != null && minecraft.getConnection()!=null) PacketDistributor.sendToServer(new ProfileNetwork.Request()); }
    @Override public void tick() { if (++ticks % 40 == 0) request(); if(tab==4&&ticks%200==0)requestRanking(); }
    public void accept(ProfileNetwork.Snapshot snapshot) { received=true; available=snapshot.available(); xp=snapshot.xp(); ranks=snapshot.ranks(); discoveries=snapshot.discoveries(); rewardMasks=snapshot.rewardMasks(); collectionClaims=snapshot.collectionClaims(); wipeAllowed=snapshot.wipeAllowed(); }
    @Override public boolean isPauseScreen() { return false; }
    private float scale() { return Math.max(.1f,Math.min((width-12f)/W,(height-12f)/H)); }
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
        EmerxldArt.banner(g,8,8,584,51);
        EmerxldArt.logo(g,15,16,30);
        g.pose().pushPose(); g.pose().translate(42,17,0); g.pose().scale(1.7f,1.7f,1);
        text(g,"EMERXLD",0,0,GREEN); g.pose().popPose();
        text(g,"THE ART OF MASTERY",43,40,GOLD);
        text(g,received&&available ? "Maîtrise globale : "+total()+" / 3000" : received ? "Profil indisponible" : "Chargement du profil...",397,21,MUTED);
        if(available)text(g,font.plainSubstrByWidth(RewardMilestones.title(mastered()),185),397,38,GOLD);
        for(int i=0;i<TABS.length;i++){
            int y=70+i*29;
            panel(g,7,y,106,25,tab==i?0xff28543d:PANEL,tab==i?GREEN:EDGE);
            EmerxldArt.nav(g,i,13,y+6,13);
            text(g,TABS[i],31,y+8,tab==i?WHITE:MUTED);
        }
        panel(g,7,252,106,80,PANEL,EDGE);
        text(g,"PROFIL ARTISAN",14,262,GOLD);
        EmerxldArt.logo(g,45,272,29);
        text(g,available?mastered()+" / 15 maîtrisés":"—",14,310,MUTED);
        panel(g,117,65,223,267,PANEL,EDGE);
        text(g,"MES MÉTIERS",124,71,GOLD);
        for(int row=0;row<VISIBLE;row++){
            Profession p=Profession.values()[scroll+row];
            int y=LIST_Y+row*ROW;
            panel(g,LIST_X,y,LIST_W-8,25,p==selected?0xff27523b:0xff1c2e24,p==selected?GREEN:EDGE);
            EmerxldArt.icon(g,p,LIST_X+3,y+3,19);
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
        EmerxldArt.profession(g,selected,352,72,234,46);
        EmerxldArt.icon(g,selected,358,84,20);
        text(g,selected.label().toUpperCase(java.util.Locale.ROOT),382,81,WHITE);
        text(g,available?"Niveau "+level(selected)+" / 200":"Niveau —",382,98,GREEN);
        if(tab==0) detail(g);
        else if(tab==1) skills(g);
        else if(tab==2) materials(g);
        else if(tab==3) rewards(g);
        else if(tab==4) rankings(g);
        else if(tab==5) settings(g);
        else {
            text(g,TABS[tab].toUpperCase(java.util.Locale.ROOT),357,132,GOLD);
            text(g,"Module en développement",357,153,MUTED);
        }
        text(g,"Échap : fermer",510,317,MUTED);
        g.pose().popPose();
    }
    private void requestRanking(){
        if(minecraft!=null&&minecraft.getConnection()!=null)
            PacketDistributor.sendToServer(new fr.selii0z.emerxld.ranking.RankingNetwork.Request(globalRanking?-1:selected.ordinal()));
    }
    public void acceptRanking(fr.selii0z.emerxld.ranking.RankingNetwork.Result result){
        if(result.profession()==(globalRanking?-1:selected.ordinal()))ranking=result;
    }
    private void rankings(GuiGraphics g){
        panel(g,351,125,116,20,globalRanking?0xff28543d:PANEL,EDGE);text(g,"Général",357,131,WHITE);
        panel(g,471,125,116,20,!globalRanking?0xff28543d:PANEL,EDGE);text(g,"Par métier",477,131,WHITE);
        if(ranking==null){text(g,"Chargement du classement...",357,155,MUTED);return;}
        text(g,"Votre rang : "+(ranking.ownRank()>0?ranking.ownRank():"—")+" / "+ranking.total(),357,151,GOLD);
        int row=0;
        for(var entry:ranking.entries()){
            int y=164+row*14;row++;
            boolean self=minecraft!=null&&minecraft.player!=null&&entry.name().equals(minecraft.player.getGameProfile().getName());
            panel(g,351,y,236,13,self?0xff28543d:PANEL,EDGE);
            text(g,"#"+row,357,y+2,GOLD);
            text(g,font.plainSubstrByWidth(entry.name(),130),383,y+2,WHITE);
            text(g,"Niv. "+entry.level(),523,y+2,MUTED);
        }
    }
    private void settings(GuiGraphics g){
        long totalXp=0;int found=0,rewardCount=0,spent=0;
        for(long v:xp)totalXp+=v;
        for(long v:discoveries)found+=Long.bitCount(v);
        for(long v:rewardMasks)rewardCount+=Long.bitCount(v);
        for(int v:collectionClaims)rewardCount+=Integer.bitCount(v);
        for(int v:ranks)spent+=v;
        text(g,"STATISTIQUES PERSONNELLES",357,129,GOLD);
        text(g,available?"XP totale : "+totalXp:"XP totale : —",357,148,WHITE);
        text(g,available?"Collections : "+found+" / 750":"Collections : —",357,163,WHITE);
        text(g,available?"Récompenses : "+rewardCount+" / 435":"Récompenses : —",357,178,WHITE);
        text(g,available?"Points investis : "+spent+" / 600":"Points investis : —",357,193,WHITE);
        text(g,"WIPE DU PROFIL",357,221,0xffe79a87);
        text(g,"Niveaux, compétences, collections,",357,237,MUTED);
        text(g,"titres et récompenses seront effacés.",357,249,MUTED);
        text(g,"Les objets restent dans l'inventaire.",357,261,MUTED);
        panel(g,351,282,236,25,wipeAllowed?0xff552c2b:PANEL,wipeAllowed?0xffc46a5a:EDGE);
        text(g,!wipeAllowed?"Désactivé par le serveur":confirmWipe?"CONFIRMER LE WIPE DÉFINITIF":"Réinitialiser mon profil",357,290,wipeAllowed?WHITE:MUTED);
    }
    private void rewards(GuiGraphics g){
        text(g,"RÉCOMPENSES À RÉCUPÉRER",357,125,GOLD);
        int[] levels=RewardMilestones.levels();
        int total=levels.length+5;
        for(int row=0;row<8;row++){
            int index=rewardPage*8+row;
            if(index>=total)break;
            boolean collection=index>=levels.length;
            int value=collection?(index-levels.length+1)*10:levels[index];
            boolean claimed=collection?(collectionClaims[selected.ordinal()]&(1<<(value/10-1)))!=0:(rewardMasks[selected.ordinal()]&(1L<<index))!=0;
            boolean ready=available&&!claimed&&(collection?Long.bitCount(discoveries[selected.ordinal()])>=value:level(selected)>=value);
            int y=140+row*18;
            panel(g,351,y,236,16,ready?0xff28543d:PANEL,ready?GREEN:EDGE);
            text(g,(collection?"Collection ":"Niveau ")+value,357,y+4,WHITE);
            var stacks=fr.selii0z.emerxld.rewards.RewardCatalog.items(selected,value,collection);
            if(!stacks.isEmpty())g.renderItem(stacks.getFirst(),455,y);
            text(g,!available?"—":claimed?"Reçu":ready?"Récupérer":"Bloqué",510,y+4,ready?GREEN:MUTED);
        }
        panel(g,351,292,35,19,PANEL,EDGE);text(g,"<",365,298,WHITE);
        panel(g,552,292,35,19,PANEL,EDGE);text(g,">",566,298,WHITE);
        text(g,"Page "+(rewardPage+1)+" / "+((total+7)/8),439,298,GOLD);
    }
    private void materials(GuiGraphics g){
        long mask=discoveries[selected.ordinal()];
        int count=Long.bitCount(mask),global=0;
        for(long m:discoveries)global+=Long.bitCount(m);
        text(g,available?"COLLECTION : "+count+" / 50":"COLLECTION : —",357,125,GOLD);
        bar(g,357,139,222,5,available?count/50f:0);
        text(g,available?"Total : "+global+" / 750":"Total : —",357,149,MUTED);
        for(int row=0;row<7;row++){
            int index=collectionPage*7+row;
            if(index>=50)break;
            int y=164+row*18;
            boolean found=available&&(mask&(1L<<index))!=0;
            panel(g,351,y,236,16,found?0xff28543d:PANEL,found?GREEN:EDGE);
            String label=fr.selii0z.emerxld.collection.CollectionCatalog.label(selected,index);
            text(g,font.plainSubstrByWidth(label,204),357,y+4,found?WHITE:MUTED);
            text(g,found?"+":"-",574,y+4,found?GREEN:MUTED);
        }
        panel(g,351,292,35,19,PANEL,EDGE);text(g,"<",365,298,WHITE);
        panel(g,552,292,35,19,PANEL,EDGE);text(g,">",566,298,WHITE);
        text(g,"Page "+(collectionPage+1)+" / 8",439,298,GOLD);
    }
    private int rank(int b,int n){return ranks[selected.ordinal()*SkillCatalog.COUNT+SkillCatalog.index(b,n)];}
    private int remaining(){
        int total=LevelCurve.earnedSkillPoints(level(selected));
        for(int b=0;b<3;b++)for(int n=0;n<5;n++)total-=rank(b,n);
        return Math.max(0,total);
    }
    private void skills(GuiGraphics g){
        text(g,available?"Points disponibles : "+remaining():"Points : —",357,125,GOLD);
        for(int b=0;b<3;b++){
            int x=351+b*79;
            panel(g,x,140,77,20,b==branch?0xff28543d:PANEL,b==branch?GREEN:EDGE);
            String name=selected.branches().get(b);
            text(g,font.plainSubstrByWidth(name,70),x+4,146,WHITE);
        }
        for(int n=0;n<5;n++){
            int y=165+n*23,r=rank(branch,n);
            boolean unlocked=n==0||rank(branch,n-1)==4;
            panel(g,351,y,236,21,unlocked?0xff203d2c:PANEL,unlocked?EDGE:0xff293a30);
            text(g,font.plainSubstrByWidth(SkillCatalog.name(selected,branch,n),166),357,y+2,unlocked?WHITE:MUTED);
            String effect=SkillBonuses.description(selected,branch,n);
            String advanced=AdvancedSkills.description(selected,branch,n);
            if(advanced!=null)effect=advanced;
            text(g,font.plainSubstrByWidth(effect,169),357,y+12,MUTED);
            for(int k=0;k<4;k++)g.fill(531+k*9,y+7,538+k*9,y+14,k<r?GREEN:0xff3a4d42);
            text(g,unlocked&&r<4?"+":r==4?"4":"-",574,y+6,unlocked?GREEN:MUTED);
        }
        panel(g,351,284,236,23,0xff293c30,EDGE);
        text(g,confirmReset?"Confirmer la réinitialisation":"Réinitialiser les compétences",357,292,GOLD);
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
        text(g,"ÉQUIPEMENTS PROFESSIONNELS",357,272,GOLD);
        for(EquipmentTier tier:EquipmentTier.values()){
            int x=357+tier.ordinal()*44;
            boolean unlocked=available&&level(selected)>=tier.level();
            panel(g,x,285,40,28,unlocked?0xff28543d:PANEL,unlocked?GREEN:EDGE);
            g.renderItem(fr.selii0z.emerxld.equipment.ProfessionalTools.stack(selected,tier),x+12,287);
            text(g,Integer.toString(tier.level()),x+12,304,unlocked?GREEN:MUTED);
        }
    }
    @Override public boolean mouseClicked(double mx,double my,int button) {
        double x=(mx-left())/scale(),y=(my-top())/scale();
        if(button==0 && x>=7&&x<113&&y>=70&&y<244){
            int index=(int)(y-70)/29;
            if(index<TABS.length&&(y-70)%29<25){tab=index;confirmReset=false;confirmWipe=false;if(tab==4){ranking=null;requestRanking();}return true;}
        }
        if(button==0 && x>=LIST_X&&x<LIST_X+LIST_W-8&&y>=LIST_Y&&y<LIST_Y+VISIBLE*ROW){
            int row=(int)(y-LIST_Y)/ROW;
            if((y-LIST_Y)%ROW<25){selected=Profession.values()[scroll+row];branch=0;collectionPage=0;rewardPage=0;confirmReset=false;if(tab==4&&!globalRanking){ranking=null;requestRanking();}return true;}
        }
        if(button==0&&tab==4&&y>=125&&y<145&&x>=351&&x<587){
            globalRanking=x<469;ranking=null;requestRanking();return true;
        }
        if(button==0&&tab==5&&x>=351&&x<587&&y>=282&&y<307){
            if(available&&wipeAllowed){
                if(confirmWipe){PacketDistributor.sendToServer(new fr.selii0z.emerxld.ranking.RankingNetwork.Wipe());confirmWipe=false;}
                else confirmWipe=true;
            }
            return true;
        }
        if(button==0&&tab==3&&x>=351&&x<587){
            int[] levels=RewardMilestones.levels();
            if(y>=292&&y<311){
                if(x<386)rewardPage=Math.max(0,rewardPage-1);
                else if(x>=552)rewardPage=Math.min((levels.length+4)/8,rewardPage+1);
                return true;
            }
            if(available&&y>=140&&y<284){
                int index=rewardPage*8+(int)(y-140)/18;
                if(index<levels.length+5&&(y-140)%18<16){
                    boolean c=index>=levels.length;
                    int v=c?(index-levels.length+1)*10:levels[index];
                    boolean claimed=c?(collectionClaims[selected.ordinal()]&(1<<(v/10-1)))!=0:(rewardMasks[selected.ordinal()]&(1L<<index))!=0;
                    if(!claimed&&(c?Long.bitCount(discoveries[selected.ordinal()])>=v:level(selected)>=v))
                        PacketDistributor.sendToServer(new ProfileNetwork.RewardAction(selected.ordinal(),v,c));
                }
                return true;
            }
        }
        if(button==0&&tab==2&&y>=292&&y<311){
            if(x>=351&&x<386){collectionPage=Math.max(0,collectionPage-1);return true;}
            if(x>=552&&x<587){collectionPage=Math.min(7,collectionPage+1);return true;}
        }
        if(button==0&&tab==1&&available&&x>=351&&x<587){
            if(y>=140&&y<160){branch=Math.min(2,(int)(x-351)/79);confirmReset=false;return true;}
            if(y>=165&&y<280){
                int n=(int)(y-165)/23;
                if((y-165)%23<21&&remaining()>0&&rank(branch,n)<4&&(n==0||rank(branch,n-1)==4)){
                    PacketDistributor.sendToServer(new ProfileNetwork.SkillAction(selected.ordinal(),branch,n,false));
                }
                confirmReset=false;return true;
            }
            if(y>=284&&y<307){
                if(confirmReset){PacketDistributor.sendToServer(new ProfileNetwork.SkillAction(selected.ordinal(),0,0,true));confirmReset=false;}
                else confirmReset=true;
                return true;
            }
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
