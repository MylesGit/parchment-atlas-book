package io.github.mylesgit.parchmentatlasbook;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** An empty payload whose channel only exists to show that the server has Parchment Atlas Book installed. */
public final class PresencePayload implements CustomPacketPayload {
	public static final PresencePayload INSTANCE = new PresencePayload();
	public static final CustomPacketPayload.Type<PresencePayload> TYPE = new CustomPacketPayload.Type<>(ParchmentAtlasBook.id("presence"));
	public static final StreamCodec<RegistryFriendlyByteBuf, PresencePayload> CODEC = StreamCodec.unit(INSTANCE);

	private PresencePayload() { }

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
