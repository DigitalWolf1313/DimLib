package qouteall.dimlib;

import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import qouteall.dimlib.config.DimLibConfig;
import qouteall.dimlib.ducks.IMinecraftServer;

public class DimLibEntry {
    public static final Logger LOGGER = LoggerFactory.getLogger(DimLibEntry.class);
    public static final String MODID = "dimlib";
    
    // The loader entry points also register the payload type, the command and the server tick hook.
    public static void init() {
        LOGGER.info("DimLib initializing");
        
        DynamicDimensionsImpl.init();
        
        DimensionTemplate.init();
        
        MidnightConfig.init(
            MODID, DimLibConfig.class
        );
    }
    
    public static void onServerTickEnd(MinecraftServer server) {
        ((IMinecraftServer) server).dimlib_processTasks();
    }
}
