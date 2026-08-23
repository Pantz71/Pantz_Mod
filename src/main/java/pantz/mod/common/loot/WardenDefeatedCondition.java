package pantz.mod.common.loot;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import pantz.mod.common.world.WardenWorldData;
import pantz.mod.core.registry.PMLootConditions;

import java.util.Optional;
import java.util.stream.Stream;

public class WardenDefeatedCondition implements LootItemCondition {
    private static final WardenDefeatedCondition INSTANCE = new WardenDefeatedCondition();
    public static final MapCodec<WardenDefeatedCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public LootItemConditionType getType() {
        return PMLootConditions.WARDEN_DEFEATED.get();
    }

    @Override
    public boolean test(LootContext context) {
        Optional<Player> player = Stream.of(
                context.getParamOrNull(LootContextParams.THIS_ENTITY), context.getParamOrNull(LootContextParams.ATTACKING_ENTITY), context.getParamOrNull(LootContextParams.LAST_DAMAGE_PLAYER))
                .filter(Player.class::isInstance)
                .map(Player.class::cast)
                .findFirst();

        if (player.isPresent()) {
            System.out.println("Condition triggered for player: " + player.get().getName().getString());
            return WardenWorldData.get(player.get().level()).hasPlayerKilled(player.get().getUUID());
        }

        System.out.println("Condition checked, but no player context could be determined.");
        return false;
    }

    public static Builder wardenDefeated() {
        return () -> INSTANCE;
    }
}
