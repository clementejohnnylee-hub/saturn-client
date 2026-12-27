package saturn;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Pattern;

/** The chat mods. */
public final class Chat {
	private static String last = "";
	private static long lastAt;

	/** True when this message only repeats the one just shown. */
	public static boolean isRepeat(Component message) {
		String text = message.getString();
		long now = System.currentTimeMillis();
		boolean repeat = Modules.REPEATS.enabled && text.equals(last) && now - lastAt < 10_000;
		last = text;
		lastAt = now;
		return repeat;
	}

	public static Component decorate(Component message) {
		Minecraft mc = Minecraft.getInstance();
		Component out = message;
		if (Modules.MENTIONS.enabled && mc.player != null && mentions(message.getString(), mc.getUser().getName())) {
			out = Component.empty().append(Component.literal("\u00bb ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)).append(out);
			if (Modules.MENTIONS.get("sound").on()) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1f));
		}
		if (Modules.TIMESTAMPS.enabled) {
			String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT));
			out = Component.empty().append(Component.literal("[" + time + "] ").withStyle(ChatFormatting.GRAY)).append(out);
		}
		return out;
	}

	/** Your own messages do not count. */
	private static boolean mentions(String text, String name) {
		if (text.startsWith("<" + name + ">")) return false;
		return Pattern.compile("(?i)(?<![A-Za-z0-9_])" + Pattern.quote(name) + "(?![A-Za-z0-9_])").matcher(text).find();
	}

	private Chat() {
	}
}
