package net.pixeldreamstudios.attributepanel.compat.forge;

import net.minecraftforge.fml.ModList;
import net.pixeldreamstudios.attributepanel.compat.SetBonusCompat;

public final class SetBonusCompatImpl {

    private SetBonusCompatImpl() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(SetBonusCompat.SPELL_ENGINE_MOD_ID);
    }
}
