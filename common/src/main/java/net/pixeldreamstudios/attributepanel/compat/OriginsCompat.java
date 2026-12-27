package net.pixeldreamstudios.attributepanel.compat;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public final class OriginsCompat {

    public record Source(Component name, ItemStack icon) {
    }

    private OriginsCompat() {
    }

    @ExpectPlatform
    public static Optional<Source> findSource(Player player, Attribute attribute, AttributeModifier modifier) {
        throw new AssertionError();
    }
}
