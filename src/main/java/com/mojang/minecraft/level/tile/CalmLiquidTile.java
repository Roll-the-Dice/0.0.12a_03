package com.mojang.minecraft.level.tile;

import com.mojang.minecraft.level.Level;
import java.util.Random;

public final class CalmLiquidTile extends LiquidTile {
   protected CalmLiquidTile(int var1, int var2) {
      super(var1, var2);
      this.flowId = var1 - 1;
      this.stillId = var1;
      this.setTicking(false);
   }

   @Override
   public final void tick(Level var1, int var2, int var3, int var4, Random var5) {
   }

   @Override
   public final void neighborChanged(Level var1, int var2, int var3, int var4, int var5) {
      boolean var6 = false;
      if (var1.getTile(var2 - 1, var3, var4) == 0) {
         var6 = true;
      }

      if (var1.getTile(var2 + 1, var3, var4) == 0) {
         var6 = true;
      }

      if (var1.getTile(var2, var3, var4 - 1) == 0) {
         var6 = true;
      }

      if (var1.getTile(var2, var3, var4 + 1) == 0) {
         var6 = true;
      }

      if (var1.getTile(var2, var3 - 1, var4) == 0) {
         var6 = true;
      }

      if (var6) {
         var1.setTileNoUpdate(var2, var3, var4, this.flowId);
      }

      if (this.liquidType == 1 && var5 == Tile.lava.id) {
         var1.setTileNoUpdate(var2, var3, var4, Tile.rock.id);
      }

      if (this.liquidType == 2 && var5 == Tile.water.id) {
         var1.setTileNoUpdate(var2, var3, var4, Tile.rock.id);
      }
   }
}
