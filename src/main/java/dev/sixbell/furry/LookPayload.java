package dev.sixbell.furry;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;
import java.util.UUID;

public record LookPayload(UUID player, String json) implements CustomPayload {
    public static final CustomPayload.Id<LookPayload> ID =
            new CustomPayload.Id<>(Identifier.of("furry", "look"));
    public static final PacketCodec<RegistryByteBuf, LookPayload> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, LookPayload::player,
            PacketCodecs.string(Look.MAX_JSON), LookPayload::json,
            LookPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
