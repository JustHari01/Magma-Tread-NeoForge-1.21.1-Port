package dev.hariporter.magmatread;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(MagmaTread.MOD_ID)
public final class MagmaTread {
    public static final String MOD_ID = "magmatread";

    public MagmaTread(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, MagmaConfig.SPEC, MOD_ID + "-server.toml");
    }
}
