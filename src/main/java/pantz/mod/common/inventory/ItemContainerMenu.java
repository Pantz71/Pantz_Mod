package pantz.mod.common.inventory;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

public abstract class ItemContainerMenu extends AbstractContainerMenu {
    private final SoundEvent closeSound;
    protected ItemContainerMenu(@Nullable MenuType<?> menuType, int containerId, SoundEvent closeSound) {
        super(menuType, containerId);
        this.closeSound = closeSound;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide() && this.closeSound != null) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), this.closeSound, SoundSource.PLAYERS);
        }
    }
}
