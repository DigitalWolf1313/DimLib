package qouteall.dimlib.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import qouteall.dimlib.DimLibNetworking;

public class DimLibFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(
            DimLibNetworking.DimSyncPacket.TYPE,
            (payload, context) -> payload.handle(context.client().getConnection())
        );
    }
}
