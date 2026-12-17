package dev.aurolex;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class Effects {
    private static final ParticleOptions BLOOD = new DustParticleOptions(0xB00010, 1.3f);
    private static final ParticleOptions DARK = new DustParticleOptions(0x4A0006, 1.8f);
    private static final ParticleOptions FADE = new DustColorTransitionOptions(0xFF2030, 0x200000, 1.2f);
    private static final RandomSource RANDOM = RandomSource.create();
    private static final long HIT_MS = 350;

    private static long hitAt;
    private static boolean crit;
    private static boolean wasOnGround = true;
    private static double fallSpeed;
    private static int age;

    public static float hitPower() {
        return Math.max(0f, 1f - (System.currentTimeMillis() - hitAt) / (float) HIT_MS);
    }

    public static boolean lastCrit() {
        return crit;
    }

    public static void attack(Player player, LivingEntity target) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;

        hitAt = System.currentTimeMillis();
        crit = player.fallDistance > 0 && !player.onGround() && !player.isInWater()
                && player.getAttackStrengthScale(0.5f) > 0.9f;
        if (!Config.Option.HIT.on) return;

        double x = target.getX();
        double y = target.getY() + target.getBbHeight() * 0.6;
        double z = target.getZ();

        // брызги
        for (int i = 0; i < (crit ? 60 : 30); i++) {
            level.addParticle(i % 3 == 0 ? DARK : BLOOD,
                    x + RANDOM.nextGaussian() * 0.3, y + RANDOM.nextGaussian() * 0.35,
                    z + RANDOM.nextGaussian() * 0.3, 0, 0, 0);
        }
        // косой разрез поперёк цели
        double yaw = Math.toRadians(player.getYRot());
        for (int i = -12; i <= 12; i++) {
            double t = i / 12.0;
            level.addParticle(FADE, x + Math.cos(yaw) * t * 0.9, y + t * 0.6,
                    z + Math.sin(yaw) * t * 0.9, 0, 0, 0);
        }
        // крит: двойная спираль вокруг цели
        if (crit) {
            double radius = target.getBbWidth() * 0.5 + 0.4;
            for (int i = 0; i < 48; i++) {
                double a = i * Math.PI / 8;
                double h = target.getY() + target.getBbHeight() * i / 48.0;
                level.addParticle(FADE, x + Math.cos(a) * radius, h, z + Math.sin(a) * radius, 0, 0, 0);
                level.addParticle(BLOOD, x - Math.cos(a) * radius, h, z - Math.sin(a) * radius, 0, 0, 0);
            }
        }
    }

    public static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null || mc.isPaused()) return;
        age++;

        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        boolean onGround = player.onGround();
        boolean special = player.getAbilities().flying || player.isInWater()
                || player.isPassenger() || player.onClimbable();
        double vy = player.getDeltaMovement().y;

        if (Config.Option.JUMP.on && !special) {
            if (wasOnGround && !onGround && vy > 0) {
                ring(level, BLOOD, x, y + 0.05, z, 0.7, 28);
                ring(level, DARK, x, y + 0.05, z, 0.4, 16);
            } else if (!wasOnGround && onGround && fallSpeed < -0.4) {
                double size = Math.min(2.5, -fallSpeed * 1.8);
                ring(level, FADE, x, y + 0.05, z, size, 48);
                ring(level, DARK, x, y + 0.05, z, size * 0.6, 28);
            }
        }
        wasOnGround = onGround;
        fallSpeed = onGround ? 0 : vy;

        if (Config.Option.TRAIL.on && player.isSprinting()) {
            for (int i = 0; i < 3; i++) {
                level.addParticle(FADE, x + RANDOM.nextGaussian() * 0.15, y + 0.15 + RANDOM.nextDouble() * 0.5,
                        z + RANDOM.nextGaussian() * 0.15, 0, 0, 0);
            }
        }

        if (Config.Option.AURA.on) {
            double a = age * 0.25;
            double h = y + 0.9 + Math.sin(age * 0.1) * 0.8;
            level.addParticle(BLOOD, x + Math.cos(a) * 0.8, h, z + Math.sin(a) * 0.8, 0, 0, 0);
            level.addParticle(FADE, x - Math.cos(a) * 0.8, h, z - Math.sin(a) * 0.8, 0, 0, 0);
            if (age % 8 == 0) level.addParticle(ParticleTypes.CRIMSON_SPORE, x, y + 1.5, z, 0, 0, 0);
        }
    }

    private static void ring(ClientLevel level, ParticleOptions particle,
                             double x, double y, double z, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points;
            level.addParticle(particle, x + Math.cos(a) * radius, y, z + Math.sin(a) * radius, 0, 0, 0);
        }
    }
}
