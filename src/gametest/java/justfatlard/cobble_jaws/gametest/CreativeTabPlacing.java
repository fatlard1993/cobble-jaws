package justfatlard.cobble_jaws.gametest;

import justfatlard.cobble_jaws.Sharks;
import justfatlard.pandorical.gametest.CreativePlacing;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;

/**
 * The shark egg sits among vanilla's water creatures in Spawn Eggs, at its alphabetical spot after
 * the salmon.
 */
public final class CreativeTabPlacing implements FabricClientGameTest {
	private static final String MOD_ID = "cobble-jaws-justfatlard";

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, MOD_ID, session -> CreativePlacing.check(session, MOD_ID)
			.after(CreativeModeTabs.SPAWN_EGGS, Items.SALMON_SPAWN_EGG, Sharks.SPAWN_EGG)
			.verify());
		System.out.println("[cobble-jaws test] PASSED CreativeTabPlacing");
	}
}
