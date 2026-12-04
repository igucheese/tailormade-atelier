package com.tailormade.tailor.fabric;

import com.tailormade.tailor.Tailormade;
import com.tailormade.tailor.compat.CosmeticArmorCompat;
import com.tailormade.tailor.fabric.compat.CosmeticArmorProvider;
import com.tailormade.tailor.fabric.config.FabricConfigInit;
import com.tailormade.tailor.fabric.registries.ModEntityAttributes;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class TailormadeFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        FabricConfigInit.init();
        Tailormade.init();
        ModEntityAttributes.init();

        if (FabricLoader.getInstance().isModLoaded("cosmeticarmorreworkedforked")) {
            CosmeticArmorCompat.setProvider(CosmeticArmorProvider::get);
        };
    }
}