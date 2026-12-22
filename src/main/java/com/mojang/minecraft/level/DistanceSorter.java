package com.mojang.minecraft.level;

import com.mojang.minecraft.Player;
import java.util.Comparator;

public final class DistanceSorter implements Comparator<Chunk> {
   private Player player;

   public DistanceSorter(Player var1) {
      this.player = var1;
   }

   @Override
   public final int compare(Chunk var1, Chunk var2) {
      return var1.distanceToSqr(this.player) < var2.distanceToSqr(this.player) ? -1 : 1;
   }
}
