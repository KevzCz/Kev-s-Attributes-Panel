package net.pixeldreamstudios.attributepanel.compat;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;
import java.util.Optional;

public final class SetBonusCompat {
    public static final String SPELL_ENGINE_MOD_ID = "spell_engine";
    private static final String SET_BONUS_MARKER = "set_bonus";

    public record Source(Component name, ItemStack icon) {
    }

    private SetBonusCompat() {
    }

    @ExpectPlatform
    public static boolean isLoaded() {
        throw new AssertionError();
    }

    public static Optional<Source> findSource(Player player, ResourceLocation modifierId) {
        if (!modifierId.getPath().toLowerCase(Locale.ROOT).contains(SET_BONUS_MARKER) || !isLoaded()) {
            return Optional.empty();
        }
        return SpellEngineSets.findSource(player, modifierId);
    }
}
