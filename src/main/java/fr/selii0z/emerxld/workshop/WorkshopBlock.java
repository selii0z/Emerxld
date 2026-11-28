package fr.selii0z.emerxld.workshop;
import fr.selii0z.emerxld.progression.Profession;
import net.minecraft.world.level.block.Block;
public final class WorkshopBlock extends Block {
    private final Profession profession;
    public WorkshopBlock(Profession profession,Properties properties){super(properties);this.profession=profession;}
    public Profession profession(){return profession;}
}
