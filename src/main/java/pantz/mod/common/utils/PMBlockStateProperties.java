package pantz.mod.common.utils;

import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import pantz.mod.common.utils.enums.PedestalPart;

public class PMBlockStateProperties {
    public static final IntegerProperty LAYERS = IntegerProperty.create("layers", 0, 4);
    public static final IntegerProperty FILLED = IntegerProperty.create("filled", 0, 4);

    public static final BooleanProperty GLASS = BooleanProperty.create("glass");
    public static final BooleanProperty SPINNING = BooleanProperty.create("spinning");
    public static final BooleanProperty GLOWING = BooleanProperty.create("glowing");
    public static final BooleanProperty DECORATED = BooleanProperty.create("decorated");
    public static final BooleanProperty ATTACHED = BooleanProperty.create("attached");
    public static final BooleanProperty FILTERED = BooleanProperty.create("filtered");
    public static final BooleanProperty TOP = BooleanProperty.create("top");
    public static final BooleanProperty BOTTOM = BooleanProperty.create("bottom");
    public static final BooleanProperty INPUT_LEFT = BooleanProperty.create("input_left");
    public static final BooleanProperty INPUT_RIGHT = BooleanProperty.create("input_right");
    public static final BooleanProperty INPUT_BACK = BooleanProperty.create("input_back");

    public static final EnumProperty<PedestalPart> PART = EnumProperty.create("part", PedestalPart.class);
    public static final EnumProperty<RandomizerOutput> OUTPUT = EnumProperty.create("output", RandomizerOutput.class);

    public static final DirectionProperty HORIZONTAL_FACING = DirectionProperty.create("horizontal_facing", Direction.Plane.HORIZONTAL);

    public enum RandomizerOutput implements StringRepresentable {
        NONE("none"),
        FRONT("front"),
        LEFT("left"),
        RIGHT("right")
        ;

        private final String name;

        RandomizerOutput(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}
