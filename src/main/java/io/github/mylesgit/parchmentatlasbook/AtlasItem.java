package io.github.mylesgit.parchmentatlasbook;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** The Atlas: carrying one is what lets you open Parchment Atlas's map. Right-clicking it opens the map too. */
public class AtlasItem extends Item {
	/**
	 * Opens the map on the client. Set by the client entrypoint when Parchment Atlas is installed, so this common class
	 * never refers to client-only code (it also loads on dedicated servers).
	 */
	public static volatile @Nullable Runnable openMap;

	public AtlasItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level.isClientSide()) {
			Runnable open = openMap;
			if (open == null) return InteractionResult.PASS;
			open.run();
		}
		return InteractionResult.SUCCESS;
	}
}
