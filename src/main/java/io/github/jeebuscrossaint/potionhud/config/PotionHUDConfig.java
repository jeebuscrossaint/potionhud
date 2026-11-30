package io.github.jeebuscrossaint.potionhud.config;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.HUD;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;
import io.github.jeebuscrossaint.potionhud.PotionHUD;
import io.github.jeebuscrossaint.potionhud.hud.PotionHud;

public class PotionHUDConfig extends Config {

    @HUD(name = "Potion Effects")
    public PotionHud hud = new PotionHud();

    @Switch(name = "Hide effects in the inventory",
            description = "Drops the vanilla effect list next to the inventory, and stops it pushing the inventory sideways.",
            size = 2)
    public static boolean hideInInventory = true;

    public PotionHUDConfig() {
        super(new Mod(PotionHUD.NAME, ModType.PVP), PotionHUD.MODID + ".json");
        initialize();
    }

    /** True when the mod is on and the vanilla list should go. */
    public static boolean hidingInventoryEffects() {
        return PotionHUD.config != null && PotionHUD.config.enabled && hideInInventory;
    }
}
