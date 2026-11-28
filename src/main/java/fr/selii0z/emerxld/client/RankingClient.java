package fr.selii0z.emerxld.client;
import net.minecraft.client.Minecraft;
import fr.selii0z.emerxld.ranking.RankingNetwork;
public final class RankingClient{
    private RankingClient(){}
    public static void receive(RankingNetwork.Result r){
        if(Minecraft.getInstance().screen instanceof ProfessionScreen screen)screen.acceptRanking(r);
    }
}
