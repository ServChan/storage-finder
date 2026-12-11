package org.lts.storagefinder.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.lts.storagefinder.tooltip.ContainerPreview;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(Tooltip.class)
public abstract class ItemTooltipMixin {
    @WrapOperation(method = "createForItem(Ljava/util/List;Lnet/minecraft/network/chat/Component;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/client/gui/components/Tooltip;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getTooltipImage()Ljava/util/Optional;"))
    private static Optional<TooltipComponent> storagefinder$previewContainer(
            ItemStack stack, Operation<Optional<TooltipComponent>> original) {
        if (Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?>) {
            Optional<TooltipComponent> preview = ContainerPreview.forStack(stack);
            if (preview.isPresent()) {
                return preview;
            }
        }
        return original.call(stack);
    }
}
