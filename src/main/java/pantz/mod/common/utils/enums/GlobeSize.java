package pantz.mod.common.utils.enums;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum GlobeSize implements StringRepresentable {
    TINY("tiny"),
    SMALL("small"),
    NORMAL("normal"),
    LARGE("large"),
    GIANT("giant");

    public static final Codec<GlobeSize> CODEC = StringRepresentable.fromEnum(GlobeSize::values);
    private final String name;

    GlobeSize(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
