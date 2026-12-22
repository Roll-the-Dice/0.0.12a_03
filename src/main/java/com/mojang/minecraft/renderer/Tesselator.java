package com.mojang.minecraft.renderer;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class Tesselator {
   private FloatBuffer buffer = BufferUtils.createFloatBuffer(524288);
   private float[] array = new float[524288];
   private int vertices = 0;
   private float u;
   private float v;
   private float r;
   private float g;
   private float b;
   private boolean hasColor = false;
   private boolean hasTexture = false;
   private int len = 3;
   private int p = 0;
   private boolean noColor = false;
   public static Tesselator instance = new Tesselator();

   private Tesselator() {
   }

   public final void flush() {
      if (this.vertices > 0) {
         ((Buffer)this.buffer).clear();
         this.buffer.put(this.array, 0, this.p);
         ((Buffer)this.buffer).flip();
         if (this.hasTexture && this.hasColor) {
            GL11.glInterleavedArrays(10794, 0, this.buffer);
         } else if (this.hasTexture) {
            GL11.glInterleavedArrays(10791, 0, this.buffer);
         } else if (this.hasColor) {
            GL11.glInterleavedArrays(10788, 0, this.buffer);
         } else {
            GL11.glInterleavedArrays(10785, 0, this.buffer);
         }

         GL11.glEnableClientState(32884);
         if (this.hasTexture) {
            GL11.glEnableClientState(32888);
         }

         if (this.hasColor) {
            GL11.glEnableClientState(32886);
         }

         GL11.glDrawArrays(7, 0, this.vertices);
         GL11.glDisableClientState(32884);
         if (this.hasTexture) {
            GL11.glDisableClientState(32888);
         }

         if (this.hasColor) {
            GL11.glDisableClientState(32886);
         }
      }

      this.clear();
   }

   private void clear() {
      this.vertices = 0;
      ((Buffer)this.buffer).clear();
      this.p = 0;
   }

   public final void init() {
      this.clear();
      this.hasColor = false;
      this.hasTexture = false;
      this.noColor = false;
   }

   public final void color(int var1, int var2, int var3) {
      this.color((byte)var1, (byte)var2, (byte)var3);
   }

   public final void color(byte var1, byte var2, byte var3) {
      if (!this.noColor) {
         if (!this.hasColor) {
            this.len += 3;
         }

         this.hasColor = true;
         this.r = (var1 & 255) / 255.0F;
         this.g = (var2 & 255) / 255.0F;
         this.b = (var3 & 255) / 255.0F;
      }
   }

   public final void vertexUV(float var1, float var2, float var3, float var4, float var5) {
      if (!this.hasTexture) {
         this.len += 2;
      }

      this.hasTexture = true;
      this.u = var4;
      this.v = var5;
      this.vertex(var1, var2, var3);
   }

   public final void vertex(float var1, float var2, float var3) {
      if (this.hasTexture) {
         this.array[this.p++] = this.u;
         this.array[this.p++] = this.v;
      }

      if (this.hasColor) {
         this.array[this.p++] = this.r;
         this.array[this.p++] = this.g;
         this.array[this.p++] = this.b;
      }

      this.array[this.p++] = var1;
      this.array[this.p++] = var2;
      this.array[this.p++] = var3;
      this.vertices++;
      if (this.vertices % 4 == 0 && this.p >= 524288 - (this.len << 2)) {
         this.flush();
      }
   }

   public final void color(int var1) {
      int var2 = var1 >> 16 & 0xFF;
      int var3 = var1 >> 8 & 0xFF;
      var1 &= 255;
      this.color(var2, var3, var1);
   }

   public final void disableColor() {
      this.noColor = true;
   }
}
