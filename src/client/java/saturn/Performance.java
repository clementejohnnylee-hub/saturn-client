package saturn;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ParticleStatus;

/** One-tap presets for the video settings that cost the most. */
public enum Performance {
	BALANCED("Balanced", "Smoother, still pretty", 8, 6, 0.75, ParticleStatus.DECREASED, CloudStatus.FAST, true, 1),
	TURBO("Turbo", "For most phones", 6, 5, 0.75, ParticleStatus.MINIMAL, CloudStatus.OFF, false, 0),
	POTATO("Potato", "Highest FPS", 3, 5, 0.5, ParticleStatus.MINIMAL, CloudStatus.OFF, false, 0),
	QUALITY("Quality", "Looks best", 12, 8, 1.0, ParticleStatus.ALL, CloudStatus.FANCY, true, 2);

	public final String label;
	public final String about;
	private final int render, simulation, blend;
	private final double entities;
	private final ParticleStatus particles;
	private final CloudStatus clouds;
	private final boolean shadows;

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

	public void apply() {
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
