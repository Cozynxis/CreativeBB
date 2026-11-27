package dev.cozynxis.creativebb.mixin;
import dev.cozynxis.creativebb.CreativeBBScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeInventoryMixin extends Screen {
    protected CreativeInventoryMixin(Component title) { super(title); }
    @Inject(method = "init", at = @At("TAIL"))
    private void creativebb$init(CallbackInfo ci) {
        addRenderableWidget(Button.builder(Component.literal("CreativeBB"),
            b -> Minecraft.getInstance().setScreen(new CreativeBBScreen(this)))
            .bounds(width - 105, 7, 98, 20).build());
    }
}
