package dev.sixbell.furry;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Server side: remembers everyone's look and passes it around. */
public class FurryMod implements ModInitializer {
    private final Map<UUID, String> looks = new ConcurrentHashMap<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(LookPayload.ID, LookPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(LookPayload.ID, LookPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(LookPayload.ID, (payload, context) -> {
            if (Look.fromJson(payload.json()) == null) return;
            // Use the sender's real id so nobody can change someone else's look.
            UUID id = context.player().getUuid();
            looks.put(id, payload.json());
            for (ServerPlayerEntity other : context.server().getPlayerManager().getPlayerList()) {
                if (ServerPlayNetworking.canSend(other, LookPayload.ID)) {
                    ServerPlayNetworking.send(other, new LookPayload(id, payload.json()));
                }
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                looks.forEach((id, json) -> {
                    if (ServerPlayNetworking.canSend(handler, LookPayload.ID)) {
                        sender.sendPacket(new LookPayload(id, json));
                    }
                }));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                looks.remove(handler.player.getUuid()));
    }
}
