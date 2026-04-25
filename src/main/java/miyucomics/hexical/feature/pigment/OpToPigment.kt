package miyucomics.hexical.feature.pigment

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.getItemEntity
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadCaster
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.item.PigmentItem
import at.petrak.hexcasting.api.pigment.FrozenPigment
import at.petrak.hexcasting.common.lib.HexItems
import at.petrak.hexcasting.xplat.IXplatAbstractions
import miyucomics.hexical.feature.dyeing.DyeIota
import miyucomics.hexical.feature.dyeing.getColoredDye
import miyucomics.hexpose.iotas.getItemType
import net.minecraft.entity.ItemEntity
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.item.DyeItem
import net.minecraft.item.ItemStack
import ram.talia.moreiotas.api.casting.iota.ItemTypeIota

object OpToPigment : ConstMediaAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		val casterUUID = env.castingEntity?.uuid ?: throw MishapBadCaster()

		val pigment = when (args[0]) {
			is DyeIota -> FrozenPigment(ItemStack(HexItems.DYE_PIGMENTS[args.getColoredDye(0, argc)]), casterUUID)
			is EntityIota -> {
				when (val entity = args.getEntity(0, argc)) {
					is PlayerEntity -> IXplatAbstractions.INSTANCE.getPigment(entity)
					is ItemEntity -> {
						val item = args.getItemEntity(0, argc)
						env.assertEntityInRange(item)
						val stack = item.stack
						if (stack.item is PigmentItem) FrozenPigment(stack, casterUUID) else null
					}
					else -> null
				}
			}
			is ItemTypeIota -> when (val item = args.getItemType(0, argc)) {
				is DyeItem -> FrozenPigment(ItemStack(HexItems.DYE_PIGMENTS[item.color]), casterUUID)
				is PigmentItem -> FrozenPigment(ItemStack(item), casterUUID)
				else -> null
			}
			else -> null
		} ?: throw MishapInvalidIota.of(args[0], 0, "containing_pigment")

		return pigment.asActionResult
	}
}