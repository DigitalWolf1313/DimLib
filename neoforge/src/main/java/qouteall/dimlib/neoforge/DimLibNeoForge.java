package qouteall.dimlib.neoforge;

import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import qouteall.dimlib.DimLibEntry;
import qouteall.dimlib.DimLibNetworking;
import qouteall.dimlib.DimsCommand;

@Mod(DimLibEntry.MODID)
public class DimLibNeoForge {
    public DimLibNeoForge(IEventBus modEventBus) {
        DimLibEntry.init();
        
        modEventBus.addListener(DimLibNeoForge::onRegisterPayloads);
        NeoForge.EVENT_BUS.addListener(DimLibNeoForge::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(DimLibNeoForge::onServerTickPost);
    }
    
    // The registrar is optional so that clients without DimLib can still join.
    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1").optional();
        
        // The handler runs on the client thread, as DimSyncPacket.handle requires.
        registrar.playToClient(
            DimLibNetworking.DimSyncPacket.TYPE,
            DimLibNetworking.DimSyncPacket.CODEC,
            (payload, context) -> payload.handle((ClientGamePacketListener) context.listener())
        );
    }
    
    private static void onRegisterCommands(RegisterCommandsEvent event) {
        DimsCommand.register(event.getDispatcher());
    }
    
    private static void onServerTickPost(ServerTickEvent.Post event) {
        DimLibEntry.onServerTickEnd(event.getServer());
    }
}
