package net.pixeldreamstudios.attributepanel.compat;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.spell_engine.api.item.set.EquipmentSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class SpellEngineSets {
    private static final String TRINKET_SOURCE = "trinket";
    private static final String CURIO_SOURCE = "curio";
    private static final String SET_SUFFIX = " Set";
    private static final long ICON_CYCLE_MILLIS = 1000L;

    private SpellEngineSets() {
    }

    static Optional<SetBonusCompat.Source> findSource(Player player, ResourceLocation modifierId) {
        try {
            for (EquipmentSet.Result result : EquipmentSet.collectFrom(equipped(player), player.level())) {
                Holder<EquipmentSet.Definition> set = result.set();
                Optional<ResourceKey<EquipmentSet.Definition>> key = set.unwrapKey();
                if (key.isEmpty()) {
                    continue;
                }
                ResourceLocation setId = key.get().location();
                List<ItemStack> items = result.items();
                if (!setId.getNamespace().equals(modifierId.getNamespace()) || items == null || items.isEmpty()) {
                    continue;
                }
                ItemStack icon = items.get((int) ((System.currentTimeMillis() / ICON_CYCLE_MILLIS) % items.size()));
                Component name = setName(set, setId).copy().withStyle(ChatFormatting.AQUA)
                        .append(Component.literal(SET_SUFFIX).withStyle(ChatFormatting.AQUA));
                return Optional.of(new SetBonusCompat.Source(name, icon));
            }
        } catch (RuntimeException ignored) {
        }
        return Optional.empty();
    }

    private static List<EquipmentSet.SourcedItemStack> equipped(Player player) {
        List<EquipmentSet.SourcedItemStack> sourced = new ArrayList<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                sourced.add(new EquipmentSet.SourcedItemStack(stack, slot.getName()));
            }
        }
        for (TrinketsCompat.TrinketModifierSource source : TrinketsCompat.getTrinketModifierSources(player)) {
            sourced.add(new EquipmentSet.SourcedItemStack(source.stack(), TRINKET_SOURCE));
        }
        for (CuriosCompat.CurioModifierSource source : CuriosCompat.getCurioModifierSources(player)) {
            sourced.add(new EquipmentSet.SourcedItemStack(source.stack(), CURIO_SOURCE));
        }
        return sourced;
    }

    private static Component setName(Holder<EquipmentSet.Definition> set, ResourceLocation setId) {
        String translationKey = EquipmentSet.translationKey(set);
        Component translated = Component.translatable(translationKey);
        if (!translated.getString().equals(translationKey)) {
            return translated;
        }
        String rawName = set.value().name();
        return Component.literal(rawName != null && !rawName.isBlank() ? rawName : setId.getPath());
    }
}
