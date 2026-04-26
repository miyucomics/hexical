package miyucomics.hexical.mixin;

import at.petrak.hexcasting.api.utils.MediaHelper;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import miyucomics.hexical.feature.charming.CharmUtilities;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DrawContext.class)
public class DrawContextMixin {
	@Inject(method = "drawItemInSlot(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;push()V"))
	public void renderCharmedItemMedia(TextRenderer textRenderer, ItemStack stack, int x, int y, String countOverride, CallbackInfo ci) {
		DrawContext graphics = (DrawContext) (Object) this;
		if (!Screen.hasShiftDown() || !CharmUtilities.isStackCharmed(stack))
			return;
		float progress = (float) CharmUtilities.getMedia(stack) / CharmUtilities.getMaxMedia(stack);
		int color = MediaHelper.mediaBarColor(CharmUtilities.getMedia(stack), CharmUtilities.getMaxMedia(stack));
		graphics.fill(RenderLayer.getGuiOverlay(), x + 2, y + 13, x + 15, y + 15, -16777216);
		graphics.fill(RenderLayer.getGuiOverlay(), x + 2, y + 13, x + 2 + (int) (progress * 13f), y + 14, color | -16777216);
	}

	@WrapOperation(method = "drawItemInSlot(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isItemBarVisible()Z"))
	public boolean turnOffDurabilityBar(ItemStack stack, Operation<Boolean> original) {
		if (Screen.hasShiftDown() && CharmUtilities.isStackCharmed(stack))
			return false;
		return original.call(stack);
	}
}