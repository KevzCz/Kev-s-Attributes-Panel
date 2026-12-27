package net.pixeldreamstudios.attributepanel.compat.forge;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.pixeldreamstudios.attributepanel.compat.OriginsCompat;

import java.util.Optional;

public final class OriginsCompatImpl {

    private OriginsCompatImpl() {
    }

    public static Optional<OriginsCompat.Source> findSource(Player player, Attribute attribute, AttributeModifier modifier) {
        return Optional.empty();
    }
}
