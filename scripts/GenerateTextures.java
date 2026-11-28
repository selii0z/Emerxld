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
    private static void generateGui(Path root)throws Exception{
        BufferedImage banner=new BufferedImage(2336,208,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=smoothGraphics(banner);g.scale(4,4);
        g.clip(new java.awt.geom.RoundRectangle2D.Double(0,0,584,52,10,10));
        g.setPaint(new GradientPaint(0,0,c(0x123126),0,52,c(0x081b14)));g.fillRect(0,0,584,52);
        polygon(g,0xff1a382d,0,45,55,23,96,39,160,14,213,38,274,9,320,36,367,16,428,40,492,19,584,42,584,52,0,52);
        polygon(g,0xff10291f,0,44,74,40,132,48,210,29,270,43,344,30,412,47,496,33,584,45,584,52,0,52);
        var arch=new java.awt.geom.RoundRectangle2D.Double(252,4,80,48,12,12);
        g.setPaint(new GradientPaint(0,4,c(0x2a664f),0,52,c(0x0a2419)));g.fill(arch);
        g.setColor(c(0x71d2ae));g.setStroke(new BasicStroke(.8f));g.draw(arch);
        crystal(g,281,9,22,32,0xff35d994);crystal(g,261,31,11,15,0xff278866);crystal(g,312,29,11,17,0xff35ab80);
        g.dispose();write(banner,root.resolve("banner.png"));
        BufferedImage logo=new BufferedImage(128,128,BufferedImage.TYPE_INT_ARGB);g=smoothGraphics(logo);g.scale(4,4);
        polygon(g,0xff172b23,16,0,31,9,31,23,16,32,1,23,1,9);
        polygon(g,0xffcfb67b,16,2,29,10,29,22,16,30,3,22,3,10);
        polygon(g,0xff163a2c,16,4,27,11,27,21,16,28,5,21,5,11);
        crystal(g,9,6,14,20,0xff36d998);g.dispose();write(logo,root.resolve("logo.png"));
        for(int j=0;j<JOBS.length;j++){
            BufferedImage scene=new BufferedImage(936,184,BufferedImage.TYPE_INT_ARGB);g=smoothGraphics(scene);g.scale(4,4);
            g.clip(new java.awt.geom.RoundRectangle2D.Double(0,0,234,46,10,10));
            g.setPaint(new GradientPaint(0,0,c(0x193e30),0,46,c(0x0c251b)));g.fillRect(0,0,234,46);
            polygon(g,0xff25473a,0,38,45,20,80,40,124,13,163,36,198,10,234,24,234,46,0,46);
            fill(g,0xff173127,0,39,234,7);
            try(Sprite icon=new Sprite()){glyph(icon,j,c(JOB_COLORS[j]));g.drawImage(icon.im,188,4,38,38,null);}
            g.setPaint(new GradientPaint(0,0,new Color(0x9906120d,true),186,0,new Color(0x0006120d,true)));g.fillRect(0,0,186,46);
            g.dispose();write(scene,root.resolve("profession/"+JOBS[j]+".png"));
        }
        for(int i=0;i<6;i++){
            BufferedImage im=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);g=smoothGraphics(im);g.scale(4,4);
            Color a=c(0xc8f1db),b=c(0x53c799);
            g.setStroke(new BasicStroke(1.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.setColor(b);
            switch(i){
                case 0 -> {g.drawRoundRect(1,2,14,12,3,3);for(int y=5;y<13;y+=3){g.fillOval(3,y-1,2,2);g.drawLine(7,y,12,y);}}
                case 1 -> {g.drawLine(8,4,4,12);g.drawLine(8,4,12,12);g.setColor(a);g.fillOval(5,1,6,6);g.fillOval(1,9,6,6);g.fillOval(9,9,6,6);}
                case 2 -> {for(int y=2;y<14;y+=5)for(int x=2;x<14;x+=5)g.fillRoundRect(x,y,4,4,1,1);}
                case 3 -> {g.fillRoundRect(2,6,12,9,2,2);g.setColor(a);g.drawLine(8,5,8,14);g.drawLine(1,5,15,5);g.drawOval(3,1,5,4);g.drawOval(8,1,5,4);}
                case 4 -> {g.fillRoundRect(2,9,3,5,1,1);g.setColor(a);g.fillRoundRect(6,5,3,9,1,1);g.setColor(b);g.fillRoundRect(10,2,3,12,1,1);}
                case 5 -> {g.setStroke(new BasicStroke(2.5f));g.drawOval(4,4,8,8);for(int n=0;n<8;n++){double angle=n*Math.PI/4;g.drawLine((int)Math.round(8+5*Math.cos(angle)),(int)Math.round(8+5*Math.sin(angle)),(int)Math.round(8+7*Math.cos(angle)),(int)Math.round(8+7*Math.sin(angle)));}}
            }
            g.dispose();write(im,root.resolve("nav/"+i+".png"));
        }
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
