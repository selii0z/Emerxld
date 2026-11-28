package fr.selii0z.emerxld.equipment;
import fr.selii0z.emerxld.progression.Profession;
import fr.selii0z.emerxld.quality.CraftSignature;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import java.util.List;

/** Auxiliary profession equipment; hold in the offhand for its level-gated bonus. */
public final class ProfessionalItem extends Item {
    private final Profession profession;
    private final EquipmentTier tier;
    public ProfessionalItem(Profession profession,EquipmentTier tier,Properties props){
        super(props);this.profession=profession;this.tier=tier;
    }
    public Profession profession(){return profession;}
    public EquipmentTier tier(){return tier;}
    @Override public boolean isFoil(ItemStack stack){return tier.ordinal()>=2||CraftSignature.quality(stack).ordinal()>=4||super.isFoil(stack);}
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag){
        super.appendHoverText(stack,context,lines,flag);
        lines.add(Component.translatable("emerxld.equipment.requirement",profession.label(),tier.level()).withStyle(ChatFormatting.GOLD));
        lines.add(Component.translatable("emerxld.equipment.xp",tier.xpPercent()).withStyle(ChatFormatting.GREEN));
        lines.add(Component.translatable("emerxld.equipment.offhand").withStyle(ChatFormatting.GRAY));
        CraftSignature.appendTooltip(stack,lines);
    }
}
