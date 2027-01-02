package vazkii.patchouli.mixin.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import vazkii.patchouli.client.gui.GuiButtonInventoryBook;
import vazkii.patchouli.common.base.PatchouliConfig;
import vazkii.patchouli.common.book.Book;
import vazkii.patchouli.common.book.BookRegistry;

import java.util.List;

@Mixin(AbstractRecipeBookScreen.class)
public abstract class MixinInventoryScreen {

	@Inject(at = @At("RETURN"), method = "init()V")
	private void onGuiInitPost(CallbackInfo info) {
		if (!((Object) this instanceof InventoryScreen screen)) {
			return;
		}

		var bookID = Identifier.tryParse(PatchouliConfig.get().inventoryButtonBook());
		Book book = BookRegistry.INSTANCE.books.get(bookID);
		if (book == null) {
			return;
		}

		AccessorScreen accessor = (AccessorScreen) this;
		Renderable replaced = null;
		Button replacement = null;
		for (int i = 0; i < accessor.getRenderables().size(); i++) {
			Renderable button = accessor.getRenderables().get(i);
			if (button instanceof ImageButton tex) {
				replaced = button;
				replacement = new GuiButtonInventoryBook(book, tex.getX(), tex.getY() - 1);
				accessor.getRenderables().set(i, replacement);
				break;
			}
		}

		List<? extends GuiEventListener> children = screen.children();
		int i = children.indexOf(replaced);
		if (i >= 0) {
			((List<GuiEventListener>) children).set(i, replacement);
		}

		i = accessor.getNarratables().indexOf(replaced);
		if (i >= 0) {
			accessor.getNarratables().set(i, replacement);
		}
	}
}
