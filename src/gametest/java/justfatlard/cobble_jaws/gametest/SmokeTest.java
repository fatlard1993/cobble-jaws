package justfatlard.cobble_jaws.gametest;

import java.util.List;
import java.util.Map;
import justfatlard.cobble_jaws.Sharks;
import justfatlard.pandorical.gametest.CreativePlacing;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;

/**
 * This mod loads, its mixins bind, and a world comes up with it installed.
 *
 * <p>At the full level it also checks the shark's composed voice loads: its thrash, hurt, death,
 * bite and feeding are its own, built from wet slaps and thuds, so none of them tells a player a
 * salmon or a dolphin is about.
 */
public final class SmokeTest implements FabricClientGameTest {
	private static final String MOD_ID = "cobble-jaws-justfatlard";

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, "cobble-jaws-justfatlard", session -> {
			CreativePlacing.check(session, MOD_ID)
				.after(CreativeModeTabs.SPAWN_EGGS, Items.SALMON_SPAWN_EGG, Sharks.SPAWN_EGG)
				.verify();
			// Each has to load, keep its pattern, and name only sounds the game has.
			// Pandorical's client classes are not on this test's compile path, so it is asked by name.
			for (var voice : Map.of("thrash", 1, "hurt", 1, "death", 3, "bite", 2, "feed", 3).entrySet()) {
				String name = voice.getKey();
				var id = Identifier.fromNamespaceAndPath("cobble-jaws-justfatlard", name);
				Object composed = context.computeOnClient(client -> call(strands(), null, "composed", id));
				if (composed == null) throw new AssertionError("the shark's " + name + " was not loaded as a composed sound");
				List<?> steps = (List<?>) call(composed.getClass(), composed, "pattern");
				if (steps.size() != voice.getValue()) throw new AssertionError("the shark's " + name + " lost its pattern: " + steps);
				for (Object named : (List<?>) call(composed.getClass(), composed, "sounds")) {
					if (context.computeOnClient(client -> client.getSoundManager().getSoundEvent((Identifier) named)) == null) {
						throw new AssertionError("the shark's " + name + " names " + named + ", which the game has no sound for");
					}
				}
			}
		});
	}

	private static Class<?> strands() {
		try {
			return Class.forName("justfatlard.pandorical.client.ambience.Strands");
		} catch (ClassNotFoundException e) {
			throw new AssertionError("Pandorical has no Strands to ask for composed sounds", e);
		}
	}

	private static Object call(Class<?> type, Object on, String method, Object... args) {
		try {
			for (var each : type.getMethods()) {
				if (each.getName().equals(method) && each.getParameterCount() == args.length) return each.invoke(on, args);
			}
		} catch (ReflectiveOperationException e) {
			throw new AssertionError("could not ask Pandorical's " + type.getSimpleName() + "." + method, e);
		}
		throw new AssertionError("Pandorical's " + type.getSimpleName() + " has no " + method);
	}
}
