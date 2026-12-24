package boss.cheats;

import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;

final class Effects {
    static void tick(ServerPlayerEntity p, int ticks) {
        abilities(p);

        attr(p, EntityAttributes.MOVEMENT_SPEED, Cheat.SPEED.on, 0.25, 0.1);
        attr(p, EntityAttributes.JUMP_STRENGTH, Cheat.HIGH_JUMP.on, 0.9, 0.42);
        attr(p, EntityAttributes.STEP_HEIGHT, Cheat.STEP.on, 1.5, 0.6);
        attr(p, EntityAttributes.BLOCK_INTERACTION_RANGE, Cheat.REACH.on, 32, 4.5);
        attr(p, EntityAttributes.ENTITY_INTERACTION_RANGE, Cheat.REACH.on, 16, 3);
        attr(p, EntityAttributes.BLOCK_BREAK_SPEED, Cheat.FAST_MINE.on, 20, 1);
        attr(p, EntityAttributes.ATTACK_DAMAGE, Cheat.ONE_HIT.on, 2000, 1);

        if (Cheat.NO_FALL.on || Cheat.FLY.on) p.fallDistance = 0;
        if (Cheat.GOD.on) p.setHealth(p.getMaxHealth());
        if (Cheat.NO_HUNGER.on) {
            p.getHungerManager().setFoodLevel(20);
            p.getHungerManager().setSaturationLevel(20);
        }
        if (Cheat.AIR.on) p.setAir(p.getMaxAir());
        if (Cheat.NO_FIRE.on) p.extinguish();

        if (ticks % 10 != 0) return;
        ServerWorld world = p.getServerWorld();

        if (Cheat.NIGHT_VISION.on || Cheat.XRAY.on) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 420, 0, false, false));
        }
        if (Cheat.AUTO_REPAIR.on) {
            for (int i = 0; i < p.getInventory().size(); i++) {
                ItemStack s = p.getInventory().getStack(i);
                if (s.isDamaged()) s.setDamage(0);
            }
        }
        if (Cheat.KILL_AURA.on) {
            for (LivingEntity e : mobs(p, 6)) e.damage(world, p.getDamageSources().playerAttack(p), 40);
        }
        if (Cheat.MOB_ESP.on) {
            for (LivingEntity e : mobs(p, 64)) {
                e.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 40, 0, false, false));
            }
        }
        if (Cheat.MAGNET.on) {
            Box box = p.getBoundingBox().expand(16);
            for (ItemEntity item : world.getEntitiesByClass(ItemEntity.class, box, e -> e.isAlive())) {
                item.setPickupDelay(0);
                item.requestTeleport(p.getX(), p.getY(), p.getZ());
            }
        }
    }

    static java.util.List<LivingEntity> mobs(ServerPlayerEntity p, double radius) {
        return p.getServerWorld().getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(radius),
                e -> e instanceof Monster && e.isAlive());
    }

    private static void abilities(ServerPlayerEntity p) {
        var a = p.getAbilities();
        boolean vanilla = p.isCreative() || p.isSpectator();
        boolean allow = vanilla || Cheat.FLY.on;
        boolean invulnerable = vanilla || Cheat.GOD.on;
        float speed = Cheat.FLY.on && Cheat.FAST_FLY.on ? 0.2f : 0.05f;

        boolean changed = a.allowFlying != allow || a.invulnerable != invulnerable
                || (!vanilla && a.getFlySpeed() != speed) || (vanilla && Cheat.FAST_FLY.on && a.getFlySpeed() != speed);
        if (!changed) return;
        a.allowFlying = allow;
        a.invulnerable = invulnerable;
        a.setFlySpeed(speed);
        if (!allow) a.flying = false;
        p.sendAbilitiesUpdate();
    }

    private static void attr(ServerPlayerEntity p, RegistryEntry<EntityAttribute> type, boolean on, double boosted, double normal) {
        EntityAttributeInstance i = p.getAttributeInstance(type);
        if (i == null) return;
        double target = on ? boosted : normal;
        if (i.getBaseValue() != target) i.setBaseValue(target);
    }
}
