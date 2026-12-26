package net.cutepiggy.network;

import io.netty.buffer.ByteBuf;
import net.cutepiggy.CutePiggyMod;
import net.cutepiggy.entity.CutePiggyEntity;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Only the viewer's own fill amount, never the clock or another player's relationship. */
public record TrustFill(int entity, int percent) implements CustomPacketPayload {
    private static final Type<TrustFill> TYPE = new Type<>(CutePiggyMod.id("trust_fill"));
    private static final StreamCodec<ByteBuf, TrustFill> STREAM = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TrustFill::entity, ByteBufCodecs.VAR_INT, TrustFill::percent, TrustFill::new);

    @Override public Type<TrustFill> type() { return TYPE; }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, STREAM, (data, context) -> {
            if (context.player().level().getEntity(data.entity) instanceof CutePiggyEntity pig) {
                pig.setTrustFill(data.percent);
            }
        });
    }

    public static void send(ServerPlayer player, CutePiggyEntity pig, int score) {
        if (player.connection != null && player.connection.hasChannel(TYPE)) {
            PacketDistributor.sendToPlayer(player, new TrustFill(pig.getId(), score));
        }
    }
}
