package ic2.core.item.inv.components;

import com.mojang.blaze3d.vertex.PoseStack;
import ic2.core.IC2;
import ic2.core.inventory.gui.components.GuiWidget;
import ic2.core.item.inv.inventory.EUReaderInventory;
import ic2.core.item.tool.EUReaderTool;
import ic2.core.networking.buffers.data.NBTBuffer;
import ic2.core.utils.helpers.Formatters;
import ic2.core.utils.math.geometry.Box2i;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EUReaderComponent extends GuiWidget {
   EUReaderInventory inventory;

   public EUReaderComponent(EUReaderInventory inventory) {
      super(Box2i.EMPTY_BOX);
      this.inventory = inventory;
   }

   @Override
   protected void addRequests(Set<GuiWidget.ActionRequest> requests) {
      requests.add(GuiWidget.ActionRequest.DRAW_FOREGROUND);
      requests.add(GuiWidget.ActionRequest.DRAW_BACKGROUND);
      requests.add(GuiWidget.ActionRequest.TOOLTIP);
      requests.add(GuiWidget.ActionRequest.MOUSE_INPUT);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public boolean onMouseClick(int mouseX, int mouseY, int mouseButton) {
      if (mouseButton != 0) {
         return false;
      }
      if (mouseX >= 112 && mouseX < 132 && mouseY >= 55 && mouseY < 75) {
         this.playClickSound();
         this.sendMode(0);
         return true;
      }
      if (mouseX >= 132 && mouseX < 152 && mouseY >= 55 && mouseY < 75) {
         this.playClickSound();
         this.sendMode(1);
         return true;
      }
      if (mouseX >= 112 && mouseX < 132 && mouseY >= 75 && mouseY < 95) {
         this.playClickSound();
         this.sendMode(2);
         return true;
      }
      if (mouseX >= 132 && mouseX < 152 && mouseY >= 75 && mouseY < 95) {
         this.playClickSound();
         this.sendMode(3);
         return true;
      }
      if (mouseX >= 26 && mouseX <= 83 && mouseY >= 111 && mouseY <= 123) {
         this.playClickSound();
         this.sendReset();
         return true;
      }
      return false;
   }

   @OnlyIn(Dist.CLIENT)
   private void playClickSound() {
      Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void addTooltips(PoseStack matrix, int mouseX, int mouseY, Consumer<Component> tooltips) {
      if (mouseX >= 112 && mouseX < 132 && mouseY >= 55 && mouseY < 75) {
         tooltips.accept(Component.translatable("ic2.itemToolMEter.mode.switch").append("\n").append(Component.translatable("ic2.itemToolMEter.mode.EnergyIn")));
      } else if (mouseX >= 132 && mouseX < 152 && mouseY >= 55 && mouseY < 75) {
         tooltips.accept(Component.translatable("ic2.itemToolMEter.mode.switch").append("\n").append(Component.translatable("ic2.itemToolMEter.mode.EnergyOut")));
      } else if (mouseX >= 112 && mouseX < 132 && mouseY >= 75 && mouseY < 95) {
         tooltips.accept(Component.translatable("ic2.itemToolMEter.mode.switch").append("\n").append(Component.translatable("ic2.itemToolMEter.mode.EnergyGain")));
      } else if (mouseX >= 132 && mouseX < 152 && mouseY >= 75 && mouseY < 95) {
         tooltips.accept(Component.translatable("ic2.itemToolMEter.mode.switch").append("\n").append(Component.translatable("ic2.itemToolMEter.mode.Voltage")));
      } else if (mouseX >= 26 && mouseX <= 83 && mouseY >= 111 && mouseY <= 123) {
         tooltips.accept(Component.translatable("ic2.itemToolMEter.mode.reset"));
      }
   }

   @OnlyIn(Dist.CLIENT)
   public void sendMode(int mode) {
      this.inventory.setMode(mode);
      Player player = this.gui.getMinecraft().player;
      if (player != null) {
         ItemStack stack = this.inventory.getInventoryStack();
         if (stack == null || stack.isEmpty()) {
            stack = player.getMainHandItem().getItem() instanceof EUReaderTool ? player.getMainHandItem() : player.getOffhandItem();
         }
         CompoundTag cmd = new CompoundTag();
         cmd.putInt("mode", mode);
         IC2.NETWORKING.get(false).sendClientItemBuffer(stack, "EU_CMD", new NBTBuffer("cmd", cmd));
      }
   }

   @OnlyIn(Dist.CLIENT)
   public void sendReset() {
      this.inventory.reset();
      Player player = this.gui.getMinecraft().player;
      if (player != null) {
         ItemStack stack = this.inventory.getInventoryStack();
         if (stack == null || stack.isEmpty()) {
            stack = player.getMainHandItem().getItem() instanceof EUReaderTool ? player.getMainHandItem() : player.getOffhandItem();
         }
         CompoundTag cmd = new CompoundTag();
         cmd.putBoolean("reset", true);
         IC2.NETWORKING.get(false).sendClientItemBuffer(stack, "EU_CMD", new NBTBuffer("cmd", cmd));
      }
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void drawBackground(PoseStack matrix, int mouseX, int mouseY, float partialTicks) {
      int srcY = switch (this.inventory.mode) {
         case 1 -> 40;
         case 2 -> 120;
         case 3 -> 80;
         default -> 0;
      };
      this.gui.drawTextureRegion(matrix, (float)(this.gui.getGuiLeft() + 112), (float)(this.gui.getGuiTop() + 55), 176.0F, (float)srcY, 40.0F, 40.0F);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void drawForeground(PoseStack matrix, int mouseX, int mouseY) {
      String unit = this.inventory.mode == 3 ? " V" : " EU/t";
      this.gui.drawString(matrix, Component.translatable("ic2.itemToolMEter.avg"), 15, 41, 2157374);
      this.gui.drawString(matrix, Component.literal(Formatters.EU_READER_FORMAT.format(this.inventory.resultAvg) + unit), 15, 51, 2157374);

      this.gui.drawString(matrix, Component.translatable("ic2.itemToolMEter.max/min"), 15, 64, 2157374);
      this.gui.drawString(matrix, Component.literal(Formatters.EU_READER_FORMAT.format(this.inventory.resultMax) + unit), 15, 74, 2157374);
      this.gui.drawString(matrix, Component.literal(Formatters.EU_READER_FORMAT.format(this.inventory.resultMin) + unit), 15, 84, 2157374);

      this.gui.drawString(matrix, Component.translatable("ic2.itemToolMEter.cycle", this.inventory.resultCount / 20), 15, 100, 2157374);
      this.gui.drawString(matrix, Component.translatable("ic2.itemToolMEter.mode.reset"), 39, 114, 2157374);

      this.gui.drawString(matrix, Component.translatable("ic2.itemToolMEter.mode"), 115, 43, 2157374);
      String modeKey = switch (this.inventory.mode) {
         case 1 -> "ic2.itemToolMEter.mode.EnergyOut";
         case 2 -> "ic2.itemToolMEter.mode.EnergyGain";
         case 3 -> "ic2.itemToolMEter.mode.Voltage";
         default -> "ic2.itemToolMEter.mode.EnergyIn";
      };
      this.gui.drawString(matrix, Component.translatable(modeKey), 105, 100, 2157374);
   }
}
