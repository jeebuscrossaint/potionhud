package io.github.jeebuscrossaint.potionhud;

import cc.polyfrost.oneconfig.utils.commands.CommandManager;
import cc.polyfrost.oneconfig.utils.commands.annotations.Command;
import cc.polyfrost.oneconfig.utils.commands.annotations.Main;
import io.github.jeebuscrossaint.potionhud.config.PotionHUDConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = PotionHUD.MODID, name = PotionHUD.NAME, version = PotionHUD.VERSION, clientSideOnly = true)
public class PotionHUD {
    // Filled in from gradle.properties by blossom at build time.
    public static final String MODID = "@ID@";
    public static final String NAME = "@NAME@";
    public static final String VERSION = "@VER@";

    public static PotionHUDConfig config;

    @Mod.EventHandler
    public void onInit(FMLInitializationEvent event) {
        config = new PotionHUDConfig();
        CommandManager.INSTANCE.registerCommand(new OpenCommand());
    }

    @Command(value = MODID, description = "PotionHUD settings")
    public static class OpenCommand {
        @Main
        private void main() {
            config.openGui();
        }
    }
}
