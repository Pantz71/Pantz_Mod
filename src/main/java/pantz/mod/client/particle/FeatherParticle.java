package pantz.mod.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class FeatherParticle extends TextureSheetParticle {
    private final float rotSpeed;

    protected FeatherParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet spriteSet) {
        super(level, x, y, z, vx, vy, vz);
        this.gravity = 0.03f;
        this.lifetime = 160 + this.random.nextInt(41);
        this.quadSize = 0.2f;
        this.pickSprite(spriteSet);
        this.rotSpeed = 0.04f + this.random.nextFloat() * 0.05f;
        this.roll = this.random.nextFloat() * ((float) Math.PI * 2F);
        this.oRoll = this.roll;
    }

    @Override
    public void tick() {
        this.oRoll = this.roll;
        this.roll += this.rotSpeed;

        this.yd -= 0.04f * this.gravity;
        this.move(this.xd, this.yd, this.zd);

        this.xd *= 0.85;
        this.yd *= 0.85;
        this.zd *= 0.85;

        super.tick();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            return new FeatherParticle(level, x, y, z, vx, vy, vz, sprite);
        }
    }
}
