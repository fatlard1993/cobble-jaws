package justfatlard.cobble_jaws;

import justfatlard.pandorical.api.EntityRegistration;
import justfatlard.pandorical.api.ItemRegistration;
import justfatlard.pandorical.api.PandoricalApi;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The shark as the game knows it: an entity type, its spawn egg, and how Pandorical draws it.
 *
 * <p>Pandorical clients build it from its model alone - a tall dorsal fin, an upright tail, a blunt
 * snout - and swing its tail side to side as it swims. Vanilla clients are shown a dolphin in its
 * place, because a shark nobody can see biting you is worse than a dolphin that does; a dolphin can
 * read everything a shark syncs, which is what lets it stand in. It is a dolphin's size, and a
 * shark's extra bulk is its scale attribute, which every client reads.
 */
public final class Sharks {
	private Sharks() {}

	private static final Identifier ID = Identifier.fromNamespaceAndPath(Main.MOD_ID, "shark");

	public static final EntityType<Shark> SHARK = FabricEntityType.Builder.createMob(Shark::new,
			MobCategory.WATER_CREATURE, mob -> mob
				.spawnPlacement(SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
					AgeableWaterCreature::checkSurfaceAgeableWaterCreatureSpawnRules)
				.defaultAttributes(Shark::createAttributes))
		.sized(EntityTypes.DOLPHIN.getWidth(), EntityTypes.DOLPHIN.getHeight())
		.eyeHeight(EntityTypes.DOLPHIN.getDimensions().eyeHeight())
		.build(ResourceKey.create(Registries.ENTITY_TYPE, ID));

	private static final Identifier EGG_ID = Identifier.fromNamespaceAndPath(Main.MOD_ID, "shark_spawn_egg");

	public static final Item SPAWN_EGG = new SpawnEggItem(new Item.Properties()
		.setId(ResourceKey.create(Registries.ITEM, EGG_ID))
		.spawnEgg(SHARK));

	/** The shark's own body and how it moves, from {@code generate_textures.py}. */
	public static final Identifier MODEL = Identifier.fromNamespaceAndPath(Main.MOD_ID, "shark");
	public static final Identifier SKIN = Identifier.fromNamespaceAndPath(Main.MOD_ID, "textures/entity/shark.png");

	public static void register() {
		Registry.register(BuiltInRegistries.ENTITY_TYPE, ID, SHARK);
		Registry.register(BuiltInRegistries.ITEM, EGG_ID, SPAWN_EGG);

		PandoricalApi.content().registerEntity(SHARK, new EntityRegistration()
			.model(MODEL)
			.texture(SKIN)
			.vanillaFallback(EntityTypes.DOLPHIN));
		PandoricalApi.content().registerItem(EGG_ID.toString(), new ItemRegistration());

		// Among vanilla's water creatures, which the tab keeps alphabetical: after the salmon
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS)
			.register(output -> output.insertAfter(Items.SALMON_SPAWN_EGG, SPAWN_EGG));
	}
}
