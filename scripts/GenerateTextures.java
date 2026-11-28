import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Deterministic, original pixel sprites. No external artwork or libraries. */
public class GenerateTextures {
    private static final String[] JOBS={"miner","lumberjack","farmer","fisher","hunter","herbalist","breeder","blacksmith","armorer","alchemist","cook","jeweler","enchanter","engineer","architect"};
    private static final String[] TIERS={"professional","expert","legendary","mythic","emerald"};
    private static final String[] MATERIALS={"rare","epic","mythic"};
    private static final int[] METAL={0x8eabb0,0x68b6b4,0xd7b460,0x9d70cb,0x36d998};
    private static final int[] JOB_COLORS={0x64cedb,0xc99358,0xb6d75a,0x61b8ed,0xcf7864,0x70c86d,0xe5b87d,0xc2a6a0,0x9db6d2,0xa695e8,0xe8a95c,0x65d4bc,0xc48bea,0xd5b85e,0xb0bcc4};
    private static final Color INK=new Color(0x172b28), WOOD=new Color(0x76513a), GRIP=new Color(0x3c5147);
    private static Color c(int rgb){return new Color(rgb);}
    private static Color shade(Color c,double v){return new Color((int)Math.clamp(c.getRed()*v,0,255),(int)Math.clamp(c.getGreen()*v,0,255),(int)Math.clamp(c.getBlue()*v,0,255));}
    private static final class Sprite implements AutoCloseable {
        final BufferedImage im=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);
        final Graphics2D g=im.createGraphics();
        Sprite(){g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF);}
        void rect(Color c,int x,int y,int w,int h){g.setColor(c);g.fillRect(x,y,w,h);}
        void pixel(Color c,int x,int y){rect(c,x,y,1,1);}
        void poly(Color c,int... xy){int n=xy.length/2;int[] x=new int[n],y=new int[n];for(int i=0;i<n;i++){x[i]=xy[2*i];y[i]=xy[2*i+1];}g.setColor(c);g.fillPolygon(x,y,n);}
        void line(Color c,int x,int y,int xx,int yy){g.setColor(c);g.drawLine(x,y,xx,yy);}
        void stroke(Color color,int x,int y,int xx,int yy){g.setStroke(new BasicStroke(3,BasicStroke.CAP_SQUARE,BasicStroke.JOIN_MITER));line(INK,x,y,xx,yy);g.setStroke(new BasicStroke(1));line(color,x,y,xx,yy);}
        void save(Path path)throws Exception{Files.createDirectories(path.getParent());if(!ImageIO.write(im,"png",path.toFile()))throw new IllegalStateException("PNG writer");}
        public void close(){g.dispose();}
    }
    private static void shaft(Sprite s){s.stroke(WOOD,2,13,10,5);s.line(GRIP,2,13,4,11);s.pixel(c(0xc9a477),5,10);}
    private static void diamond(Sprite s,Color base,int x,int y){
        s.poly(INK,x,y-4,x+4,y,x,y+5,x-4,y);
        s.poly(base,x,y-3,x+3,y,x,y+4,x-3,y);
        s.poly(shade(base,1.35),x,y-3,x+1,y,x-3,y);
        s.poly(shade(base,.62),x+1,y,x+3,y,x,y+4);
        s.pixel(shade(base,1.55),x-1,y-1);
    }
    private static void glyph(Sprite s,int j,Color base){
        Color hi=shade(base,1.45),lo=shade(base,.65);
        switch(j){
            case 0 -> {shaft(s);s.poly(INK,4,2,9,1,14,5,15,10,12,10,11,6,8,4,4,5);s.poly(base,5,3,9,2,13,5,14,9,12,8,10,5,8,3,5,4);s.line(hi,6,3,9,3);}
            case 1 -> {shaft(s);s.poly(INK,5,1,10,1,14,5,14,8,10,10,6,7,5,4);s.poly(base,6,2,10,2,13,5,13,7,10,9,7,6);s.line(hi,7,2,10,3);s.line(lo,10,8,13,6);}
            case 2 -> {shaft(s);s.poly(INK,6,2,13,2,15,5,14,8,12,8,11,5,6,5);s.rect(base,7,3,6,1);s.rect(base,12,4,2,3);s.line(hi,7,3,11,3);}
            case 3 -> {s.stroke(WOOD,2,14,11,3);s.line(base,3,12,12,3);s.line(hi,12,3,14,5);s.line(hi,14,5,14,11);s.line(base,14,11,12,11);s.pixel(base,12,10);}
            case 4 -> {s.stroke(WOOD,3,13,6,4);s.stroke(base,6,4,10,1);s.stroke(base,3,13,8,13);s.stroke(base,8,13,12,10);s.line(hi,10,1,12,10);s.line(INK,2,14,13,3);s.line(c(0xdfd7bf),3,13,12,4);s.poly(base,11,2,14,2,14,5);}
            case 5 -> {s.stroke(base,4,10,11,2);s.stroke(base,9,10,3,2);s.line(hi,4,3,7,6);s.line(hi,10,3,8,6);s.rect(INK,1,10,5,5);s.rect(GRIP,2,11,3,3);s.rect(INK,10,10,5,5);s.rect(GRIP,11,11,3,3);s.pixel(hi,7,8);}
            case 6 -> {s.stroke(WOOD,3,14,10,5);s.poly(INK,8,1,13,1,15,4,12,9,8,7,6,4);s.poly(base,9,2,12,2,14,4,12,7,9,6,7,4);s.rect(hi,9,3,3,1);s.pixel(lo,12,5);}
            case 7 -> {shaft(s);s.poly(INK,4,1,9,1,15,6,12,9,7,9,3,5);s.poly(base,5,2,9,2,13,6,11,8,7,8,4,5);s.line(hi,5,2,9,2);s.line(lo,7,7,11,7);}
            case 8 -> {s.poly(INK,2,2,14,2,14,9,8,15,2,9);s.poly(lo,3,3,13,3,13,9,8,14,3,9);s.poly(base,4,4,12,4,12,8,8,12,4,8);s.rect(hi,7,5,2,5);s.rect(hi,5,6,6,2);}
            case 9 -> {s.poly(INK,6,1,10,1,10,6,14,10,14,14,2,14,2,10,6,6);s.poly(base,7,2,9,2,9,7,13,10,13,13,3,13,3,10,7,7);s.rect(lo,4,10,8,3);s.line(hi,4,10,7,10);s.pixel(hi,6,12);}
            case 10 -> {s.stroke(WOOD,2,14,7,9);s.poly(INK,6,2,12,2,15,5,14,9,10,11,6,9,5,5);s.poly(base,7,3,12,3,14,5,13,8,10,10,7,8,6,5);s.line(hi,8,4,12,4);s.line(lo,8,8,12,8);}
            case 11 -> {s.stroke(WOOD,2,14,7,9);s.poly(INK,5,2,11,1,15,5,14,10,9,12,5,9);s.poly(base,6,3,11,2,14,5,13,9,9,11,6,8);s.poly(c(0x24423d),7,4,11,3,13,6,11,9,8,9,7,7);s.line(hi,7,4,10,3);}
            case 12 -> {s.poly(INK,1,3,11,1,15,4,15,13,5,15,1,12);s.poly(base,2,4,11,2,14,5,14,12,5,14,2,11);s.poly(c(0xe4d6aa),4,4,11,3,13,5,6,7);s.rect(lo,4,8,9,4);s.rect(hi,8,8,3,3);s.pixel(hi,6,13);}
            case 13 -> {shaft(s);s.poly(INK,6,2,9,1,9,4,12,6,14,3,15,6,13,9,9,10,6,7);s.poly(base,7,3,8,2,8,5,12,7,14,5,14,6,12,9,9,9,7,7);s.pixel(hi,10,8);}
            case 14 -> {s.rect(INK,3,3,10,3);s.rect(base,4,4,8,1);s.stroke(base,7,5,2,14);s.stroke(base,9,5,14,14);s.line(hi,7,5,7,8);s.rect(INK,6,1,4,3);s.rect(hi,7,2,2,1);s.line(lo,4,11,12,11);}
            default -> throw new IllegalArgumentException();
        }
    }
    private static void material(Sprite s,int j,int tier){
        Color base=c(JOB_COLORS[j]),rim=c(tier==0?0x75b9dc:tier==1?0xb180dc:0x42db9b);
        switch(j%5){
            case 0 -> {diamond(s,base,7,8);diamond(s,rim,11,10);}
            case 1 -> {s.poly(INK,2,5,6,2,13,3,15,7,12,12,5,14,1,10);s.poly(base,3,5,7,3,12,4,14,7,11,11,5,13,2,10);s.line(shade(base,1.4),4,6,9,4);s.rect(rim,8,8,3,2);}
            case 2 -> {s.stroke(WOOD,7,13,7,3);s.poly(INK,2,3,7,4,7,8,3,7);s.poly(base,3,4,6,5,6,7,4,6);s.poly(INK,8,7,14,4,14,9,9,12);s.poly(rim,9,8,13,6,13,9,9,11);s.pixel(shade(base,1.5),4,5);}
            case 3 -> {s.poly(INK,2,7,6,2,12,3,14,7,11,12,7,14,3,12);s.poly(base,3,7,7,3,11,4,13,7,10,11,7,13,4,11);s.line(shade(base,1.4),5,6,8,4);s.rect(rim,7,7,4,3);}
            case 4 -> {s.poly(INK,3,3,13,3,15,6,11,12,5,14,1,10);s.poly(base,4,4,12,4,14,6,10,11,5,13,2,10);s.line(shade(base,1.4),5,5,10,5);s.rect(rim,5,8,5,3);}
        }
        // Two tiny visible rarity accents; distinct from quality of crafted items.
        for(int i=0;i<=tier;i++)s.pixel(rim,2+i*2,15);
        if(tier==2){s.pixel(c(0xe8fff2),13,2);s.pixel(rim,14,1);s.pixel(rim,14,3);}
    }
    private static void badge(Sprite s,int j,int t){
        Color metal=c(METAL[t]);
        s.poly(INK,4,1,12,1,15,5,15,11,8,15,1,11,1,5);
        s.poly(shade(metal,.55),5,2,11,2,14,5,14,10,8,14,2,10,2,5);
        s.poly(metal,5,3,11,3,13,6,13,10,8,13,3,10,3,6);
        diamond(s,c(JOB_COLORS[j]),8,8);
        s.pixel(shade(metal,1.5),5,3);s.pixel(shade(metal,1.5),6,3);
        for(int i=0;i<=t;i++)s.pixel(INK,4+i*2,11);
    }
    private static void blockFace(Sprite s,int j,int face){
        Color tint=c(JOB_COLORS[j]);
        s.rect(c(0x243b35),0,0,16,16);
        for(int y=0;y<16;y++)for(int x=0;x<16;x++){
            int v=(x*17+y*31+j*13+face*5)%9;
            if(v<3)s.pixel(c(0x2d473c),x,y);
            else if(v==3)s.pixel(c(0x1d302b),x,y);
        }
        s.rect(INK,0,0,16,2);s.rect(INK,0,14,16,2);s.rect(INK,0,0,2,16);s.rect(INK,14,0,2,16);
        s.rect(shade(tint,.55),2,2,12,1);s.rect(shade(tint,.55),2,13,12,1);
        for(int x:new int[]{1,14})for(int y:new int[]{1,14})s.pixel(c(0xbaa973),x,y);
        if(face==2){s.rect(c(0x35493d),4,4,8,8);s.rect(c(0x172b28),6,6,4,4);return;}
        s.rect(c(0x12251e),3,3,10,10);
        try(Sprite icon=new Sprite()){
            glyph(icon,j,tint);
            s.g.drawImage(icon.im,4,4,8,8,null);
        }
        if(face==0)s.rect(c(0x5ca67f),5,12,6,1);
    }
    private static void write(BufferedImage image,Path path)throws Exception{
        Files.createDirectories(path.getParent());if(!ImageIO.write(image,"png",path.toFile()))throw new IllegalStateException("PNG writer");
    }
    private static Graphics2D pixelGraphics(BufferedImage im){
        Graphics2D g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);return g;
    }
    private static void fill(Graphics2D g,int color,int x,int y,int w,int h){g.setColor(new Color(color,true));g.fillRect(x,y,w,h);}
    private static void polygon(Graphics2D g,int color,int... coords){
        int n=coords.length/2;int[] x=new int[n],y=new int[n];
        for(int i=0;i<n;i++){x[i]=coords[i*2];y[i]=coords[i*2+1];}
        g.setColor(new Color(color,true));g.fillPolygon(x,y,n);
    }
    private static void crystal(Graphics2D g,int x,int y,int w,int h,int tint){
        polygon(g,0xff152a23,x,y+h/5,x+w/2,y,x+w,y+h/5,x+w,y+h*3/4,x+w/2,y+h,x,y+h*3/4);
        polygon(g,tint,x+1,y+h/5+1,x+w/2,y+2,x+w-1,y+h/5+1,x+w-1,y+h*3/4-1,x+w/2,y+h-2,x+1,y+h*3/4-1);
        polygon(g,0x5577ffbd,x+1,y+h/5+1,x+w/2,y+2,x+w/2,y+h-2,x+1,y+h*3/4-1);
        polygon(g,0x660d3122,x+w/2,y+2,x+w-1,y+h/5+1,x+w-1,y+h*3/4-1,x+w/2,y+h-2);
        fill(g,0xffe6ffec,x+w/4,y+h/4,Math.max(1,w/6),Math.max(1,h/10));
    }
    private static Graphics2D smoothGraphics(BufferedImage im){
        Graphics2D g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);return g;
    }
    private static void frame(Path root,String name,int top,int bottom,int edge,int glow)throws Exception{
        BufferedImage im=new BufferedImage(96,96,BufferedImage.TYPE_INT_ARGB);Graphics2D g=smoothGraphics(im);
        g.setPaint(new GradientPaint(0,0,new Color(edge,true),0,96,new Color(glow,true)));
        g.fill(new java.awt.geom.RoundRectangle2D.Double(1,1,94,94,32,32));
        g.setPaint(new GradientPaint(0,0,new Color(top,true),0,96,new Color(bottom,true)));
        g.fill(new java.awt.geom.RoundRectangle2D.Double(6,6,84,84,26,26));
        g.setColor(new Color(0x4478c5a1,true));g.setStroke(new BasicStroke(1.3f));
        g.draw(new java.awt.geom.RoundRectangle2D.Double(8,8,80,80,23,23));g.dispose();
        write(im,root.resolve("frame/"+name+".png"));
    }
    // Original illustrative dioramas: shaded voxel geometry, not enlarged item sprites.
    private static void cuboid(Graphics2D g,int x,int y,int w,int h,int d,int rgb){
        int top=shade(c(rgb),1.27).getRGB(),side=shade(c(rgb),.67).getRGB();
        polygon(g,top,x,y,x+d,y-d/2,x+w+d,y-d/2,x+w,y);
        polygon(g,side,x+w,y,x+w+d,y-d/2,x+w+d,y+h-d/2,x+w,y+h);
        fill(g,0xff000000|rgb,x,y,w,h);
        g.setColor(new Color(0x33ffffff,true));g.drawLine(x,y,x+w,y);
    }
    private static void tree(Graphics2D g,int x,int y,int size){
        cuboid(g,x,y-size,Math.max(5,size/5),size,size/7,0x77523a);
        cuboid(g,x-size/3,y-size-size/3,size,size/2,size/4,0x376f46);
        cuboid(g,x-size/5,y-size-size/2,size*2/3,size/3,size/5,0x548b49);
        cuboid(g,x-size/2,y-size-size/5,size/2,size/3,size/6,0x2a5538);
    }
    private static void chest(Graphics2D g,int x,int y,int size){
        cuboid(g,x,y,size,size*2/3,size/3,0xa06e37);
        fill(g,0xff443322,x,y+size/4,size,3);
        fill(g,0xffd0a659,x+size/2-3,y+size/4-3,6,9);
        fill(g,0xff70502d,x+3,y+size/4+5,3,size/3);
    }
    private static void ore(Graphics2D g,int x,int y,int size,int tint){
        cuboid(g,x,y,size,size,size/4,0x626e68);
        for(int i=0;i<6;i++){int px=x+4+(i*19+3)%(size-8),py=y+4+(i*13+2)%(size-8);
            fill(g,tint,px,py,Math.max(3,size/8),Math.max(3,size/8));}
    }
    private static void furnace(Graphics2D g,int x,int y,int size){
        cuboid(g,x,y,size,size,size/4,0x666d66);
        fill(g,0xff17201a,x+size/7,y+size/4,size*5/7,size/2);
        fill(g,0xffa84421,x+size/5,y+size/2,size*3/5,size/5);
        fill(g,0xffffb85b,x+size/3,y+size/2,size/5,size/5);
        fill(g,0xffed783a,x+size/2,y+size/3,size/5,size/3);
    }
    private static void bottle(Graphics2D g,int x,int y,int tint){
        cuboid(g,x+8,y-7,10,8,4,0x9d7750);
        polygon(g,0xff9ec6bc,x+8,y,x+18,y,x+18,y+11,x+26,y+19,x+26,y+37,x,y+37,x,y+19,x+8,y+11);
        polygon(g,tint,x+3,y+24,x+23,y+24,x+23,y+34,x+3,y+34);
        fill(g,0xaaffffff,x+3,y+20,3,12);
    }
    private static void book(Graphics2D g,int x,int y,int rgb){
        cuboid(g,x,y,32,8,13,rgb);fill(g,0xffdccda6,x+2,y+2,28,4);
        fill(g,0xffbea15e,x+3,y-3,3,4);
    }
    private static void animal(Graphics2D g,int x,int y,int rgb){
        cuboid(g,x+5,y+18,7,17,4,0x4e3a2a);cuboid(g,x+29,y+18,7,17,4,0x4e3a2a);
        cuboid(g,x,y,39,23,11,rgb);cuboid(g,x+33,y-8,20,20,7,rgb);
        fill(g,0xff242e28,x+47,y-3,3,3);fill(g,0xffc7ae93,x+43,y+7,10,5);
    }
    private static void wheat(Graphics2D g,int x,int y,int rgb){
        for(int i=0;i<4;i++){int px=x+i*8;fill(g,0xff728e48,px,y-20,2,20);
            for(int j=0;j<3;j++){fill(g,0xff000000|rgb,px-3,y-18+j*5,4,3);fill(g,0xff000000|rgb,px+2,y-20+j*5,4,3);}}
    }
    private static void anvil(Graphics2D g,int x,int y){
        cuboid(g,x+8,y+22,50,12,10,0x697b7b);cuboid(g,x+19,y+8,28,20,8,0x687a79);
        cuboid(g,x,y,66,10,12,0x9ba9a5);polygon(g,0xff8c9c99,x,y+2,x-15,y+8,x,y+10);
    }
    private static void gem(Graphics2D g,int x,int y,int rgb){crystal(g,x,y,24,34,0xff000000|rgb);}
    private static BufferedImage illustration(int id){
        BufferedImage im=new BufferedImage(384,144,BufferedImage.TYPE_INT_ARGB);Graphics2D g=smoothGraphics(im);
        boolean outdoor=id==1||id==2||id==3||id==4||id==5||id==6||id==14;
        int sky=outdoor?(id==3?0x467c8b:0x688976):0x243b3b;
        g.setPaint(new GradientPaint(0,0,c(sky),0,144,c(0x14291f)));g.fillRect(0,0,384,144);
        java.util.Random rng=new java.util.Random(4471L+id);
        if(outdoor){
            for(int i=0;i<11;i++){int x=i*38-14,h=32+rng.nextInt(42);
                polygon(g,0xff000000|((i%2==0)?0x355d49:0x456b51),x,82,x,82-h,x+15,82-h,x+15,70-h,x+35,70-h,x+35,82);}
            for(int i=0;i<5;i++)tree(g,15+i*88,91,25+rng.nextInt(15));
        }else{
            for(int y=3;y<92;y+=20)for(int x=-20;x<384;x+=42){
                int xx=x+(y%40==3?0:20),rgb=0x30423c+rng.nextInt(0x090909);
                fill(g,0xff000000|rgb,xx,y,40,18);
            }
            fill(g,0xff192b25,0,84,384,5);
            for(int x:new int[]{37,346}){fill(g,0xff503e29,x,19,5,45);fill(g,0xffd8a85a,x-5,33,15,12);fill(g,0xffffdda1,x-2,35,9,8);}
        }
        // Platform/floor with block seams and distinct work area colors.
        int ground=outdoor?0x59744a:0x46534a;
        polygon(g,0xff000000|ground,0,95,384,95,384,144,0,144);
        for(int i=0;i<14;i++){int x=i*31-17;g.setColor(new Color(0x25302520,true));g.drawLine(x,95,x+30,144);}
        for(int y=100;y<145;y+=15){g.setColor(new Color(0x30302520,true));g.drawLine(0,y,384,y);}
        switch(id){
            case 0 -> {ore(g,80,54,47,0xff55cce5);ore(g,125,78,35,0xffd8ab56);ore(g,260,55,47,0xff63e0b0);ore(g,224,91,30,0xff75badd);
                cuboid(g,171,47,12,69,7,0x826240);cuboid(g,229,47,12,69,7,0x826240);cuboid(g,171,38,70,12,8,0xa17b4b);
                polygon(g,0xff152322,183,51,229,51,229,114,183,114);chest(g,189,102,24);}
            case 1 -> {tree(g,105,117,65);tree(g,225,112,78);tree(g,285,112,49);for(int i=0;i<3;i++)cuboid(g,150+i*21,105-i*5,24,17,10,0x9b7049); }
            case 2 -> {for(int row=0;row<3;row++){int yy=92+row*16;fill(g,0xff62482d,61,yy-3,255,13);for(int i=0;i<6;i++)wheat(g,65+i*42,yy+7,0xd7b95e);}fill(g,0xff497e8a,57,104,261,5);}
            case 3 -> {fill(g,0xff315f76,0,91,384,53);for(int i=0;i<26;i++)fill(g,0x553cc5d4,rng.nextInt(360),94+rng.nextInt(46),12+rng.nextInt(24),1);
                for(int i=0;i<5;i++)cuboid(g,80+i*31,102-i*4,32,9,8,0x98704a);g.setColor(c(0xd0b88c));g.setStroke(new BasicStroke(3));g.drawLine(203,105,254,51);
                g.setStroke(new BasicStroke(1));g.drawLine(254,51,288,112);fill(g,0xffcf6c56,284,109,7,4); }
            case 4 -> {tree(g,106,119,70);tree(g,261,109,63);animal(g,161,87,0x9a7958);animal(g,226,100,0x665c4a);cuboid(g,135,113,24,10,7,0x766348);}
            case 5 -> {for(int i=0;i<12;i++){int x=70+i*21,y=98+i%3*11;wheat(g,x,y,0x82bd6d);fill(g,i%2==0?0xffd37691:0xffe6d574,x+4,y-22,7,6);}chest(g,181,106,34);}
            case 6 -> {for(int x=72;x<310;x+=35)cuboid(g,x,85,5,37,4,0x9c7650);fill(g,0xff98764e,72,94,245,5);animal(g,121,99,0xe2ddd1);animal(g,221,92,0x7d6957);}
            case 7 -> {furnace(g,99,53,62);anvil(g,210,85);cuboid(g,169,112,28,7,8,0xa0aaa6);cuboid(g,194,115,24,6,6,0x879594);}
            case 8 -> {cuboid(g,89,101,43,16,13,0x94714d);cuboid(g,240,101,43,16,13,0x94714d);
                for(int x:new int[]{112,257}){fill(g,0xff7c5c3c,x+8,46,6,57);cuboid(g,x,61,22,25,5,0xb0bec0);cuboid(g,x+5,47,13,14,4,0xd4dedb);fill(g,0xff7d8c8d,x+3,88,7,16);fill(g,0xff7d8c8d,x+13,88,7,16);}anvil(g,169,100);}
            case 9 -> {cuboid(g,98,90,183,26,17,0x896943);bottle(g,117,53,0xffbc75c8);bottle(g,167,46,0xff6ed2b2);bottle(g,220,57,0xffd67b60);bottle(g,251,50,0xff6a9cdb);}
            case 10 -> {furnace(g,99,52,54);cuboid(g,167,91,111,25,16,0x9b7650);cuboid(g,178,80,38,9,11,0xc58b49);fill(g,0xffb86a42,230,83,27,11);fill(g,0xffdbc16e,233,80,20,5);}
            case 11 -> {cuboid(g,95,96,185,24,19,0x66594b);for(int i=0;i<5;i++)gem(g,118+30*i,63+i%2*4,new int[]{0x67dcb3,0x82bce1,0xc18ede,0xe5c16e,0x70d69b}[i]);}
            case 12 -> {for(int x:new int[]{84,252}){cuboid(g,x,40,48,76,11,0x795b3e);for(int y=47;y<107;y+=15)for(int i=0;i<4;i++)fill(g,0xff000000|new int[]{0x8e454e,0x637b99,0xbda868,0x5f916e}[i],x+4+i*10,y,7,12);}
                cuboid(g,157,94,61,23,15,0x544366);book(g,169,80,0x9b444c);gem(g,177,49,0x9c76d5);}
            case 13 -> {for(int i=0;i<4;i++){cuboid(g,88+i*48,91,39,23,12,0x787e74);fill(g,0xffc64b37,96+i*48,92,20,4);}
                for(int i=0;i<3;i++){cuboid(g,135+i*42,60,28,24,8,0x9e784b);fill(g,0xffd5a35b,139+i*42,65,20,6);}fill(g,0xffe95b42,112,119,156,3);}
            case 14 -> {for(int i=0;i<3;i++)cuboid(g,103+i*56,94-i*12,56,28+i*8,18,0xa5a394);
                cuboid(g,180,52,69,34,22,0xc5b49b);fill(g,0xff3d5149,194,62,18,17);fill(g,0xff3d5149,222,62,18,17);}
            case 15 -> {furnace(g,88,55,48);anvil(g,153,87);chest(g,248,83,43);}
            case 16 -> {book(g,104,102,0x567b73);book(g,245,101,0x876b42);g.setColor(c(0x8dd3b2));g.setStroke(new BasicStroke(3));g.drawLine(192,48,135,91);g.drawLine(192,48,249,91);gem(g,180,23,0x49d8a0);gem(g,124,69,0x8cbde5);gem(g,239,69,0xc49dd9);}
            case 17 -> {for(int i=0;i<3;i++){cuboid(g,96+66*i,65,58,50,14,0x6a795d);gem(g,113+66*i,72,new int[]{0x6ed9af,0xe4c26c,0xa888d7}[i]);}}
            case 18 -> {chest(g,144,75,92);gem(g,104,94,0x4cd69b);gem(g,248,92,0xdac26a);}
            case 19 -> {cuboid(g,95,89,55,31,16,0x8b8d85);cuboid(g,157,60,60,60,18,0xc0a363);cuboid(g,224,99,53,21,15,0x9a7051);gem(g,175,23,0x72d9ab);}
            case 20 -> {cuboid(g,112,92,160,29,18,0x846947);anvil(g,157,62);bottle(g,240,55,0xff7cb6b0);}
        }
        // Faint atmospheric light, vignette and rounded image corners.
        g.setPaint(new java.awt.RadialGradientPaint(new java.awt.geom.Point2D.Float(192,53),210,new float[]{0f,1f},new Color[]{new Color(0x00ffffff,true),new Color(0x9a07160f,true)}));g.fillRect(0,0,384,144);
        g.dispose();return im;
    }
    private static void generateGui(Path root)throws Exception{
        BufferedImage banner=new BufferedImage(2336,208,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=smoothGraphics(banner);
        g.setClip(new java.awt.geom.RoundRectangle2D.Double(0,0,2336,208,28,28));
        g.setPaint(new GradientPaint(0,0,c(0x203b32),0,208,c(0x081b14)));g.fillRect(0,0,2336,208);
        g.drawImage(illustration(7),690,-43,956,358,null);
        g.drawImage(illustration(0),0,-42,790,296,null);
        g.drawImage(illustration(14),1546,-42,790,296,null);
        g.setPaint(new GradientPaint(0,0,new Color(0xe9081913,true),935,0,new Color(0x20081913,true)));g.fillRect(0,0,935,208);
        g.setPaint(new GradientPaint(1410,0,new Color(0x20081913,true),2336,0,new Color(0xf0081913,true)));g.fillRect(1410,0,926,208);
        g.setPaint(new GradientPaint(0,0,new Color(0x5507100d,true),0,208,new Color(0x9e06140d,true)));g.fillRect(0,0,2336,208);
        g.setColor(c(0xa6c9a1));g.setStroke(new BasicStroke(3));g.drawLine(30,8,2306,8);g.setColor(c(0x44866c));g.drawLine(30,200,2306,200);
        g.dispose();write(banner,root.resolve("banner.png"));
        BufferedImage logo=new BufferedImage(128,128,BufferedImage.TYPE_INT_ARGB);g=smoothGraphics(logo);g.scale(4,4);
        polygon(g,0xff172b23,16,0,31,9,31,23,16,32,1,23,1,9);
        polygon(g,0xffcfb67b,16,2,29,10,29,22,16,30,3,22,3,10);
        polygon(g,0xff163a2c,16,4,27,11,27,21,16,28,5,21,5,11);
        crystal(g,9,6,14,20,0xff36d998);g.dispose();write(logo,root.resolve("logo.png"));
        for(int j=0;j<JOBS.length;j++)write(illustration(j),root.resolve("profession/"+JOBS[j]+".png"));
        for(int i=0;i<6;i++)write(illustration(15+i),root.resolve("nav/"+i+".png"));
        frame(root,"outer",0xff10291f,0xff081a14,0xff87d8b8,0xff278e69);
        frame(root,"normal",0xff17382b,0xff0f251c,0xff4c8069,0xff2b5845);
        frame(root,"selected",0xff255f46,0xff143d2b,0xff66f8c1,0xff36c18d);
        frame(root,"danger",0xff552c2b,0xff301918,0xffd98b7e,0xff95534a);
        frame(root,"track",0xff091a13,0xff091a13,0xff426953,0xff294c3b);
        frame(root,"header",0xff153e2e,0xff0b251a,0xff6ba98a,0xff38735a);
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=1)throw new IllegalArgumentException("output directory");
        Path root=Path.of(args[0]).resolve("assets/emerxld/textures");int count=0;
        for(int j=0;j<JOBS.length;j++){
            for(int t=0;t<TIERS.length;t++){
                try(Sprite s=new Sprite()){glyph(s,j,c(METAL[t]));if(t>=3){s.pixel(c(METAL[t]),1,1);if(t==4)s.pixel(c(0xcaffdf),2,1);}s.save(root.resolve("item/"+JOBS[j]+"_tool_"+TIERS[t]+".png"));count++;}
                try(Sprite s=new Sprite()){badge(s,j,t);s.save(root.resolve("item/"+JOBS[j]+"_gear_"+TIERS[t]+".png"));count++;}
            }
            for(int t=0;t<MATERIALS.length;t++)try(Sprite s=new Sprite()){material(s,j,t);s.save(root.resolve("item/"+JOBS[j]+"_material_"+MATERIALS[t]+".png"));count++;}
            String[] faces={"side","top","bottom"};
            for(int f=0;f<3;f++)try(Sprite s=new Sprite()){blockFace(s,j,f);s.save(root.resolve("block/"+JOBS[j]+"_workshop_"+faces[f]+".png"));count++;}
        }
        if(count!=240)throw new AssertionError("Unexpected texture count: "+count);
        generateGui(root.resolve("gui"));
        System.out.println("Generated 29 GUI textures.");
        System.out.println("Generated "+count+" original EMERXLD textures.");
    }
}
