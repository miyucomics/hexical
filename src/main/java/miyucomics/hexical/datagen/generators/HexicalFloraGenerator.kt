package miyucomics.hexical.datagen.generators

import miyucomics.hexical.datagen.providers.FloraProvider
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.DataWriter
import java.util.concurrent.CompletableFuture

class HexicalFloraGenerator(val output: FabricDataOutput) : DataProvider {
	override fun getName() = "Hexical Flora"
	override fun run(writer: DataWriter): CompletableFuture<*> = FloraProvider.task(writer, output)
}