package net.pixeldreamstudios.attributepanel.fabric.mixin;

import io.github.apace100.apoli.power.AttributePower;
import io.github.apace100.apoli.util.AttributedEntityAttributeModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Pseudo
@Mixin(value = AttributePower.class, remap = false)
public interface AttributePowerAccessor {
    @Accessor(value = "modifiers", remap = false)
    List<AttributedEntityAttributeModifier> kevsAttributesPanel$getModifiers();
}
