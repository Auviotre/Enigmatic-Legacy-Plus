package auviotre.enigmatic.legacy.packets.client;

import auviotre.enigmatic.legacy.EnigmaticLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

public class PermanentOwnerSyncPacket implements CustomPacketPayload {
    public static final Type<PermanentOwnerSyncPacket> TYPE = new Type<>(EnigmaticLegacy.location("permanent_owner_client"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PermanentOwnerSyncPacket> STREAM_CODEC = CustomPacketPayload.codec(PermanentOwnerSyncPacket::write, PermanentOwnerSyncPacket::new);
    public final int entityID;
    public final UUID owner;

    public PermanentOwnerSyncPacket(RegistryFriendlyByteBuf buf) {
        this.entityID = buf.readInt();
        this.owner = buf.readUUID();
    }

    public PermanentOwnerSyncPacket(int entityID, UUID owner) {
        this.entityID = entityID;
        this.owner = owner;
    }

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeInt(this.entityID);
        buf.writeUUID(owner);
    }

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
