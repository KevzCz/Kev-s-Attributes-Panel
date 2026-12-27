package net.pixeldreamstudios.attributepanel.compat.fabric;

import net.fabricmc.loader.api.FabricLoader;
import net.pixeldreamstudios.attributepanel.compat.SetBonusCompat;

public final class SetBonusCompatImpl {

    private SetBonusCompatImpl() {
    }

    public static boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded(SetBonusCompat.SPELL_ENGINE_MOD_ID);
    }
}
