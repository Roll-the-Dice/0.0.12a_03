package com.mojang.minecraft;

import java.awt.Canvas;

final class AppletCanvas extends Canvas {
   private final MinecraftApplet applet;

   AppletCanvas(MinecraftApplet var1) {
      super();
      this.applet = var1;
   }

   @Override
   public final void addNotify() {
      super.addNotify();
      MinecraftApplet var1;
      if ((var1 = this.applet).gameThread == null) {
         var1.gameThread = new Thread(var1.minecraft);
         var1.gameThread.start();
      }
   }

   @Override
   public final void removeNotify() {
      this.applet.stopGameThread();
      super.removeNotify();
   }
}
