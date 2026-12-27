package saturn;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;

import java.math.BigDecimal;
import java.math.MathContext;

/** The /calc and /timer commands. They are handled here and never sent to the server. */
public final class Tools {
	private static long timerEnd;

	/** Milliseconds left, 0 for a few seconds after it ends, or -1 when there is no timer. */
	static long timerLeft() {
		if (timerEnd == 0) return -1;
		long left = timerEnd - System.currentTimeMillis();
		if (left < -10_000) return -1;
		return Math.max(0, left);
	}

	static void register() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> {
			dispatcher.register(ClientCommandManager.literal("emote")
					.then(ClientCommandManager.argument("name", StringArgumentType.word()).executes(context -> {
						if (!Emotes.play(StringArgumentType.getString(context, "name"))) {
							context.getSource().sendError(Component.literal("Emotes: " + String.join(", ", Emotes.NAMES) + ", stop"));
						} else {
							context.getSource().sendFeedback(Component.literal("Switch to third person to see it"));
						}
						return 1;
					})));
			dispatcher.register(ClientCommandManager.literal("win").executes(context -> {
				Stats.win();
				Modules.WINS.enabled = true;
				context.getSource().sendFeedback(Component.literal("Wins: " + Stats.wins()));
				return 1;
			}));
			dispatcher.register(ClientCommandManager.literal("calc")
					.then(ClientCommandManager.argument("sum", StringArgumentType.greedyString()).executes(context -> {
						String sum = StringArgumentType.getString(context, "sum");
						try {
							context.getSource().sendFeedback(Component.literal(sum + " = " + calculate(sum)));
						} catch (RuntimeException e) {
							context.getSource().sendError(Component.literal("Use numbers with + - * / and brackets"));
						}
						return 1;
					})));
			dispatcher.register(ClientCommandManager.literal("timer")
					.then(ClientCommandManager.argument("minutes", IntegerArgumentType.integer(0, 600)).executes(context -> {
						int minutes = IntegerArgumentType.getInteger(context, "minutes");
						timerEnd = minutes == 0 ? 0 : System.currentTimeMillis() + minutes * 60_000L;
						if (minutes > 0) {
							Modules.TIMER.enabled = true;
							Config.save();
						}
						context.getSource().sendFeedback(Component.literal(minutes == 0 ? "Timer cleared" : "Timer set for " + minutes + " min"));
						return 1;
					})));
		});
	}

	public static String calculate(String sum) {
		String text = sum.replace(" ", "").replace('x', '*');
		if (text.length() > 100) throw new IllegalArgumentException("too long");
		int[] at = {0};
		double value = add(text, at);
		if (at[0] != text.length() || !Double.isFinite(value)) throw new IllegalArgumentException("not a sum");
		return new BigDecimal(value).round(new MathContext(10)).stripTrailingZeros().toPlainString();
	}

	private static double add(String s, int[] at) {
		double v = multiply(s, at);
		while (at[0] < s.length() && (s.charAt(at[0]) == '+' || s.charAt(at[0]) == '-')) {
			char op = s.charAt(at[0]++);
			double next = multiply(s, at);
			v = op == '+' ? v + next : v - next;
		}
		return v;
	}

	private static double multiply(String s, int[] at) {
		double v = single(s, at);
		while (at[0] < s.length() && (s.charAt(at[0]) == '*' || s.charAt(at[0]) == '/')) {
			char op = s.charAt(at[0]++);
			double next = single(s, at);
			v = op == '*' ? v * next : v / next;
		}
		return v;
	}

	private static double single(String s, int[] at) {
		if (at[0] < s.length() && s.charAt(at[0]) == '-') {
			at[0]++;
			return -single(s, at);
		}
		if (at[0] < s.length() && s.charAt(at[0]) == '(') {
			at[0]++;
			double v = add(s, at);
			if (at[0] >= s.length() || s.charAt(at[0]++) != ')') throw new IllegalArgumentException("missing bracket");
			return v;
		}
		int start = at[0];
		while (at[0] < s.length() && (Character.isDigit(s.charAt(at[0])) || s.charAt(at[0]) == '.')) at[0]++;
		return Double.parseDouble(s.substring(start, at[0]));
	}

	private Tools() {
	}
}
