package com.zenduck.venphysics;

import com.zenduck.venphysics.minecraft.WorldBridge;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(VenPhysics.MOD_ID)
public final class VenPhysics {
    public static final String MOD_ID = "venphysics";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private long tickCounter;

    public VenPhysics() {
        NeoForge.EVENT_BUS.register(this);
        LOGGER.info("VenPhysics 0.3.0 initialized. Experimental Minecraft fluid bridge enabled.");
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        // Run the prototype every fourth server tick to limit the cost on weaker PCs.
        if ((tickCounter++ & 3L) != 0L) return;
        event.getServer().getAllLevels().forEach(level ->
                level.players().forEach(WorldBridge::tickPlayer));
    }
}
