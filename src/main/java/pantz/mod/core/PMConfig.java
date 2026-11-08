package pantz.mod.core;

import com.teamabnormals.blueprint.core.annotations.ConfigKey;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.*;
import org.apache.commons.lang3.tuple.Pair;

public class PMConfig {
    public static class Common {
        public static final ModConfigSpec COMMON_SPEC;
        public static final Common COMMON;

        static {
            Pair<Common, ModConfigSpec> commonSpecPair = new ModConfigSpec.Builder().configure(Common::new);
            COMMON_SPEC = commonSpecPair.getRight();
            COMMON = commonSpecPair.getLeft();
        }

        public final IntValue waxedBlocksDetectionRange;
        public final IntValue enderScannerDetectionRange;
        public final IntValue entityDetectorDetectionRange;
        public final IntValue enderporterDetectionRange;
        public final IntValue spikeMaxEffects;
        public final DoubleValue sprinklerBoostChance;
        public final IntValue sprinklerBoostRange;
        public final IntValue sprinklerFluidTankCapactiy;
        public final IntValue thrownPotionAffectedTippingRange;
        public final IntValue dugAreaRange;

        @ConfigKey("flint_and_steel")
        public final BooleanValue flintAndSteel;

        @ConfigKey("entity_filter")
        public final BooleanValue enableEntityFilter;

        @ConfigKey("craftable_sponge")
        public final BooleanValue craftableSponge;

        Common(Builder builder) {
            builder.push("Recipes");
            flintAndSteel = builder.comment("Change Flint and Steel recipe from using Iron to Steel")
                    .define("Using steel for flint and steel", true);

            craftableSponge = builder.comment("Make Sponge craftable using Bamboo, Honeycomb and Wool")
                    .define("Craftable Sponge", true);
            builder.pop();

            builder.push("Tools");
            waxedBlocksDetectionRange = builder.comment("How far can the Honey Deserializer detect waxed blocks?")
                    .comment("(value = n, area = (2n + 1)^2")
                    .defineInRange("Honey Deserializer Detection range", 16, 0, Integer.MAX_VALUE);

            enableEntityFilter = builder.comment("Allow filter entities feature of Entity Detector?")
                    .define("Entity filtering", true);

            dugAreaRange = builder.comment("The square area where the blocks are mined simutaneously by Excavator or Hammer, expanded from the center.")
                    .comment("(value = n, multiplier = m, area = (2mn + 1)^2)")
                    .comment("Multipliers are defined separately for each items (steel = 1, diamond = 2, netherite = 3)")
                    .defineInRange("Digged area", 1, 0, Integer.MAX_VALUE);

            builder.pop();

            builder.push("Redstone");
            enderScannerDetectionRange = builder.comment("How far can the Ender Scanners detect players looking at them?")
                    .comment("(value = n, area = (2n + 1)^2")
                    .defineInRange("Ender Scanner detection range", 64, 0, Integer.MAX_VALUE);

            entityDetectorDetectionRange = builder.comment("How far can the Entity Detector detect entities?")
                    .comment("(value = n, area = (2n + 1)^2")
                    .defineInRange("Entity Detector detection range", 8, 0, Integer.MAX_VALUE);

            spikeMaxEffects = builder.comment("How many effects can the Spike have?")
                    .defineInRange("Max Spike effects", 5, 0, Integer.MAX_VALUE);
            builder.pop();

            builder.push("Functional");
            enderporterDetectionRange = builder.comment("How far can the Enderporter detect thrown Ender Pearls?")
                    .comment("(value = n, area = (2n + 1)^2")
                    .defineInRange("Enderporter detection range", 16, 0, Integer.MAX_VALUE);

            sprinklerBoostChance = builder.comment("The odds for Sprinkler to boost crop every tick.")
                    .defineInRange("Sprinkler boost chance", 0.00003d, 0.0d, 1.0d);

            sprinklerBoostRange = builder.comment("How far can the Sprinkler wet the Farmlands and boost the crops?")
                    .comment("(value = n, area = (2n + 1)^2")
                    .defineInRange("Sprinkler boost range", 7, 0, Integer.MAX_VALUE);

            sprinklerFluidTankCapactiy = builder.comment("How many mB of fluid can the Sprinkler hold?")
                    .defineInRange("Sprinkler tank capacity", 8000, 0, Integer.MAX_VALUE);

            thrownPotionAffectedTippingRange = builder.comment("The cubic area where Spike is affected by throwable potions (giving effect to Spike), expanded from the center.")
                    .comment("(value = n, area = (n + 2)^3")
                    .defineInRange("Tipping area", 1, 0, Integer.MAX_VALUE);

            builder.pop();

        }
    }
}
