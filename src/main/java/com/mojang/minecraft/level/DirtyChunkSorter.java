package com.mojang.minecraft.level;

import com.mojang.minecraft.Player;
import java.util.Comparator;

public final class DirtyChunkSorter implements Comparator<Chunk> {
   private Player player;

   public DirtyChunkSorter(Player var1) {
      this.player = var1;
   }

   @Override
   public final int compare(Chunk var1, Chunk var2) {
      boolean var3 = var1.visible;
      boolean var4 = var2.visible;
      if (var3 && !var4) {
         return -1;
      } else if (var4 && !var3) {
         return 1;
      } else {
         return var1.distanceToSqr(this.player) < var2.distanceToSqr(this.player) ? -1 : 1;
      }
   }
}
