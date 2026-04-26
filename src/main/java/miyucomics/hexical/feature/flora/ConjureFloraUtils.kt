package miyucomics.hexical.feature.flora

import com.google.gson.JsonParser
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.misc.InitHook
import net.fabricmc.fabric.api.resource.ResourceManagerHelper
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener
import net.minecraft.block.Block
import net.minecraft.registry.Registries
import net.minecraft.resource.ResourceManager
import net.minecraft.resource.ResourceType
import net.minecraft.util.Identifier

object ConjureFloraUtils : InitHook() {
	val CONJURABLE_FLORA: HashMap<Block, Long> = HashMap()

	override fun init() {
		ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(object : SimpleSynchronousResourceReloadListener {
			override fun getFabricId() = HexicalMain.id("flora")
			override fun reload(manager: ResourceManager) {
				CONJURABLE_FLORA.clear()
				manager.findResources("flora") { it.path.endsWith(".json") }.values.forEach { resource ->
					val json = resource.reader.use { JsonParser.parseReader(it).asJsonObject }
					json.entrySet().forEach { (key, value) ->
						val id = Identifier.tryParse(key) ?: return@forEach
						if (!Registries.BLOCK.containsId(id))
							return@forEach
						CONJURABLE_FLORA[Registries.BLOCK.get(id)] = value.asLong
					}
				}
			}
		})
	}
}