package pantz.mod.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;
import pantz.mod.common.utils.FluidParticleOptions;
import pantz.mod.common.utils.ParticleUtils;

public class FluidDropParticle extends DripParticle {
    private final float u0;
    private final float u1;
    private final float v0;
    private final float v1;
    public FluidDropParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, Fluid fluid, TextureAtlasSprite sprite, int tintColor) {
        super(level, x, y, z, fluid);
        this.setSize(0.01F, 0.01F);
        this.gravity = 0.06F;
        this.lifetime = (int)(64.0 / (Math.random() * 0.8 + 0.2));
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
        this.quadSize = 0.05F;

        int size = 1;
        int maxOffset = 16 - size;
        int randomX = level.random.nextInt(maxOffset + 1);
        int randomY = level.random.nextInt(maxOffset + 1);

        float spriteUWidth = sprite.getU1() - sprite.getU0();
        float spriteVHeight = sprite.getV1() - sprite.getV0();

        this.u0 = sprite.getU0() + (spriteUWidth * (randomX / 16.0F));
        this.u1 = sprite.getU0() + (spriteUWidth * ((randomX + size) / 16.0F));
        this.v0 = sprite.getV0() + (spriteVHeight * (randomY / 16.0F));
        this.v1 = sprite.getV0() + (spriteVHeight * ((randomY + size) / 16.0F));

        this.alpha = (float)(tintColor >> 24 & 255) / 255.0F;
        this.rCol = (float)(tintColor >> 16 & 255) / 255.0F;
        this.gCol = (float)(tintColor >> 8 & 255) / 255.0F;
        this.bCol = (float)(tintColor & 255) / 255.0F;

        if (this.alpha == 0.0F) {
            this.alpha = 1.0F;
        }
    }

    @Override
    protected float getU0() {
        return this.u0;
    }

    @Override
    protected float getU1() {
        return this.u1;
    }

    @Override
    protected float getV0() {
        return this.v0;
    }

    @Override
    protected float getV1() {
        return this.v1;
    }

    @Override
    public void render(VertexConsumer buffer, Camera renderInfo, float partialTicks) {
        super.render(buffer, renderInfo, partialTicks);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleUtils.BLOCK_ATLAS_RENDER_TYPE;
    }

    public static class FluidHangParticle extends FluidDropParticle {
        private final TextureAtlasSprite sprite;
        private final int tintColor;

        public FluidHangParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, Fluid fluid, TextureAtlasSprite sprite, int tintColor) {
            super(level, x, y, z, xSpeed, ySpeed, zSpeed, fluid, sprite, tintColor);
            this.sprite = sprite;
            this.tintColor = tintColor;

            this.gravity *= 0.02F;
            this.lifetime = 40;
        }

        @Override
        protected void preMoveUpdate() {
            if (this.lifetime-- <= 0) {
                this.remove();
                Minecraft.getInstance().particleEngine.add(new FluidFallParticle(this.level, this.x, this.y, this.z, this.xd, this.yd, this.zd, this.getType(), this.sprite, this.tintColor));
            }
        }

        @Override
        protected void postMoveUpdate() {
            this.xd *= 0.02;
            this.yd *= 0.02;
            this.zd *= 0.02;
        }
    }

    public static class FluidFallParticle extends FluidDropParticle {
        public FluidFallParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, Fluid fluid, TextureAtlasSprite sprite, int tintColor) {
            super(level, x, y, z, xSpeed, ySpeed, zSpeed, fluid, sprite, tintColor);
            this.lifetime = (int)(64.0 / (Math.random() * 0.8 + 0.2));
            this.gravity = 0.06F;
            this.yd = ySpeed != 0 ? ySpeed : -0.1D;
        }

        @Override
        protected void postMoveUpdate() {
            if (this.onGround) {
                this.remove();
            }
        }
    }

    public static class Provider implements ParticleProvider<FluidParticleOptions> {
        public Provider(SpriteSet sprites) {}

        @Override
        public @Nullable Particle createParticle(FluidParticleOptions options, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            FluidStack stack = new FluidStack(options.fluid(), 1000);
            IClientFluidTypeExtensions fluidExt = IClientFluidTypeExtensions.of(options.fluid());

            TextureAtlasSprite fluidSprite = Minecraft.getInstance()
                    .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(fluidExt.getStillTexture(stack));
            BlockPos pos = BlockPos.containing(x, y, z);
            int tintColor = fluidExt.getTintColor(options.fluid().defaultFluidState(), level, pos);
            return new FluidFallParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, options.fluid(), fluidSprite, tintColor);
        }
    }
}
