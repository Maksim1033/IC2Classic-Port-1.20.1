package ic2.core.item.inv.container;

import ic2.core.inventory.container.ItemContainer;
import ic2.core.inventory.gui.IC2Screen;
import ic2.core.item.inv.components.EUReaderComponent;
import ic2.core.item.inv.inventory.EUReaderInventory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EUReaderContainer extends ItemContainer<EUReaderInventory> {
   public static final ResourceLocation TEXTURE = new ResourceLocation("ic2", "textures/gui_sprites/items/gui_tool_meter.png");

   public EUReaderContainer(EUReaderInventory key, Player player, int id, int windowID) {
      super(key, player, id, windowID);
      this.addPlayerInventoryWithOffset(player.getInventory(), 0, 51);
      this.addComponent(new EUReaderComponent(key));
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void onGuiLoaded(IC2Screen screen) {
      screen.setMaxSize(176, 217);
   }

   @Override
   public ResourceLocation getTexture() {
      return TEXTURE;
   }

   @Override
   public int getInventorySize() {
      return 0;
   }
}
