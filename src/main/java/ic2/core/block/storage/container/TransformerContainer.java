package ic2.core.block.storage.container;

import ic2.core.block.base.tiles.impls.BaseTransformerTileEntity;
import ic2.core.block.storage.components.TransformerComponent;
import ic2.core.inventory.container.ContainerComponent;
import ic2.core.inventory.gui.IC2Screen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class TransformerContainer extends ContainerComponent<BaseTransformerTileEntity> {
   public static final ResourceLocation TEXTURE = new ResourceLocation("ic2", "textures/gui_sprites/blocks/storage/gui_transformer.png");

   public TransformerContainer(BaseTransformerTileEntity key, Player player, int id) {
      super(key, player, id);
      this.addPlayerInventoryWithOffset(player.getInventory(), 0, 53);
      this.addComponent(new TransformerComponent(key));
   }

   @Override
   public void onGuiLoaded(IC2Screen screen) {
      screen.setMaxSize(176, 219);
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
