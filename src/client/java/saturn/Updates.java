package saturn;

import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Asks GitHub once whether a newer Saturn Client has been released. */
public final class Updates {
	public static final String PAGE = "https://github.com/clementejohnnylee-hub/saturn-client/releases";
	private static volatile String newer;

	/** The newer version number, or null. */
	public static String newer() {
		return newer;
	}

	static void check() {
		String current = FabricLoader.getInstance().getModContainer("saturn").map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("");
		HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.github.com/repos/clementejohnnylee-hub/saturn-client/releases/latest"))
				.timeout(Duration.ofSeconds(10)).header("Accept", "application/vnd.github+json").build();
		HttpClient.newHttpClient().sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
			if (response.statusCode() != 200) return;
			String tag = JsonParser.parseString(response.body()).getAsJsonObject().get("tag_name").getAsString();
			String latest = tag.replaceFirst("^v", "").replaceFirst("-build.*", "");
			if (compare(latest, current) > 0) newer = latest;
		}).exceptionally(e -> null);
	}

	private static int compare(String a, String b) {
		String[] left = a.split("\\."), right = b.split("\\.");
		try {
			for (int i = 0; i < Math.max(left.length, right.length); i++) {
				int x = i < left.length ? Integer.parseInt(left[i]) : 0, y = i < right.length ? Integer.parseInt(right[i]) : 0;
				if (x != y) return Integer.compare(x, y);
			}
		} catch (NumberFormatException e) {
			return 0;
		}
		return 0;
	}

	private Updates() {
	}
}
