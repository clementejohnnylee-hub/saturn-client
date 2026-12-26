package saturn;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ParticleStatus;

/** One-tap presets for the video settings that cost the most. */
enum Performance {
	BALANCED("Balanced", "Smoother, still pretty", 8, 6, 0.75, ParticleStatus.DECREASED, CloudStatus.FAST, true, 1),
	TURBO("Turbo", "For most phones", 6, 5, 0.75, ParticleStatus.MINIMAL, CloudStatus.OFF, false, 0),
	POTATO("Potato", "Highest FPS", 3, 5, 0.5, ParticleStatus.MINIMAL, CloudStatus.OFF, false, 0),
	QUALITY("Quality", "Looks best", 12, 8, 1.0, ParticleStatus.ALL, CloudStatus.FANCY, true, 2);

	final String label;
	final String about;
	private final int render;
	private final int simulation;
	private final double entities;
	private final ParticleStatus particles;
	private final CloudStatus clouds;
	private final boolean shadows;
	private final int blend;

	Performance(String label, String about, int render, int simulation, double entities,
			ParticleStatus particles, CloudStatus clouds, boolean shadows, int blend) {
		this.label = label;
		this.about = about;
		this.render = render;
		this.simulation = simulation;
		this.entities = entities;
		this.particles = particles;
		this.clouds = clouds;
		this.shadows = shadows;
		this.blend = blend;
	}

	void apply() {
		var o = Minecraft.getInstance().options;
		o.renderDistance().set(render);
		o.simulationDistance().set(simulation);
		o.entityDistanceScaling().set(entities);
		o.particles().set(particles);
		o.cloudStatus().set(clouds);
		o.entityShadows().set(shadows);
		o.biomeBlendRadius().set(blend);
		o.enableVsync().set(false);
		o.save();
	}
}
