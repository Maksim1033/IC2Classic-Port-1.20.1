package ic2.core.block.storage.components;

import com.mojang.blaze3d.vertex.PoseStack;
import ic2.core.block.base.tiles.impls.BaseTransformerTileEntity;
import ic2.core.inventory.gui.IC2Screen;
import ic2.core.inventory.gui.components.GuiWidget;
import ic2.core.platform.registries.IC2Items;
import ic2.core.utils.math.geometry.Box2i;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.gui.widget.ExtendedButton;

public class TransformerComponent extends GuiWidget {
   BaseTransformerTileEntity tile;
   ItemStack wrenchStack;

   public TransformerComponent(BaseTransformerTileEntity tile) {
      super(Box2i.EMPTY_BOX);
      this.tile = tile;
   }

   @Override
   protected void addRequests(Set<GuiWidget.ActionRequest> requests) {
      requests.add(GuiWidget.ActionRequest.GUI_INIT);
      requests.add(GuiWidget.ActionRequest.DRAW_FOREGROUND);
      requests.add(GuiWidget.ActionRequest.TOOLTIP);
      requests.add(GuiWidget.ActionRequest.MOUSE_INPUT);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void init(IC2Screen gui) {
      this.wrenchStack = new ItemStack(IC2Items.WRENCH);
      int x = gui.getGuiLeft();
      int y = gui.getGuiTop();
      gui.addRenderableWidget(0, new ExtendedButton(x + 7, y + 65, 144, 20, Component.translatable("ic2.Transformer.gui.switch.mode1"), T -> this.setMode(0)));
      gui.addRenderableWidget(1, new ExtendedButton(x + 7, y + 85, 144, 20, Component.translatable("ic2.Transformer.gui.switch.mode2"), T -> this.setMode(1)));
      gui.addRenderableWidget(2, new ExtendedButton(x + 7, y + 105, 144, 20, Component.translatable("ic2.Transformer.gui.switch.mode3"), T -> this.setMode(2)));
   }

   @OnlyIn(Dist.CLIENT)
   public void setMode(int mode) {
      this.tile.mode = mode;
      this.tile.sendToServer(mode, 0);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public boolean onMouseClick(int mouseX, int mouseY, int mouseButton) {
      if (mouseButton == 0 && mouseX >= 150 && mouseX <= 167 && mouseY >= 32 && mouseY <= 49) {
         Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         this.tile.sendToServer(this.tile.mode, 0);
         return true;
      }
      return false;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void addTooltips(PoseStack matrix, int mouseX, int mouseY, Consumer<Component> tooltips) {
      if (mouseX >= 150 && mouseX <= 167 && mouseY >= 32 && mouseY <= 49) {
         tooltips.accept(Component.translatable("ic2.Transformer.gui.refresh"));
      }
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void drawForeground(PoseStack matrix, int mouseX, int mouseY) {
      String unit = " " + Component.translatable("ic2.generic.text.EUt").getString();
      this.gui.drawString(matrix, Component.translatable("ic2.Transformer.gui.Output"), 6, 30, 4210752);
      this.gui.drawString(matrix, Component.literal(this.tile.outputFlow + unit), 52, 30, 2157374);
      this.gui.drawString(matrix, Component.translatable("ic2.Transformer.gui.Input"), 6, 43, 4210752);
      this.gui.drawString(matrix, Component.literal(this.tile.inputFlow + unit), 52, 45, 2157374);

      this.gui.drawCenterString(matrix, Component.literal("⟳"), 158, 36, 2157374);

      if (this.wrenchStack == null) {
         this.wrenchStack = new ItemStack(IC2Items.WRENCH);
      }
      int iconY = switch (this.tile.mode) {
         case 1 -> 85;
         case 2 -> 105;
         default -> 65;
      };
      this.gui.drawItemStack(matrix, 150.0F, (float)iconY, this.wrenchStack);
   }
}
