package com.mojang.minecraft.particle;

import com.mojang.minecraft.Entity;
import com.mojang.minecraft.level.Level;

public final class Particle extends Entity {
   private float velX;
   private float velY;
   private float velZ;
   public int tex;
   float uo;
   float vo;
   private int age = 0;
   private int lifetime = 0;
   float size;

   public Particle(Level var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8) {
      super(var1);
      this.tex = var8;
      this.setSize(0.2F, 0.2F);
      this.heightOffset = this.bbHeight / 2.0F;
      this.setPos(var2, var3, var4);
      this.velX = var5 + (float)(Math.random() * 2.0 - 1.0) * 0.4F;
      this.velY = var6 + (float)(Math.random() * 2.0 - 1.0) * 0.4F;
      this.velZ = var7 + (float)(Math.random() * 2.0 - 1.0) * 0.4F;
      float var9 = (float)(Math.random() + Math.random() + 1.0) * 0.15F;
      var2 = (float)Math.sqrt(this.velX * this.velX + this.velY * this.velY + this.velZ * this.velZ);
      this.velX = this.velX / var2 * var9 * 0.4F;
      this.velY = this.velY / var2 * var9 * 0.4F + 0.1F;
      this.velZ = this.velZ / var2 * var9 * 0.4F;
      this.uo = (float)Math.random() * 3.0F;
      this.vo = (float)Math.random() * 3.0F;
      this.size = (float)(Math.random() * 0.5 + 0.5);
      this.lifetime = (int)(4.0 / (Math.random() * 0.9 + 0.1));
      this.age = 0;
   }

   @Override
   public final void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         super.removed = true;
      }

      this.velY = (float)(this.velY - 0.04);
      this.move(this.velX, this.velY, this.velZ);
      this.velX *= 0.98F;
      this.velY *= 0.98F;
      this.velZ *= 0.98F;
      if (this.onGround) {
         this.velX *= 0.7F;
         this.velZ *= 0.7F;
      }
   }
}
