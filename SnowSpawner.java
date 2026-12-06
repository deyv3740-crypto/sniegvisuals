package pl.xmas.snow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.concurrent.ThreadLocalRandom;

public final class SnowSpawner {
    private static final Identifier SNOW_SPRITE = Identifier.of("xmassnow", "snowflake");
    private static final double RADIUS = 18.0;

    private SnowSpawner() {
    }

    public static void tick(MinecraftClient client) {
        if (!SnowConfig.enabled) {
            return;
        }
        ClientWorld world = client.world;
        ClientPlayerEntity player = client.player;
        if (world == null || player == null || client.isPaused()) {
            return;
        }
        if (world.getRegistryKey() != World.OVERWORLD) {
            return;
        }

        Sprite sprite = client.getSpriteAtlas(SpriteAtlasTexture.PARTICLE_ATLAS_TEXTURE).apply(SNOW_SPRITE);
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        double cx = player.getX();
        double cy = player.getEyeY();
        double cz = player.getZ();

        for (int i = 0; i < SnowConfig.density.attempts; i++) {
            double angle = rnd.nextDouble() * Math.PI * 2.0;
            double dist = Math.sqrt(rnd.nextDouble()) * RADIUS;
            double x = cx + Math.cos(angle) * dist;
            double z = cz + Math.sin(angle) * dist;
            double y = cy + 3.0 + rnd.nextDouble() * 11.0;

            // snieg nie pojawia sie pod dachem / w jaskini / pod koronami drzew
            int top = world.getTopY(Heightmap.Type.MOTION_BLOCKING, MathHelper.floor(x), MathHelper.floor(z));
            if (top > y) {
                continue;
            }
            client.particleManager.addParticle(new SnowParticle(world, x, y, z, sprite));
        }
    }
}
