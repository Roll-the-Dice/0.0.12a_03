package com.mojang.minecraft;

import com.mojang.minecraft.level.Level;
import org.lwjgl.input.Keyboard;

public final class Player extends Entity {
   public Player(Level var1) {
      super(var1);
      this.heightOffset = 1.62F;
   }

   @Override
   public final void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      float var1 = 0.0F;
      float var2 = 0.0F;
      boolean var3 = this.isInWater();
      boolean var4 = this.isInLava();
      if (Keyboard.isKeyDown(19)) {
         this.resetPos();
      }

      if (Keyboard.isKeyDown(200) || Keyboard.isKeyDown(17)) {
         var2 = 0.0F - 1.0F;
      }

      if (Keyboard.isKeyDown(208) || Keyboard.isKeyDown(31)) {
         var2++;
      }

      if (Keyboard.isKeyDown(203) || Keyboard.isKeyDown(30)) {
         var1 = 0.0F - 1.0F;
      }

      if (Keyboard.isKeyDown(205) || Keyboard.isKeyDown(32)) {
         var1++;
      }

      if (Keyboard.isKeyDown(57) || Keyboard.isKeyDown(219)) {
         if (var3) {
            this.yd += 0.06F;
         } else if (var4) {
            this.yd += 0.04F;
         } else if (this.onGround) {
            this.yd = 0.5F;
         }
      }

      if (var3) {
         this.moveRelative(var1, var2, 0.02F);
         this.move(this.xd, this.yd, this.zd);
         this.xd *= 0.7F;
         this.yd *= 0.7F;
         this.zd *= 0.7F;
         this.yd = (float)(this.yd - 0.02);
      } else if (var4) {
         this.moveRelative(var1, var2, 0.02F);
         this.move(this.xd, this.yd, this.zd);
         this.xd *= 0.5F;
         this.yd *= 0.5F;
         this.zd *= 0.5F;
         this.yd = (float)(this.yd - 0.02);
      } else {
         this.moveRelative(var1, var2, this.onGround ? 0.1F : 0.02F);
         this.move(this.xd, this.yd, this.zd);
         this.xd *= 0.91F;
         this.yd *= 0.98F;
         this.zd *= 0.91F;
         this.yd = (float)(this.yd - 0.08);
         if (this.onGround) {
            this.xd *= 0.6F;
            this.zd *= 0.6F;
         }
      }
   }
}
