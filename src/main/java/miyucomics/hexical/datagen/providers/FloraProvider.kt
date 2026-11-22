package miyucomics.hexical.datagen.providers

import com.google.gson.JsonObject
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.init.HexicalBlocks
import net.minecraft.block.Block
import net.minecraft.block.Blocks
import net.minecraft.data.DataOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.DataWriter
import net.minecraft.registry.Registries
import java.util.concurrent.CompletableFuture

object FloraProvider {
	lateinit var task: (DataWriter, DataOutput) -> CompletableFuture<*>
	val patchouliPages = mutableListOf<JsonObject>()

	fun init() {
		val data = JsonObject()
		defaultRecipes.forEach { (flower, cost) ->
			val id = Registries.BLOCK.getId(flower).toString()
			val name = Registries.BLOCK.getId(flower).path
			data.addProperty(id, cost)
			patchouliPages.add(JsonObject().apply {
				addProperty("type", "hexcasting:flora")
				addProperty("title", flower.translationKey)
				addProperty("block", id)
				addProperty("cost", cost)
				addProperty("text", "hexical.page.flora.$name")
			})
		}

		task = { writer, output -> DataProvider.writeToPath(writer, data, output.getResolver(DataOutput.OutputType.DATA_PACK, "flora").resolve(HexicalMain.id("default"), "json")) }
	}

	val defaultRecipes: Map<Block, Long> = mapOf(
		Blocks.PINK_PETALS to 2500,

		Blocks.GRASS to 3000,
		Blocks.TALL_GRASS to 3000,

		Blocks.FERN to 3500,
		Blocks.LARGE_FERN to 3500,
		Blocks.NETHER_SPROUTS to 3500,
		Blocks.SEAGRASS to 3500,

		Blocks.DANDELION to 5000,
		Blocks.POPPY to 5000,
		Blocks.BLUE_ORCHID to 5000,
		Blocks.ALLIUM to 5000,
		Blocks.AZURE_BLUET to 5000,
		Blocks.RED_TULIP to 5000,
		Blocks.PINK_TULIP to 5000,
		Blocks.ORANGE_TULIP to 5000,
		Blocks.WHITE_TULIP to 5000,
		Blocks.OXEYE_DAISY to 5000,
		Blocks.CORNFLOWER to 5000,
		Blocks.LILY_OF_THE_VALLEY to 5000,
		Blocks.SUNFLOWER to 5000,
		Blocks.ROSE_BUSH to 5000,
		Blocks.PEONY to 5000,
		Blocks.LILAC to 5000,
		Blocks.KELP to 5000,

		Blocks.RED_MUSHROOM to 6000,
		Blocks.BROWN_MUSHROOM to 6000,
		Blocks.CRIMSON_FUNGUS to 6000,
		Blocks.WARPED_FUNGUS to 6000,
		Blocks.CRIMSON_ROOTS to 6000,
		Blocks.WARPED_ROOTS to 6000,
		Blocks.SEA_PICKLE to 6000,

		Blocks.SMALL_DRIPLEAF to 7000,
		Blocks.BIG_DRIPLEAF to 7000,

		Blocks.DEAD_BUSH to 7500,
		Blocks.NETHER_WART to 7500,

		HexicalBlocks.PERIWINKLE_FLOWER to 10000,
		Blocks.TORCHFLOWER to 15000,
		Blocks.PITCHER_PLANT to 15000,

		Blocks.BAMBOO to 50000,
		Blocks.ACACIA_SAPLING to 50000,
		Blocks.BIRCH_SAPLING to 50000,
		Blocks.CHERRY_SAPLING to 50000,
		Blocks.DARK_OAK_SAPLING to 50000,
		Blocks.JUNGLE_SAPLING to 50000,
		Blocks.OAK_SAPLING to 50000,
		Blocks.SPRUCE_SAPLING to 50000,
		Blocks.MANGROVE_PROPAGULE to 50000,
		Blocks.SUGAR_CANE to 50000,

		Blocks.WITHER_ROSE to 100000,
		Blocks.CACTUS to 100000
	)
}