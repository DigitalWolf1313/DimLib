package qouteall.dimlib.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import qouteall.dimlib.DimLibEntry;
import qouteall.dimlib.DimLibNetworking;
import qouteall.dimlib.DimsCommand;

public class DimLibFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.clientboundPlay().register(
            DimLibNetworking.DimSyncPacket.TYPE, DimLibNetworking.DimSyncPacket.CODEC
        );
        
        DimLibEntry.init();
        
        CommandRegistrationCallback.EVENT.register(
            (dispatcher, registryAccess, environment) -> DimsCommand.register(dispatcher)
        );
        
        ServerTickEvents.END_SERVER_TICK.register(DimLibEntry::onServerTickEnd);
    }
}
