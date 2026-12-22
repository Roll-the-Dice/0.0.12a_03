package com.mojang.minecraft.level.tile;

import com.mojang.minecraft.level.Level;
import com.mojang.minecraft.phys.AABB;
import com.mojang.minecraft.renderer.Tesselator;
import java.util.Random;

public class LiquidTile extends Tile {
   protected int liquidType;
   protected int stillId;
   protected int flowId;
   private int spreadSpeed = 1;

   protected LiquidTile(int var1, int var2) {
      super(var1);
      this.liquidType = var2;
      this.tex = 14;
      if (var2 == 2) {
         this.tex = 30;
      }

      if (var2 == 1) {
         this.spreadSpeed = 8;
      }

      if (var2 == 2) {
         this.spreadSpeed = 2;
      }

      this.flowId = var1;
      this.stillId = var1 + 1;
      float var3 = 0.1F;
      this.setShape(0.0F, 0.0F - var3, 0.0F, 1.0F, 1.0F - var3, 1.0F);
      this.setTicking(true);
   }

   @Override
   public void tick(Level var1, int var2, int var3, int var4, Random var5) {
      this.updateFlow(var1, var2, var3, var4, 0);
   }

   private boolean updateFlow(Level var1, int var2, int var3, int var4, int var5) {
      boolean var6 = false;

      while (var1.getTile(var2, --var3, var4) == 0) {
         boolean var7;
         if (var7 = var1.setTile(var2, var3, var4, this.flowId)) {
            var6 = true;
         }

         if (!var7 || this.liquidType == 2) {
            break;
         }
      }

      var3++;
      if (this.liquidType == 1 || !var6) {
         var6 = var6
            | this.spread(var1, var2 - 1, var3, var4, var5)
            | this.spread(var1, var2 + 1, var3, var4, var5)
            | this.spread(var1, var2, var3, var4 - 1, var5)
            | this.spread(var1, var2, var3, var4 + 1, var5);
      }

      if (!var6) {
         var1.setTileNoUpdate(var2, var3, var4, this.stillId);
      }

      return var6;
   }

   private boolean spread(Level var1, int var2, int var3, int var4, int var5) {
      boolean var6 = false;
      if (var1.getTile(var2, var3, var4) == 0 && var1.setTile(var2, var3, var4, this.flowId) && var5 < this.spreadSpeed) {
         var6 = false | this.updateFlow(var1, var2, var3, var4, var5 + 1);
      }

      return var6;
   }

   @Override
   protected final boolean shouldRenderFace(Level var1, int var2, int var3, int var4, int var5) {
      if (var5 != 2) {
         return false;
      } else {
         return (var5 = var1.getTile(var2, var3, var4)) != this.flowId && var5 != this.stillId ? super.shouldRenderFace(var1, var2, var3, var4, -1) : false;
      }
   }

   @Override
   public final void renderFace(Tesselator var1, int var2, int var3, int var4, int var5) {
      super.renderFace(var1, var2, var3, var4, var5);
      super.renderBackFace(var1, var2, var3, var4, var5);
   }

   @Override
   public final boolean mayPick() {
      return false;
   }

   @Override
   public final AABB getAABB(int var1, int var2, int var3) {
      return null;
   }

   @Override
   public final boolean blocksLight() {
      return true;
   }

   @Override
   public final boolean isSolid() {
      return false;
   }

   @Override
   public final int getLiquidType() {
      return this.liquidType;
   }

   @Override
   public void neighborChanged(Level var1, int var2, int var3, int var4, int var5) {
      if (this.liquidType == 1 && var5 == Tile.lava.id) {
         var1.setTileNoUpdate(var2, var3, var4, Tile.rock.id);
      }

      if (this.liquidType == 2 && var5 == Tile.water.id) {
         var1.setTileNoUpdate(var2, var3, var4, Tile.rock.id);
      }
   }
}
