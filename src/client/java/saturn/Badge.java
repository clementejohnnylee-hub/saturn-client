package saturn;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import saturn.mixin.AvatarAccessor;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * The Saturn logo beside the names of people using this client.
 *
 * Saturn players set the one unused bit of the skin-layer options, which the server already passes
 * on to everyone nearby. No Saturn server is involved and other players see nothing different.
 */
public final class Badge {
	public static final int MARK = 0x80;
	private static final Set<UUID> SEEN = new HashSet<>();

	public static boolean has(Player player) {
		if (player == Minecraft.getInstance().player) return Config.badge;
		return (player.getEntityData().get(AvatarAccessor.saturn$skinLayers()) & MARK) != 0;
	}

	/** For the Tab list, where only players who have been near you can be recognised. */
	public static boolean has(UUID id) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null && id.equals(mc.player.getUUID())) return Config.badge;
		Player player = mc.level == null ? null : mc.level.getPlayerByUUID(id);
		if (player != null) {
			if (has(player)) SEEN.add(id);
			else SEEN.remove(id);
		}
		return SEEN.contains(id);
	}

	static void forget() {
		SEEN.clear();
	}

	public static MutableComponent before(Component name) {
		Style logo = Style.EMPTY.withColor(0xFFFFFF).withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("saturn", "badge")));
		return Component.empty().append(Component.literal("\ue000").withStyle(logo)).append(" ").append(name);
	}

	private Badge() {
	}
}
