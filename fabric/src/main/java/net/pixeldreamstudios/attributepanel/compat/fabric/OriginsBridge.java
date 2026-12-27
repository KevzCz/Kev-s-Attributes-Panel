package net.pixeldreamstudios.attributepanel.compat.fabric;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.power.AttributePower;
import io.github.apace100.apoli.power.Power;
import io.github.apace100.apoli.util.AttributedEntityAttributeModifier;
import io.github.apace100.origins.origin.Origin;
import io.github.apace100.origins.origin.OriginRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.pixeldreamstudios.attributepanel.compat.OriginsCompat;
import net.pixeldreamstudios.attributepanel.fabric.mixin.AttributePowerAccessor;

import java.util.Optional;

final class OriginsBridge {
    private static final boolean INCLUDE_INACTIVE = true;
    private static final double AMOUNT_EPSILON = 0.0001;

    private OriginsBridge() {
    }

    static Optional<OriginsCompat.Source> findSource(Player player, Attribute attribute, AttributeModifier modifier) {
        PowerHolderComponent holder = PowerHolderComponent.KEY.getNullable(player);
        if (holder == null) {
            return Optional.empty();
        }
        for (AttributePower power : holder.getPowers(AttributePower.class, INCLUDE_INACTIVE)) {
            for (AttributedEntityAttributeModifier powerModifier : ((AttributePowerAccessor) power).kevsAttributesPanel$getModifiers()) {
                if (matches(powerModifier, attribute, modifier)) {
                    return originOf(holder, power);
                }
            }
        }
        return Optional.empty();
    }

    private static boolean matches(AttributedEntityAttributeModifier powerModifier, Attribute attribute, AttributeModifier modifier) {
        AttributeModifier candidate = powerModifier.getModifier();
        return powerModifier.getAttribute() == attribute
                && candidate.getOperation() == modifier.getOperation()
                && Math.abs(candidate.getAmount() - modifier.getAmount()) < AMOUNT_EPSILON
                && candidate.getName().equals(modifier.getName());
    }

    private static Optional<OriginsCompat.Source> originOf(PowerHolderComponent holder, Power power) {
        for (ResourceLocation source : holder.getSources(power.getType())) {
            if (OriginRegistry.contains(source)) {
                Origin origin = OriginRegistry.get(source);
                return Optional.of(new OriginsCompat.Source(origin.getName(), origin.getDisplayItem()));
            }
        }
        return Optional.empty();
    }
}
