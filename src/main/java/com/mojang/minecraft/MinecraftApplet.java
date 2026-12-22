package com.mojang.minecraft;

import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Canvas;

public class MinecraftApplet extends Applet {
   private Canvas canvas;
   Minecraft minecraft;
   Thread gameThread = null;

   @Override
   public void init() {
      this.canvas = new AppletCanvas(this);
      this.minecraft = new Minecraft(this.canvas, 640, 480, false);
      this.minecraft.appletMode = true;
      this.setLayout(new BorderLayout());
      this.add(this.canvas, "Center");
      this.canvas.setFocusable(true);
      this.validate();
   }

   @Override
   public void start() {
      this.minecraft.pause = false;
   }

   @Override
   public void stop() {
      this.minecraft.pause = true;
   }

   @Override
   public void destroy() {
      this.stopGameThread();
   }

   public final void stopGameThread() {
      if (this.gameThread != null) {
         Minecraft var1 = this.minecraft;
         this.minecraft.running = false;

         try {
            this.gameThread.join(5000L);
         } catch (InterruptedException var3) {
            try {
               this.minecraft.destroy();
            } catch (Exception var2) {
               var2.printStackTrace();
            }
         }

         this.gameThread = null;
      }
   }
}
