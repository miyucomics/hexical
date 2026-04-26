package miyucomics.hexical.feature.patchouli

import at.petrak.hexcasting.common.items.magic.ItemMediaHolder
import miyucomics.hexical.misc.TextUtilities
import net.minecraft.text.Style
import net.minecraft.world.World
import vazkii.patchouli.api.IComponentProcessor
import vazkii.patchouli.api.IVariable
import vazkii.patchouli.api.IVariableProvider

@Suppress("unused")
class FloraProcessor : IComponentProcessor {
	var rawCost: Long = 0L

	override fun setup(world: World, vars: IVariableProvider) {
		rawCost = vars.get("cost").asNumber().toLong()
	}

	override fun process(world: World, key: String): IVariable? {
		if (key == "cost_text")
			return IVariable.from(TextUtilities.getCostText(this.rawCost).setStyle(Style.EMPTY.withColor(ItemMediaHolder.HEX_COLOR)))
		return null
	}
}