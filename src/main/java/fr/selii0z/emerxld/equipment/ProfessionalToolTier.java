package fr.selii0z.emerxld.equipment;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/** Keeps vanilla harvest requirements and repair materials, while scaling speed and life. */
record ProfessionalToolTier(EquipmentTier stage) implements Tier {
    private Tier vanilla(){return stage.ordinal()<3?Tiers.DIAMOND:Tiers.NETHERITE;}
    @Override public int getUses(){return ToolStats.durability(stage);}
    @Override public float getSpeed(){return ToolStats.speed(stage);}
    @Override public float getAttackDamageBonus(){return vanilla().getAttackDamageBonus();}
    @Override public TagKey<Block> getIncorrectBlocksForDrops(){return vanilla().getIncorrectBlocksForDrops();}
    @Override public int getEnchantmentValue(){return vanilla().getEnchantmentValue();}
    @Override public Ingredient getRepairIngredient(){return vanilla().getRepairIngredient();}
}
