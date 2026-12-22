package com.mojang.minecraft;

/**
 * Not part of the original jar, which only starts from MinecraftApplet.
 * Starts the game in a normal window so that "gradle run" works.
 */
public class Launcher {
   public static void main(String[] args) {
      new Thread(new Minecraft(null, 854, 480, false)).start();
   }
}
