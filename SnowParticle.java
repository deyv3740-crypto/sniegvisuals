package pl.xmas.snow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.world.ClientWorld;

public class SnowParticle extends SpriteBillboardParticle {
    private static final float MAX_ALPHA = 0.9f;

    private final double fallSpeed;
    private final double driftX;
    private final double driftZ;
    private final float phase;

    public SnowParticle(ClientWorld world, double x, double y, double z, Sprite sprite) {
        super(world, x, y, z);
        this.setSprite(sprite);
        this.maxAge = 20 * 40;
        this.scale = 0.04f + this.random.nextFloat() * 0.04f;
        this.collidesWithWorld = true;
        this.gravityStrength = 0.0f;
        this.setColor(1.0f, 1.0f, 1.0f);
        this.alpha = 0.0f;
        this.fallSpeed = 0.055 + this.random.nextDouble() * 0.05;
        this.driftX = 0.008 + this.random.nextDouble() * 0.01;
        this.driftZ = -0.004 + this.random.nextDouble() * 0.008;
        this.phase = this.random.nextFloat() * 100.0f;
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void tick() {
        this.prevPosX = this.x;
        this.prevPosY = this.y;
        this.prevPosZ = this.z;

        if (this.age++ >= this.maxAge || this.onGround) {
            this.markDead();
            return;
        }

        // co ~1,5 s: usun platki, ktore zostaly daleko za graczem
        if ((this.age & 31) == 0) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null) {
                this.markDead();
                return;
            }
            double dx = this.x - mc.player.getX();
            double dz = this.z - mc.player.getZ();
            if (dx * dx + dz * dz > 40.0 * 40.0) {
                this.markDead();
                return;
            }
        }

        // plynne pojawianie sie
        this.alpha = Math.min(MAX_ALPHA, (this.age / 15.0f) * MAX_ALPHA);

        double t = this.age + this.phase;
        double swayX = Math.sin(t * 0.07) * 0.010;
        double swayZ = Math.cos(t * 0.05) * 0.010;
        this.move(this.driftX + swayX, -this.fallSpeed, this.driftZ + swayZ);
    }

    // platki nie robia sie czarne w nocy / w cieniu
    @Override
    public int getBrightness(float tint) {
        int base = super.getBrightness(tint);
        int block = Math.max(LightmapTextureManager.getBlockLightCoordinates(base), 9);
        int sky = Math.max(LightmapTextureManager.getSkyLightCoordinates(base), 9);
        return LightmapTextureManager.pack(block, sky);
    }
}
