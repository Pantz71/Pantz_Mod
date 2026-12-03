package pantz.mod.common.utils.enums;

import net.minecraft.util.StringRepresentable;

public enum PedestalPart implements StringRepresentable {
    TOP("top"),
    MIDDLE("middle"),
    BOTTOM("bottom"),
    NONE("none");

    private final String name;

    PedestalPart(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
