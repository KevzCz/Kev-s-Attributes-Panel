package net.pixeldreamstudios.attributepanel.mixin;

import net.pixeldreamstudios.attributepanel.compat.SkillTreeCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "net.puffish.skillsmod.reward.builtin.AttributeReward", remap = false)
public abstract class PufferfishAttributeRewardMixin {
    @ModifyConstant(
            method = "update(Lnet/puffish/skillsmod/api/reward/RewardUpdateContext;)V",
            constant = @Constant(stringValue = ""),
            require = 0,
            remap = false
    )
    private String kevsAttributesPanel$nameRewardModifier(String original) {
        return SkillTreeCompat.PUFFISH_REWARD_MODIFIER_NAME;
    }
}
