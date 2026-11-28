package fr.selii0z.emerxld.gameplay;

import com.mojang.logging.LogUtils;
import fr.selii0z.emerxld.progression.*;
import fr.selii0z.emerxld.storage.ProfileLifecycle;
import fr.selii0z.emerxld.equipment.ProfessionalEquipment;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import org.slf4j.Logger;
import java.io.IOException;

public final class ProfessionEvents {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final TagKey<Block> ORES = blockTag("c", "ores");
    private static final TagKey<Block> HERBS = blockTag("emerxld", "herbs");
    private static final TagKey<Block> BUILDING = blockTag("emerxld", "building");
    private static final TagKey<Item> JEWELRY = itemTag("emerxld", "jewelry");
    private static final TagKey<Item> ENGINEERING = itemTag("emerxld", "engineering");
    private static final TagKey<Item> COOKING = itemTag("emerxld", "cooking");
    private static final TagKey<Item> FORGING = itemTag("emerxld", "forging");
    private static final TagKey<Item> ARMOR = itemTag("emerxld", "armor");
    private ProfessionEvents() {}

    private static TagKey<Block> blockTag(String ns, String path) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(ns, path));
    }
    private static TagKey<Item> itemTag(String ns, String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(ns, path));
    }
    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ProfessionEvents::onBreak);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ProfessionEvents::onPlace);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ProfessionEvents::onFish);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ProfessionEvents::onDeath);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ProfessionEvents::onBreed);
        NeoForge.EVENT_BUS.addListener(ProfessionEvents::onCraft);
        NeoForge.EVENT_BUS.addListener(ProfessionEvents::onSmelt);
        NeoForge.EVENT_BUS.addListener(ProfessionEvents::onEnchant);
        NeoForge.EVENT_BUS.addListener(ProfessionEvents::onLogout);
        NeoForge.EVENT_BUS.addListener(ProfessionEvents::onStop);
        BrewingExperience.register();
        AdvancedHarvest.register();
        AdvancedCraftSkills.register();
        ArtisanSkills.register();
    }
    static boolean eligible(Entity entity) {
        return entity instanceof ServerPlayer p && !(p instanceof FakePlayer)
            && !p.isCreative() && !p.isSpectator();
    }

    /** Only trusted server-side actions may call this entry point. */
    public static long award(Entity entity, Profession profession, long xp) {
        if (!eligible(entity) || xp <= 0) return 0;
        ServerPlayer player = (ServerPlayer) entity;
        try {
            ProfessionProgress progress = ProfileLifecycle.profile(player).get(profession);
            int before = progress.level();
            long balanced = fr.selii0z.emerxld.server.ServerOptions.get(player.getServer()).scaleXp(profession,ProfessionBalance.scale(profession,xp));
            if(balanced==0)return 0;
            long enhanced = SkillEffects.enhanceXp(player, profession, progress, balanced);
            long allowed = ExperienceLimiter.allow(player, profession, enhanced);
            progress.grantXp(allowed);
            // Discovery opportunities track original action value, not the progression multiplier.
            long discoveryXp=enhanced<=0?0:Math.min(xp,(long)Math.floor(xp*((double)allowed/enhanced)));
            fr.selii0z.emerxld.materials.MaterialDiscovery.tryDiscover(player, profession, progress, discoveryXp);
            if (progress.level() > before) {
                player.sendSystemMessage(Component.translatable("emerxld.level_up", profession.label(), progress.level()));
            }
            return allowed;
        } catch (IOException e) {
            LOGGER.error("Cannot grant EMERXLD XP for {}", player.getUUID(), e);
            return 0;
        }
    }

    private static void onBreak(BlockEvent.BreakEvent e) {
        if (e.isCanceled() || !(e.getLevel() instanceof ServerLevel level)) return;
        boolean placed = PlacementHistory.get(level).removeResource(e.getPos());
        if (!eligible(e.getPlayer())) return;
        BlockState s = e.getState();
        Block b = s.getBlock();
        if (s.is(ORES)) {
            if (placed) return;
            if (!e.getPlayer().hasCorrectToolForDrops(s)) return;
            int xp = s.is(Blocks.DIAMOND_ORE) || s.is(Blocks.DEEPSLATE_DIAMOND_ORE)
                || s.is(Blocks.EMERALD_ORE) || s.is(Blocks.DEEPSLATE_EMERALD_ORE)
                || s.is(Blocks.ANCIENT_DEBRIS) ? 50 : 12;
            AdvancedHarvest.remember(e,Profession.MINER,award(e.getPlayer(), Profession.MINER, xp));
        } else if (s.is(BlockTags.LOGS)) {
            if (placed) return;
            AdvancedHarvest.remember(e,Profession.LUMBERJACK,award(e.getPlayer(), Profession.LUMBERJACK, 5));
        } else if (b instanceof CropBlock crop) {
            if (crop.isMaxAge(s)) AdvancedHarvest.remember(e,Profession.FARMER,award(e.getPlayer(), Profession.FARMER, 5));
        } else if (s.is(Blocks.NETHER_WART)) {
            if (s.getValue(NetherWartBlock.AGE) == 3) AdvancedHarvest.remember(e,Profession.FARMER,award(e.getPlayer(), Profession.FARMER, 8));
        } else if (s.is(HERBS)) {
            if (placed) return;
            AdvancedHarvest.remember(e,Profession.HERBALIST,award(e.getPlayer(), Profession.HERBALIST, 3));
        }
    }
    private static void onPlace(BlockEvent.EntityPlaceEvent e) {
        if (e.isCanceled() || !(e.getLevel() instanceof ServerLevel level)) return;
        if (e instanceof BlockEvent.EntityMultiPlaceEvent multi) {
            for (var snapshot : multi.getReplacedBlockSnapshots())
                recordPlacement(level, snapshot.getPos(), level.getBlockState(snapshot.getPos()), e.getEntity());
        } else {
            recordPlacement(level, e.getPos(), e.getPlacedBlock(), e.getEntity());
        }
    }
    private static void recordPlacement(ServerLevel level, BlockPos pos, BlockState state, Entity actor) {
        PlacementHistory history = PlacementHistory.get(level);
        if (state.is(ORES) || state.is(BlockTags.LOGS) || state.is(HERBS)) history.markResource(pos);
        if (eligible(actor) && state.is(BUILDING) && history.firstBuild(pos))
            award(actor, Profession.ARCHITECT, 1);
    }
    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer player) ExperienceLimiter.remove(player);
    }
    private static void onStop(ServerStoppingEvent e) {
        ExperienceLimiter.clear(e.getServer());
    }
    private static void onFish(ItemFishedEvent e) {
        if (e.isCanceled() || !eligible(e.getEntity()) || e.getDrops().stream().noneMatch(s -> !s.isEmpty())) return;
        ServerPlayer player=(ServerPlayer)e.getEntity();
        SkillEffects.fishingBonus(player,e.getDrops());
        award(player, Profession.FISHER, 25);
    }
    private static void onDeath(LivingDeathEvent e) {
        if (e.isCanceled() || !(e.getEntity() instanceof Mob)) return;
        long allowed=0;
        if (e.getEntity() instanceof Enemy)
            allowed=award(e.getSource().getEntity(), Profession.HUNTER, 15);
        else if (e.getEntity() instanceof Animal animal && !animal.isBaby())
            allowed=award(e.getSource().getEntity(), Profession.HUNTER, 5);
        if(allowed>0)AdvancedCraftSkills.rememberKill(e);
    }
    private static void onBreed(BabyEntitySpawnEvent e) {
        if (!e.isCanceled() && e.getChild() != null && e.getParentA() instanceof Animal){
            long allowed=award(e.getCausedByPlayer(), Profession.BREEDER, 30);
            if(allowed>0)AdvancedHarvest.rememberBirth(e);
        }
    }
    private static void onCraft(PlayerEvent.ItemCraftedEvent e) {
        ItemStack stack = e.getCrafting();
        if (stack.isEmpty()) return;
        Item item = stack.getItem();
        int count = Math.min(stack.getCount(), 64);
        if (stack.is(JEWELRY)) award(e.getEntity(), Profession.JEWELER, 25L * count);
        else if (stack.is(ENGINEERING)) {
            long allowed=award(e.getEntity(), Profession.ENGINEER, 20L * count);
            if(allowed>0&&e.getEntity() instanceof ServerPlayer player)ArtisanSkills.engineering(player,stack);
        }
        else if (stack.is(ARMOR) || item instanceof ArmorItem || item instanceof ShieldItem)
            award(e.getEntity(), Profession.ARMORER, 40L * count);
        else if (stack.is(FORGING) || item instanceof DiggerItem || item instanceof SwordItem)
            award(e.getEntity(), Profession.BLACKSMITH, 25L * count);
        else if (stack.is(COOKING)) award(e.getEntity(), Profession.COOK, 8L * count);
    }
    private static void onSmelt(PlayerEvent.ItemSmeltedEvent e) {
        ItemStack stack = e.getSmelting();
        if (stack.is(COOKING)) award(e.getEntity(), Profession.COOK, 5L * Math.min(stack.getCount(), 64));
    }
    private static void onEnchant(PlayerEnchantItemEvent e) {
        if (!e.getEnchantments().isEmpty()){
            long allowed=award(e.getEntity(), Profession.ENCHANTER, 20L * e.getEnchantments().size());
            if(allowed>0&&e.getEntity() instanceof ServerPlayer player)ArtisanSkills.enchant(player);
        }
    }
}
