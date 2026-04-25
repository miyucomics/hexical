package miyucomics.hexical.feature.dyeing.actions

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.env.PlayerBasedCastEnv
import at.petrak.hexcasting.api.casting.getBlockPos
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.misc.MediaConstants
import miyucomics.hexical.feature.dyeing.*
import miyucomics.hexical.init.HexicalAdvancements
import net.minecraft.block.Block
import net.minecraft.block.BlockState
import net.minecraft.entity.Entity
import net.minecraft.entity.passive.SheepEntity
import net.minecraft.state.property.Property
import net.minecraft.util.DyeColor
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Vec3d

object OpDye : SpellAction {
	override val argc = 2
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		val dye = args.getDye(1, argc)
		when (args[0]) {
			is EntityIota -> {
				val entity = args.getEntity(0, argc)
				env.assertEntityInRange(entity)
				val handler = DyeingEntityRegistry.resolve(entity, dye) ?: throw DyeableMishap(entity.pos)
				return SpellAction.Result(EntitySpell(entity, dye, handler), MediaConstants.DUST_UNIT / 8, listOf(ParticleSpray.cloud(entity.pos, 1.0)))
			}
			is Vec3Iota -> {
				val position = args.getBlockPos(0, argc)
				env.assertPosInRange(position)
				val state = env.world.getBlockState(position)
				val result = DyeingUtils.getResult(state.block, dye) ?: throw DyeableMishap(position.toCenterPos())
				return SpellAction.Result(BlockSpell(position, state, result), MediaConstants.DUST_UNIT / 8, listOf(ParticleSpray.cloud(Vec3d.ofCenter(position), 1.0)))
			}
			else -> throw MishapInvalidIota.of(args[0], 1, "entity_or_vector")
		}
	}

	private data class EntitySpell(val entity: Entity, val dye: DyeOption, val handler: DyeEntityHandler<*>) : RenderedSpell {
		override fun cast(env: CastingEnvironment) {
			if (env is PlayerBasedCastEnv && entity is SheepEntity && entity.color == DyeColor.BLUE && dye == DyeOption.RED)
				HexicalAdvancements.TRANSITION_SHEEP.trigger(env.caster!!)
			handler.applyTo(entity, dye)
		}
	}

	private data class BlockSpell(val pos: BlockPos, val oldState: BlockState, val newBlock: Block) : RenderedSpell {
		override fun cast(env: CastingEnvironment) {
			var newState = newBlock.defaultState
			oldState.properties.filter(newState.properties::contains).forEach {
				@Suppress("UNCHECKED_CAST")
				val prop = it as Property<Comparable<Any>>
				newState = newState.with(prop, oldState.get(prop))
			}
			val oldNbt = env.world.getBlockEntity(pos)?.createNbt()
			env.world.removeBlockEntity(pos)
			env.world.setBlockState(pos, newState)
			if (oldNbt != null) {
				env.world.getBlockEntity(pos)?.let { newEntity ->
					newEntity.readNbt(oldNbt)
					newEntity.markDirty()
				}
			}
		}
	}
}