package miyucomics.hexical.mixin;

import miyucomics.hexical.HexicalMain;
import miyucomics.hexical.init.HexicalItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = InGameHud.class, remap = false)
public abstract class InGameHudMixin {
	@Unique
	private static final Identifier HEXICAL_UI = HexicalMain.id("textures/gui/hexical_ui.png");

	@Inject(method = "drawHeart", at = @At("HEAD"), cancellable = true)
	private void amethystHearts(DrawContext context, InGameHud.HeartType type, int x, int y, int v, boolean blinking, boolean halfHeart, CallbackInfo ci) {
		ClientPlayerEntity player = MinecraftClient.getInstance().player;
		if (player == null || !player.getEquippedStack(EquipmentSlot.HEAD).isOf(HexicalItems.LEI))
			return;
		if (type == InGameHud.HeartType.NORMAL) {
			context.drawTexture(HEXICAL_UI, x, y, halfHeart ? 9 : 0, v, 9, 9);
			ci.cancel();
		} else if (type == InGameHud.HeartType.CONTAINER) {
			context.drawTexture(HEXICAL_UI, x, y, 18, v, 9, 9);
			ci.cancel();
		}
	}
}