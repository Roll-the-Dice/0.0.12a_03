package com.mojang.minecraft.level;

import java.util.Random;

public final class LevelGen {
   int width;
   int depth;
   int height;
   Random random = new Random();

   public LevelGen(int var1, int var2, int var3) {
      this.width = var1;
      this.depth = var2;
      this.height = var3;
   }
}
