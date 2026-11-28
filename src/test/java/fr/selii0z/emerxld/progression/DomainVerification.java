package fr.selii0z.emerxld.progression;
import fr.selii0z.emerxld.storage.*;
import fr.selii0z.emerxld.materials.*;
import fr.selii0z.emerxld.quality.*;
import java.util.*;
import java.nio.file.*;
import java.io.*;
public final class DomainVerification {
 static int checks;
 static void check(boolean b){checks++; if(!b)throw new AssertionError("check "+checks);}
 public static void main(String[] args)throws Exception{
  for(int n=1;n<=200;n++){check(LevelCurve.level(LevelCurve.threshold(n))==n);if(n>1)check(LevelCurve.level(LevelCurve.threshold(n)-1)==n-1);}
  System.out.println("PASS level curve");
  var profile=new PlayerProfessions();check(profile.totalLevel()==15);
  for(var prof:Profession.values()){
    var p=profile.get(prof);check(!p.upgrade(0,0));p.grantXp(Long.MAX_VALUE);check(p.level()==200);check(p.availablePoints()==40);check(!p.upgrade(0,1));
    for(int b=0;b<2;b++)for(int n=0;n<5;n++)for(int r=0;r<4;r++)check(p.upgrade(b,n));
    check(!p.upgrade(2,0));check(p.spentPoints()==40);p.resetSkills();for(int n=0;n<5;n++)for(int r=0;r<4;r++)check(p.upgrade(2,n));
    for(int b=0;b<3;b++)for(int n=0;n<5;n++)check(!SkillCatalog.name(prof,b,n).isBlank());
    for(int i=35;i<50;i++)check(p.discover(i));check(Long.bitCount(p.discoveries())==50);check(!p.discover(49));
    for(int n:RewardMilestones.levels()){check(p.claimReward(n));check(!p.claimReward(n));}
    check(Long.bitCount(p.rewardMask())==24);for(int n=10;n<=50;n+=10){check(p.claimCollection(n));check(!p.claimCollection(n));}
  }
  check(profile.totalLevel()==3000);check(profile.masteredCount()==15);System.out.println("PASS all 15 professions, 750 entries, 435 claims");
  for(int n=1;n<=200;n++)for(int points=0;points<=20;points++){double sum=0;for(double v:QualityRoll.probabilities(n,points)){check(v>=0);sum+=v;}check(Math.abs(sum-100)<1e-8);}
  check(QualityRoll.roll(200,20,.995)==6);check(QualityRoll.roll(1,0,.999)==2);System.out.println("PASS quality distributions");
  check(DiscoveryChance.chance(MaterialTier.RARE,74,20,10)==0);check(DiscoveryChance.chance(MaterialTier.RARE,200,0,10)>.00599);check(DiscoveryChance.chance(MaterialTier.RARE,200,20,10)>DiscoveryChance.chance(MaterialTier.RARE,200,0,10));System.out.println("PASS discoveries");
  Path dir=Files.createTempDirectory("emerxld-test");try{
  UUID id=UUID.randomUUID();var store=new ProfileStore(dir);var p=store.get(id).get(Profession.MINER);p.grantXp(Long.MAX_VALUE);check(p.claimReward(50));check(p.claimCollection(20));check(p.upgrade(0,0));store.unload(id);var re=new ProfileStore(dir);p=re.get(id).get(Profession.MINER);check(p.level()==200&&p.ranks()[0]==1);check(!p.claimReward(50)&&!p.claimCollection(20));re.wipe(id);check(new ProfileStore(dir).get(id).get(Profession.MINER).level()==1);
  Properties old=new Properties();old.setProperty("schema","1");for(var pr:Profession.values()){old.setProperty(pr.id()+".xp",Long.toString(pr==Profession.MINER?LevelCurve.threshold(50):0));old.setProperty(pr.id()+".claimed",pr==Profession.MINER?"10,25":"");}Path file=dir.resolve(id+".properties");try(var out=Files.newOutputStream(file)){old.store(out,"old");}re=new ProfileStore(dir);p=re.get(id).get(Profession.MINER);check(p.level()==50&&p.availablePoints()==10&&Long.bitCount(p.discoveries())==5);check(!p.claimReward(25));re.unload(id);try(var in=Files.newInputStream(file)){old.load(in);}check("4".equals(old.getProperty("schema")));old.setProperty("miner.discoveries",Long.toString(1L<<19));try(var out=Files.newOutputStream(file)){old.store(out,"bad");}try{new ProfileStore(dir).get(id);throw new AssertionError("accepted corrupt");}catch(IOException expected){}System.out.println("PASS persistence, migration, wipe, invalid save rejection");
  }finally{try(var files=Files.walk(dir)){for(Path f:files.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(f);}}
  System.out.println("PASS "+checks+" assertions");
 }
}
