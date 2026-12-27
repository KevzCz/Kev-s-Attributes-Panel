package net.pixeldreamstudios.attributepanel.compat;

import net.minecraft.resources.ResourceLocation;

import java.util.regex.Pattern;

public final class SkillTreeCompat {
    private static final String PUFFISH_SKILLS = "puffish_skills";
    public static final String PUFFISH_REWARD_MODIFIER_NAME = PUFFISH_SKILLS + ":attribute_reward";
    private static final String SKILL_TREE_RPGS = "skill_tree_rpgs";
    private static final Pattern SKILL_TREE_RPGS_REWARD = Pattern.compile("[0-9a-f]{32}");

    private SkillTreeCompat() {
    }

    public static boolean isSkillTreeModifier(ResourceLocation id) {
        return id.getNamespace().equals(PUFFISH_SKILLS)
                || id.getNamespace().equals(SKILL_TREE_RPGS) && SKILL_TREE_RPGS_REWARD.matcher(id.getPath()).matches();
    }
}
