package justfatlard.cobble_jaws.gametest;

import justfatlard.cobble_jaws.Shark;
import justfatlard.cobble_jaws.Sharks;
import justfatlard.pandorical.api.PandoricalApi;
import justfatlard.pandorical.gametest.Pictures;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * The picture for the readme: a shark and its pup in a warm sea, seen from under the water.
 */
public final class Showcase implements FabricClientGameTest {
	private static final long SEED = 20261218L;

	@Override
	public void runTest(ClientGameTestContext context) {
		// Only a picture comes of this, so without -Ppictures its world is not built at all.
		if (!Pictures.wanted()) return;
		try (TestSingleplayerContext world = Pictures.world(context, SEED)) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			server.waitFor(s -> PandoricalApi.isContentReady(connection.getServerPlayer()));
			Pictures.stage(context, server, Pictures.MORNING);

			BlockPos sea = server.computeOnServer(s -> {
				BlockPos spawn = connection.getServerPlayer().blockPosition();
				for (String biome : new String[] {"minecraft:warm_ocean", "minecraft:lukewarm_ocean", "minecraft:ocean"}) {
					BlockPos found = Pictures.near(s.overworld(), spawn, biome);
					if (found != null) return found;
				}
				throw new AssertionError("no sea near spawn");
			});
			int surface = server.computeOnServer(s -> s.overworld().getSeaLevel());
			Pictures.look(server, new Vec3(sea.getX() + 0.5, surface + 6, sea.getZ() - 8), new Vec3(sea.getX() + 0.5, surface, sea.getZ() + 0.5));
			Pictures.settle(context, connection);

			Vec3 at = server.computeOnServer(s -> {
				ServerLevel level = s.overworld();
				int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR, sea.getX(), sea.getZ());
				double y = Math.max(floor + 2.5, surface - 5.0);
				Vec3 centre = new Vec3(sea.getX() + 0.5, y, sea.getZ() + 0.5);
				pose(level, centre, false, 260F);
				pose(level, centre.add(-2.2, 1.0, 2.6), true, 250F);
				return centre;
			});
			context.waitTicks(20);
			// Under the surface, off the shark's flank, looking a little up at it.
			Pictures.look(server, at.add(-0.5, -2.4, -7.5), at.add(-0.6, 0.4, 0.8));
			Pictures.shoot(context, connection, "shark");
		}
	}

	/** Still, level, hanging where it was put, nose to {@code yaw}. */
	private static void pose(ServerLevel level, Vec3 at, boolean pup, float yaw) {
		Shark shark = Sharks.SHARK.create(level, EntitySpawnReason.COMMAND);
		if (pup) shark.setAge(-24000);
		shark.snapTo(at.x, at.y, at.z, yaw, 0F);
		shark.setYHeadRot(yaw);
		shark.setYBodyRot(yaw);
		shark.setNoAi(true);
		shark.setNoGravity(true);
		shark.setPersistenceRequired();
		level.addFreshEntity(shark);
	}
}
