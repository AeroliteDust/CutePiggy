package net.cutepiggy.network;

import java.util.function.Consumer;
import net.cutepiggy.CutePiggyMod;
import net.cutepiggy.entity.CutePiggyEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/** Server-to-client only. Each viewer receives their own progress. */
public record TrustFill(int entity, int percent) {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            CutePiggyMod.id("trust_fill"), () -> VERSION, VERSION::equals, VERSION::equals);
    private static volatile Consumer<TrustFill> receiver = data -> {};

    public static void register() {
        CHANNEL.messageBuilder(TrustFill.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((data, buf) -> buf.writeVarInt(data.entity).writeByte(data.percent))
                .decoder(buf -> new TrustFill(buf.readVarInt(), buf.readUnsignedByte()))
                .consumerMainThread((data, ctx) -> receiver.accept(data))
                .add();
    }

    public static void setClientReceiver(Consumer<TrustFill> handler) {
        receiver = handler;
    }

    public static void send(ServerPlayer player, CutePiggyEntity pig, int score) {
        if (player.connection == null || player.connection.connection == null) return;
        var connection = player.connection.connection;
        if (!connection.isConnected()) return;
        if (connection.isMemoryConnection() || CHANNEL.isRemotePresent(connection)) {
            CHANNEL.sendTo(new TrustFill(pig.getId(), score), connection, NetworkDirection.PLAY_TO_CLIENT);
        }
    }
}
