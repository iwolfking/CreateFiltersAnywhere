package xyz.iwolfking.createfiltersanywhere.api.integration.ftbquests;

import dev.ftb.mods.ftbquests.api.FTBQuestsAPI;

public class FTBQuestsIntegration {

    public static void register() {
        FTBQuestsAPI.api().registerFilterAdapter(new CreateItemFilterAdapter());
    }
}