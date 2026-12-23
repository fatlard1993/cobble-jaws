package justfatlard.cobble_jaws.gametest;

import com.minedew.fishing.fish.FishSize;
import com.minedew.fishing.fish.Quarry;
import justfatlard.cobble_jaws.Shark;
import justfatlard.cobble_jaws.Sharks;
import justfatlard.pandorical.entitykind.EntityKinds;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import justfatlard.cobble_jaws.integration.SharkBites;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.fish.Cod;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

/**
 * What the mod promises, in a glass tank in the sky: a shark ignores you until you come near its
 * pup, hunts and eats a cod without leaving it floating, breathes water, is no dolphin, is called a
 * Shark, is drawn by a Pandorical client from its own body and shown to a vanilla one as a dolphin,
 * and the big one on a fishing line comes up alive and after you.
 */
public final class SharkBehaviour implements FabricClientGameTest {

	private static final int TANK = 10;
	private static final int DEPTH = 5;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			connection.waitForChunksRender();
			server.runCommand("gamemode survival @a");
			server.runCommand("gamerule spawn_mobs false");
			BlockPos tank = server.computeOnServer(s ->
				connection.getServerPlayer().blockPosition().above(40));
			server.runOnServer(s -> fill(s.overworld(), tank));

			// A shark is a whole shark: sized, named, breathing water.
			UUID shark = server.computeOnServer(s -> {
				ServerLevel level = s.overworld();
				Shark made = spawn(level, tank.offset(3, 2, 3), false);
				check(made.getScale() > 1.1F, "a shark is dolphin-sized: " + made.getScale());
				float tall = EntityTypes.DOLPHIN.getHeight() * Shark.WILD_SCALE;
				check(Math.abs(made.getBoundingBox().getYsize() - tall) < 0.01,
					"a shark is hit as if " + made.getBoundingBox().getYsize() + " tall, not " + tall);
				check(made.getMaxHealth() > 20F, "a shark is as frail as a dolphin: " + made.getMaxHealth());
				check("Shark".equals(made.getName().getString()), "a shark is called " + made.getName().getString());
				check(made.canBreatheUnderwater(), "a shark has to come up for air");
				check(made.getBreedOffspring(level, made) instanceof Shark, "a shark's pup is a dolphin");
				return made.getUUID();
			});

			// Grown sharks come in sizes, none smaller than the smallest, and a pup takes one as it grows up.
			String sizes = server.computeOnServer(s -> {
				ServerLevel level = s.overworld();
				float least = Float.MAX_VALUE, most = 0F;
				for (int i = 0; i < 40; i++) {
					Shark one = Sharks.SHARK.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
					one.finalizeSpawn(level, level.getCurrentDifficultyAt(tank), EntitySpawnReason.SPAWN_ITEM_USE,
						new AgeableMob.AgeableMobGroupData(false));
					least = Math.min(least, one.getScale());
					most = Math.max(most, one.getScale());
					if (Math.abs(one.getMaxHealth() - 20F * one.getScale()) > 0.01F) return "a shark's health is not its size";
					one.discard();
				}
				if (least < Shark.WILD_SCALE - 0.001F || most > Shark.LARGEST_WILD_SCALE + 0.001F) {
					return "grown sharks came from " + least + " to " + most;
				}
				if (most - least < 0.1F) return "forty grown sharks were all near one size: " + least + " to " + most;
				Shark pup = Sharks.SHARK.create(level, EntitySpawnReason.BREEDING);
				pup.setBaby(true);
				pup.setAge(0);
				if (pup.isBaby() || pup.getScale() < Shark.WILD_SCALE - 0.001F) return "a pup grew up to " + pup.getScale();
				pup.discard();
				return "";
			});
			check(sizes.isEmpty(), sizes);

			// A Pandorical client draws it from its own body, under the shark's own type.
			context.waitTicks(10);
			String seen = context.computeOnClient(client -> {
				net.minecraft.world.entity.Entity entity = null;
				for (var each : client.level.entitiesForRendering()) {
					if (each.getUUID().equals(shark)) entity = each;
				}
				if (entity == null) return "nothing";
				// A generic mob on a client without the mod; the Shark itself where the mod is
				// installed, as it is in this singleplayer world. Either way, drawn from its body.
				var renderer = client.getEntityRenderDispatcher().getRenderer(entity);
				if (renderer == null) return "no renderer";
				return renderer.getClass().getSimpleName() + " for "
					+ net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
			});
			check(seen.equals("BodyRenderer for cobble-jaws-justfatlard:shark"), "the client drew the shark with " + seen);

			// A vanilla client is shown a dolphin in its place, which can read everything a shark syncs.
			server.runOnServer(s -> {
				ServerPlayer player = connection.getServerPlayer();
				Shark made = (Shark) s.overworld().getEntity(shark);
				EntityKinds.understood(player.getUUID(), false);
				try {
					check(EntityKinds.mayShow(made, player), "a vanilla client was refused a shark it has a fallback for");
					var packet = EntityKinds.forPlayer(new ClientboundAddEntityPacket(made.getId(), made.getUUID(),
						made.getX(), made.getY(), made.getZ(), 0F, 0F, made.getType(), 0, Vec3.ZERO, 0), player);
					check(packet.getType() == EntityTypes.DOLPHIN, "a vanilla client was sent " + packet.getType());
				} finally {
					EntityKinds.understood(player.getUUID(), true);
				}
				var packet = EntityKinds.forPlayer(new ClientboundAddEntityPacket(made.getId(), made.getUUID(),
					made.getX(), made.getY(), made.getZ(), 0F, 0F, made.getType(), 0, Vec3.ZERO, 0), player);
				check(packet.getType() == Sharks.SHARK, "a Pandorical client was sent " + packet.getType());
			});

			// Left alone, it leaves you alone: in the water with it for five seconds.
			server.runOnServer(s -> connection.getServerPlayer().teleportTo(
				tank.getX() + 5.5, tank.getY() + 2, tank.getZ() + 5.5));
			context.waitTicks(100);
			server.runOnServer(s -> check(((Shark) s.overworld().getEntity(shark)).getTarget() == null,
				"a shark nobody touched went after the player"));

			// Near its pup, it does not.
			server.runOnServer(s -> spawn(s.overworld(), tank.offset(5, 2, 6), true));
			boolean guarded = false;
			for (int i = 0; i < 10 && !guarded; i++) {
				context.waitTicks(20);
				guarded = server.computeOnServer(s -> ((Shark) s.overworld().getEntity(shark)).getTarget()
					instanceof ServerPlayer);
			}
			check(guarded, "a shark let the player swim right up to its pup");

			// Clear the tank of everything but the shark; then feed it.
			server.runOnServer(s -> {
				ServerLevel level = s.overworld();
				// Up on the roof, out of the water and out of reach, where a survival player can
				// stand for a minute and a half without drowning or falling.
				connection.getServerPlayer().teleportTo(tank.getX() + 5.5, tank.getY() + DEPTH + 4,
					tank.getZ() + 5.5);
				level.getEntitiesOfClass(Shark.class, box(tank), d -> !d.getUUID().equals(shark))
					.forEach(Shark::discard);
				Shark made = (Shark) level.getEntity(shark);
				made.setTarget(null);
				made.setLastHurtByMob(null);
				made.setHealth(made.getMaxHealth() - 8F);
				Cod cod = EntityTypes.COD.create(level, EntitySpawnReason.COMMAND);
				cod.snapTo(tank.getX() + 7.5, tank.getY() + 2, tank.getZ() + 7.5);
				cod.setPersistenceRequired();
				level.addFreshEntity(cod);
			});
			boolean eaten = false;
			for (int i = 0; i < 90 && !eaten; i++) {
				context.waitTicks(20);
				eaten = server.computeOnServer(s -> s.overworld()
					.getEntitiesOfClass(Cod.class, box(tank), Cod::isAlive).isEmpty());
			}
			check(eaten, "a shark sat in a tank with a cod for ninety seconds and never ate it");
			context.waitTicks(5);
			server.runOnServer(s -> {
				ServerLevel level = s.overworld();
				List<ItemEntity> floating = level.getEntitiesOfClass(ItemEntity.class, box(tank),
					item -> item.getItem().is(Items.COD));
				check(floating.isEmpty(), "an eaten cod was left floating");
				Shark made = (Shark) level.getEntity(shark);
				check(made.getHealth() > made.getMaxHealth() - 8F, "a meal did not feed the shark");
			});

			// On a fishing line: the small one pays out, the large one comes up alive.
			server.runOnServer(s -> {
				ServerLevel level = s.overworld();
				ServerPlayer player = connection.getServerPlayer();
				player.teleportTo(tank.getX() + 5.5, tank.getY() + DEPTH + 1, tank.getZ() + 0.5);
				level.getEntitiesOfClass(Shark.class, box(tank)).forEach(Shark::discard);
				Quarry quarry = sharkQuarry();
				Vec3 origin = new Vec3(tank.getX() + 5.5, tank.getY() + DEPTH - 0.5, tank.getZ() + 5.5);
				check(quarry.getBonusItem() == Items.COD, "a shark is not cut into whitefish");
				check(!quarry.landAlive(level, player, origin, FishSize.SMALL), "a small shark came up alive");
				check(!quarry.landAlive(level, player, origin, FishSize.MEDIUM), "a medium shark came up alive");
				check(level.getEntitiesOfClass(Shark.class, box(tank)).isEmpty(),
					"a shark that was landed was put in the water too");
				check(quarry.landAlive(level, player, origin, FishSize.LARGE), "a large shark was landed");
				List<Shark> up = level.getEntitiesOfClass(Shark.class, box(tank));
				check(up.size() == 1, "a large shark did not surface");
				check(up.getFirst().getTarget() == player, "a hooked shark came up calm");
				check(up.getFirst().getScale() > Shark.WILD_SCALE, "a large shark is wild-sized");
			});
		}
	}

	private static Quarry sharkQuarry() {
		try {
			var field = SharkBites.class.getDeclaredField("SHARK");
			field.setAccessible(true);
			return (Quarry) field.get(null);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError("could not reach the shark quarry", e);
		}
	}

	private static Shark spawn(ServerLevel level, BlockPos at, boolean pup) {
		Shark shark = Sharks.SHARK.create(level, EntitySpawnReason.COMMAND);
		if (pup) shark.setAge(-24000);
		shark.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
		shark.setPersistenceRequired();
		level.addFreshEntity(shark);
		return shark;
	}

	/**
	 * A closed glass tank, water with an air gap over it. Closed because a shark that breaks the
	 * surface in a tank in the sky with an open top is a forty-block drop one splash away.
	 */
	private static void fill(ServerLevel level, BlockPos corner) {
		for (int x = -1; x <= TANK; x++) for (int z = -1; z <= TANK; z++) for (int y = 0; y <= DEPTH + 3; y++) {
			boolean wall = x < 0 || z < 0 || x == TANK || z == TANK || y == 0 || y == DEPTH + 3;
			level.setBlockAndUpdate(corner.offset(x, y, z), wall ? Blocks.GLASS.defaultBlockState()
				: y <= DEPTH ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState());
		}
	}

	private static AABB box(BlockPos corner) {
		return new AABB(corner.getX(), corner.getY(), corner.getZ(),
			corner.getX() + TANK, corner.getY() + DEPTH + 3, corner.getZ() + TANK);
	}

	private static void check(boolean condition, String failure) {
		if (!condition) throw new AssertionError(failure);
	}
}
