package pantz.mod.common.utils.enums;

import net.minecraft.world.item.Item;
import pantz.mod.core.registry.PMItems;

import java.util.function.Supplier;

public enum DynamiteType {
    GENERIC(() -> PMItems.DYNAMITE.get()),
    COMBAT(() -> PMItems.COMBAT_DYNAMITE.get()),
    FIERY(() -> PMItems.FIERY_DYNAMITE.get());

    private final Supplier<Item> itemSupplier;

    DynamiteType(Supplier<Item> itemSupplier) {
        this.itemSupplier = itemSupplier;
    }

    public Item getItem() {
        return itemSupplier.get();
    }
}

