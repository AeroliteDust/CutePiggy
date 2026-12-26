package net.cutepiggy.entity;

import net.cutepiggy.init.ModEntities;
import net.cutepiggy.init.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

public final class PiggyEvents {
    private PiggyEvents() {}

    public static void register(IEventBus bus) {
        bus.addListener(PiggyEvents::keepPiggySpecies);
        bus.addListener(PiggyEvents::adjustPork);
        bus.addListener(PiggyEvents::boostPiggy);
        bus.addListener(PiggyEvents::stampPig);
        bus.addListener(PiggyEvents::sealTrade);
    }

    private static void sealTrade(WandererTradesEvent event) {
        event.getRareTrades().add((trader, random) -> new MerchantOffer(
                new ItemCost(Items.EMERALD, 15), new ItemStack(ModItems.PIGGY_SEAL.get()), 1, 1, 0F));
    }

    // Handle the seal before Pig.mobInteract can mount a saddled pig.
    private static void stampPig(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Pig pig) || pig.getType() != EntityType.PIG || !pig.isAlive()) return;
        var player = event.getEntity();
        if (player.isSpectator() || !player.isAlive()) return;
        var seal = event.getItemStack();
        if (event.getHand() == InteractionHand.MAIN_HAND && seal.isEmpty()
                && player.getOffhandItem().is(ModItems.PIGGY_SEAL.get())) {
            event.setCanceled(true); // PASS lets the off hand act first on a saddled pig.
            return;
        }
        if (!seal.is(ModItems.PIGGY_SEAL.get())) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
        if (player.getCooldowns().isOnCooldown(seal.getItem())) return;

        if (pig.level() instanceof ServerLevel level) {
            var type = ModEntities.CUTE_PIGGY.get();
            if (!EventHooks.canLivingConvert(pig, type, timer -> {})) return;
            var converted = type.create(level);
            if (converted == null) return;
            converted.initFromPig(pig);
            // A cancelled spawn must leave the original pig and all its equipment intact.
            if (!level.addFreshEntity(converted)) return;
            if (pig.getLeashHolder() != null) {
                converted.setLeashedTo(pig.getLeashHolder(), true);
                pig.dropLeash(true, false);
            }
            if (pig.getTeam() != null) level.getScoreboard().addPlayerToTeam(converted.getScoreboardName(), pig.getTeam());
            if (pig.isPassenger()) {
                var vehicle = pig.getVehicle();
                pig.stopRiding();
                converted.startRiding(vehicle, true);
            }
            for (var rider : pig.getPassengers()) rider.startRiding(converted, true);
            EventHooks.onLivingConvert(pig, converted);
            pig.discard();
            player.getCooldowns().addCooldown(seal.getItem(), 200);
            converted.gameEvent(GameEvent.ENTITY_INTERACT, player);
            converted.playSound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 0.8F, 1.15F);
            level.sendParticles(ParticleTypes.WAX_ON, converted.getX(), converted.getY(0.6), converted.getZ(),
                    10, converted.getBbWidth() * 0.4, converted.getBbHeight() * 0.35, converted.getBbWidth() * 0.4, 0.02);
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    // The vanilla carrot stick checks the exact vehicle type before calling boost().
    private static void boostPiggy(PlayerInteractEvent.RightClickItem event) {
        var player = event.getEntity();
        var stick = event.getItemStack();
        if (player.level().isClientSide() || !stick.is(Items.CARROT_ON_A_STICK)
                || !(player.getControlledVehicle() instanceof CutePiggyEntity pig) || !pig.boost()) return;
        var hand = event.getHand();
        var result = stick.hurtAndConvertOnBreak(7, Items.FISHING_ROD, player, LivingEntity.getSlotForHand(hand));
        if (result != stick) player.setItemInHand(hand, result);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    // Vanilla already handled smelting, looting and the loot-table roll.
    // Never create a new drop or duplicate equipment or other mods' drops.
    private static void adjustPork(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof CutePiggyEntity pig)) return;
        int extra = pig.extraPork();
        if (extra <= 0) return;
        for (var drop : event.getDrops()) {
            var stack = drop.getItem();
            if (stack.isEmpty() || (stack.getItem() != Items.PORKCHOP && stack.getItem() != Items.COOKED_PORKCHOP))
                continue;
            int room = stack.getMaxStackSize() - stack.getCount();
            if (room <= 0) continue;
            stack.grow(Math.min(extra, room));
            return;
        }
    }

    // Pig.thunderHit would replace this new species with a zombified piglin.
    // Failed or capped growth delegates to the inherited lightning damage path.
    private static void keepPiggySpecies(LivingConversionEvent.Pre event) {
        if (event.getEntity() instanceof CutePiggyEntity && event.getOutcome() == EntityType.ZOMBIFIED_PIGLIN) {
            event.setCanceled(true);
        }
    }
}
