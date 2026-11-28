package fr.selii0z.emerxld.gameplay;

import fr.selii0z.emerxld.progression.Profession;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.brewing.PotionBrewEvent;
import net.neoforged.neoforge.event.brewing.PlayerBrewedPotionEvent;
import java.util.UUID;

/** XP belongs to the player collecting a freshly transformed potion, not to an unattended machine. */
final class BrewingExperience {
    private static final String TOKEN = "emerxld_brew_token";
    private static final ThreadLocal<ItemStack[]> BEFORE = new ThreadLocal<>();
    private BrewingExperience() {}
    static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BrewingExperience::before);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BrewingExperience::after);
        NeoForge.EVENT_BUS.addListener(BrewingExperience::take);
    }
    private static void before(PotionBrewEvent.Pre e) {
        BEFORE.remove();
        if (e.isCanceled()) return;
        ItemStack[] snapshots = new ItemStack[Math.min(3, e.getLength())];
        for (int i = 0; i < snapshots.length; i++) snapshots[i] = e.getItem(i).copy();
        BEFORE.set(snapshots);
    }
    private static void after(PotionBrewEvent.Post e) {
        ItemStack[] previous = BEFORE.get();
        BEFORE.remove();
        if (previous == null) return;
        for (int i = 0; i < Math.min(previous.length, e.getLength()); i++) {
            ItemStack stack = e.getItem(i);
            if (stack.isEmpty() || !stack.has(DataComponents.POTION_CONTENTS)
                || ItemStack.isSameItemSameComponents(previous[i], stack)) continue;
            var potion = stack.get(DataComponents.POTION_CONTENTS);
            if (potion == null || potion.is(Potions.WATER)) continue;
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putUUID(TOKEN, UUID.randomUUID()));
        }
    }
    private static void take(PlayerBrewedPotionEvent e) {
        if (!ProfessionEvents.eligible(e.getEntity())) return;
        ItemStack stack = e.getStack();
        CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null) return;
        CompoundTag tag = custom.copyTag();
        if (!tag.hasUUID(TOKEN)) return;
        UUID token = tag.getUUID(TOKEN);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, nbt -> nbt.remove(TOKEN));
        ServerPlayer player = (ServerPlayer) e.getEntity();
        if (BrewClaims.get(player.serverLevel()).claim(token))
            ProfessionEvents.award(player, Profession.ALCHEMIST, 25);
    }
}
