package com.mojang.minecraft;

import com.mojang.minecraft.character.Zombie;
import com.mojang.minecraft.gui.Font;
import com.mojang.minecraft.level.Chunk;
import com.mojang.minecraft.level.DirtyChunkSorter;
import com.mojang.minecraft.level.Level;
import com.mojang.minecraft.level.LevelRenderer;
import com.mojang.minecraft.level.tile.Tile;
import com.mojang.minecraft.particle.Particle;
import com.mojang.minecraft.particle.ParticleEngine;
import com.mojang.minecraft.phys.AABB;
import com.mojang.minecraft.renderer.Frustum;
import com.mojang.minecraft.renderer.Tesselator;
import com.mojang.minecraft.renderer.Textures;
import java.awt.Canvas;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Collections;
import javax.swing.JOptionPane;
import org.lwjgl.BufferUtils;
import org.lwjgl.LWJGLException;
import org.lwjgl.input.Cursor;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

public final class Minecraft implements Runnable {
   private boolean fullscreen = false;
   public int width;
   public int height;
   private FloatBuffer fogColor0 = BufferUtils.createFloatBuffer(4);
   private FloatBuffer fogColor1 = BufferUtils.createFloatBuffer(4);
   private Timer timer = new Timer(20.0F);
   private Level level;
   private LevelRenderer levelRenderer;
   private Player player;
   private int paintTexture = 1;
   private ParticleEngine particleEngine;
   private ArrayList entities = new ArrayList();
   private Canvas parent;
   public boolean appletMode = false;
   public volatile boolean pause = false;
   private Cursor emptyCursor;
   private int yMouseAxis = 1;
   private Textures textures;
   private Font font;
   private int editMode = 0;
   volatile boolean running = false;
   private String fpsString = "";
   private boolean mouseGrabbed = false;
   private IntBuffer viewportBuffer = BufferUtils.createIntBuffer(16);
   private IntBuffer selectBuffer = BufferUtils.createIntBuffer(2000);
   private HitResult hitResult = null;
   private FloatBuffer lb = BufferUtils.createFloatBuffer(16);

   public Minecraft(Canvas var1, int var2, int var3, boolean var4) {
      this.parent = var1;
      this.width = 640;
      this.height = 480;
      this.fullscreen = false;
      this.textures = new Textures();
   }

   private static void checkGlError(String var0) {
      int var1;
      if ((var1 = GL11.glGetError()) != 0) {
         String var2 = GLU.gluErrorString(var1);
         System.out.println("########## GL ERROR ##########");
         System.out.println("@ " + var0);
         System.out.println(var1 + ": " + var2);
         System.exit(0);
      }
   }

   public final void destroy() {
      try {
         this.level.save();
      } catch (Exception var1) {
      }

      Mouse.destroy();
      Keyboard.destroy();
      Display.destroy();
   }

   @Override
   public final void run() {
      this.running = true;

      try {
         Minecraft var4 = this;
         float var8 = 0.5F;
         float var9 = 0.8F;
         this.fogColor0.put(new float[]{var8, var9, 1.0F, 1.0F});
         ((Buffer)this.fogColor0).flip();
         this.fogColor1.put(new float[]{14 / 255.0F, 11 / 255.0F, 10 / 255.0F, 1.0F});
         ((Buffer)this.fogColor1).flip();
         if (this.parent != null) {
            Display.setParent(this.parent);
         } else if (this.fullscreen) {
            Display.setFullscreen(true);
            this.width = Display.getDisplayMode().getWidth();
            this.height = Display.getDisplayMode().getHeight();
         } else {
            Display.setDisplayMode(new DisplayMode(this.width, this.height));
         }

         Display.setTitle("Minecraft 0.0.12a_03");

         try {
            Display.create();
         } catch (LWJGLException var19) {
            var19.printStackTrace();

            try {
               Thread.sleep(1000L);
            } catch (InterruptedException var18) {
            }

            Display.create();
         }

         Keyboard.create();
         Mouse.create();
         checkGlError("Pre startup");
         GL11.glEnable(3553);
         GL11.glShadeModel(7425);
         GL11.glClearColor(var8, var9, 1.0F, 0.0F);
         GL11.glClearDepth(1.0);
         GL11.glEnable(2929);
         GL11.glDepthFunc(515);
         GL11.glEnable(3008);
         GL11.glAlphaFunc(516, 0.0F);
         GL11.glCullFace(1029);
         GL11.glMatrixMode(5889);
         GL11.glLoadIdentity();
         GL11.glMatrixMode(5888);
         checkGlError("Startup");
         this.font = new Font("/default.gif", this.textures);
         IntBuffer var1;
         (var1 = BufferUtils.createIntBuffer(256)).clear().limit(256);
         GL11.glViewport(0, 0, this.width, this.height);
         this.level = new Level(this, 256, 256, 64);
         this.levelRenderer = new LevelRenderer(this.level, this.textures);
         this.player = new Player(this.level);
         this.particleEngine = new ParticleEngine(this.level, this.textures);

         for (int var2 = 0; var2 < 10; var2++) {
            Zombie var3;
            (var3 = new Zombie(var4.level, var4.textures, 128.0F, 0.0F, 128.0F)).resetPos();
            var4.entities.add(var3);
         }

         if (var4.appletMode) {
            try {
               var4.emptyCursor = new Cursor(16, 16, 0, 0, 1, var1, null);
            } catch (LWJGLException var17) {
               var17.printStackTrace();
            }
         } else {
            var4.grabMouse();
         }

         checkGlError("Post startup");
      } catch (Exception var22) {
         var22.printStackTrace();
         JOptionPane.showMessageDialog(null, var22.toString(), "Failed to start Minecraft", 0);
         return;
      }

      long var23 = System.currentTimeMillis();
      int var24 = 0;

      try {
         while (this.running) {
            if (this.pause) {
               Thread.sleep(100L);
            } else {
               if (this.parent == null && Display.isCloseRequested()) {
                  this.running = false;
               }

               Timer var25 = this.timer;
               long var7;
               long var27 = (var7 = System.nanoTime()) - var25.lastTime;
               var25.lastTime = var7;
               if (var27 < 0L) {
                  var27 = 0L;
               }

               if (var27 > 1000000000L) {
                  var27 = 1000000000L;
               }

               var25.passedTime = var25.passedTime + (float)var27 * var25.timeScale * var25.ticksPerSecond / 1.0E9F;
               var25.ticks = (int)var25.passedTime;
               if (var25.ticks > 100) {
                  var25.ticks = 100;
               }

               var25.passedTime = var25.passedTime - var25.ticks;
               var25.a = var25.passedTime;

               for (int var26 = 0; var26 < this.timer.ticks; var26++) {
                  this.tick();
               }

               checkGlError("Pre render");
               this.render(this.timer.a);
               checkGlError("Post render");
               var24++;

               while (System.currentTimeMillis() >= var23 + 1000L) {
                  this.fpsString = var24 + " fps, " + Chunk.updates + " chunk updates";
                  Chunk.updates = 0;
                  var23 += 1000L;
                  var24 = 0;
               }
            }
         }

         return;
      } catch (Exception var20) {
         var20.printStackTrace();
      } finally {
         this.destroy();
      }
   }

   private void grabMouse() {
      if (!this.mouseGrabbed) {
         this.mouseGrabbed = true;
         if (this.appletMode) {
            try {
               Mouse.setNativeCursor(this.emptyCursor);
               Mouse.setCursorPosition(this.width / 2, this.height / 2);
            } catch (LWJGLException var1) {
               var1.printStackTrace();
            }
         } else {
            Mouse.setGrabbed(true);
         }
      }
   }

   private void releaseMouse() {
      if (this.mouseGrabbed) {
         this.mouseGrabbed = false;
         if (this.appletMode) {
            try {
               Mouse.setNativeCursor(null);
            } catch (LWJGLException var1) {
               var1.printStackTrace();
            }
         } else {
            Mouse.setGrabbed(false);
         }
      }
   }

   private void tick() {
      while (Mouse.next()) {
         if (!this.mouseGrabbed && Mouse.getEventButtonState()) {
            this.grabMouse();
         } else {
            if (Mouse.getEventButton() == 0 && Mouse.getEventButtonState()) {
               if (this.editMode == 0) {
                  if (this.hitResult != null) {
                     Tile var2 = Tile.tiles[this.level.getTile(this.hitResult.x, this.hitResult.y, this.hitResult.z)];
                     boolean var3 = this.level.setTile(this.hitResult.x, this.hitResult.y, this.hitResult.z, 0);
                     if (var2 != null && var3) {
                        var2.destroy(this.level, this.hitResult.x, this.hitResult.y, this.hitResult.z, this.particleEngine);
                     }
                  }
               } else {
                  label146:
                  if (this.hitResult != null) {
                     int var12 = this.hitResult.x;
                     int var15 = this.hitResult.y;
                     int var4 = this.hitResult.z;
                     if (this.hitResult.face == 0) {
                        var15--;
                     }

                     if (this.hitResult.face == 1) {
                        var15++;
                     }

                     if (this.hitResult.face == 2) {
                        var4--;
                     }

                     if (this.hitResult.face == 3) {
                        var4++;
                     }

                     if (this.hitResult.face == 4) {
                        var12--;
                     }

                     if (this.hitResult.face == 5) {
                        var12++;
                     }

                     AABB var5;
                     if ((var5 = Tile.tiles[this.paintTexture].getAABB(var12, var15, var4)) != null) {
                        AABB var7 = var5;
                        Minecraft var6 = this;
                        boolean var10000;
                        if (this.player.bb.intersects(var5)) {
                           var10000 = false;
                        } else {
                           int var19 = 0;

                           while (true) {
                              if (var19 >= var6.entities.size()) {
                                 var10000 = true;
                                 break;
                              }

                              if (((Entity)var6.entities.get(var19)).bb.intersects(var7)) {
                                 var10000 = false;
                                 break;
                              }

                              var19++;
                           }
                        }

                        if (!var10000) {
                           break label146;
                        }
                     }

                     this.level.setTile(var12, var15, var4, this.paintTexture);
                  }
               }
            }

            if (Mouse.getEventButton() == 1 && Mouse.getEventButtonState()) {
               this.editMode = (this.editMode + 1) % 2;
            }
         }
      }

      while (Keyboard.next()) {
         if (Keyboard.getEventKeyState()) {
            if (Keyboard.getEventKey() == 1 && (this.appletMode || !this.fullscreen)) {
               this.releaseMouse();
            }

            if (Keyboard.getEventKey() == 28) {
               this.level.save();
            }

            if (Keyboard.getEventKey() == 2) {
               this.paintTexture = 1;
            }

            if (Keyboard.getEventKey() == 3) {
               this.paintTexture = 3;
            }

            if (Keyboard.getEventKey() == 4) {
               this.paintTexture = 4;
            }

            if (Keyboard.getEventKey() == 5) {
               this.paintTexture = 5;
            }

            if (Keyboard.getEventKey() == 7) {
               this.paintTexture = 6;
            }

            if (Keyboard.getEventKey() == 21) {
               this.yMouseAxis = -this.yMouseAxis;
            }

            if (Keyboard.getEventKey() == 34) {
               this.entities.add(new Zombie(this.level, this.textures, this.player.x, this.player.y, this.player.z));
            }

            if (Keyboard.getEventKey() == 49) {
               this.level.generateMap();
               this.player.resetPos();
               boolean var1 = false;

               while (0 < this.entities.size()) {
                  this.entities.remove(0);
               }
            }

            if (Keyboard.getEventKey() == 33) {
               LevelRenderer var8 = this.levelRenderer;
               this.levelRenderer.drawDistance = (var8.drawDistance + 1) % 4;
            }
         }
      }

      Level var9 = this.level;
      this.level.unprocessed = this.level.unprocessed + var9.width * var9.depth * var9.height;
      int var13 = var9.unprocessed / 200;
      var9.unprocessed -= var13 * 200;

      for (int var16 = 0; var16 < var13; var16++) {
         var9.randValue = var9.randValue * 1664525 + 1013904223;
         int var18 = var9.randValue >> 16 & var9.width - 1;
         var9.randValue = var9.randValue * 1664525 + 1013904223;
         int var20 = var9.randValue >> 16 & var9.height - 1;
         var9.randValue = var9.randValue * 1664525 + 1013904223;
         int var21 = var9.randValue >> 16 & var9.depth - 1;
         byte var22 = var9.blocks[(var20 * var9.depth + var21) * var9.width + var18];
         if (Tile.shouldTick[var22]) {
            Tile.tiles[var22].tick(var9, var18, var20, var21, var9.random);
         }
      }

      ParticleEngine var10 = this.particleEngine;

      for (int var14 = 0; var14 < var10.particles.size(); var14++) {
         Particle var17;
         (var17 = (Particle)var10.particles.get(var14)).tick();
         if (var17.removed) {
            var10.particles.remove(var14--);
         }
      }

      for (int var11 = 0; var11 < this.entities.size(); var11++) {
         ((Entity)this.entities.get(var11)).tick();
         if (((Entity)this.entities.get(var11)).removed) {
            this.entities.remove(var11--);
         }
      }

      this.player.tick();
   }

   private void moveCameraToPlayer(float var1) {
      GL11.glTranslatef(0.0F, 0.0F, -0.3F);
      GL11.glRotatef(this.player.xRot, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(this.player.yRot, 0.0F, 1.0F, 0.0F);
      float var2 = this.player.xo + (this.player.x - this.player.xo) * var1;
      float var3 = this.player.yo + (this.player.y - this.player.yo) * var1;
      float var4 = this.player.zo + (this.player.z - this.player.zo) * var1;
      GL11.glTranslatef(-var2, -var3, -var4);
   }

   private void render(float var1) {
      if (!Display.isActive()) {
         this.releaseMouse();
      }

      GL11.glViewport(0, 0, this.width, this.height);
      if (this.mouseGrabbed) {
         float var2 = 0.0F;
         float var3 = 0.0F;
         var2 = Mouse.getDX();
         var3 = Mouse.getDY();
         if (this.appletMode) {
            Display.processMessages();
            Mouse.poll();
            var2 = Mouse.getX() - this.width / 2;
            var3 = Mouse.getY() - this.height / 2;
            Mouse.setCursorPosition(this.width / 2, this.height / 2);
         }

         float var5 = var3 * this.yMouseAxis;
         Player var21 = this.player;
         this.player.yRot = (float)(this.player.yRot + var2 * 0.15);
         var21.xRot = (float)(var21.xRot - var5 * 0.15);
         if (var21.xRot < -90.0F) {
            var21.xRot = -90.0F;
         }

         if (var21.xRot > 90.0F) {
            var21.xRot = 90.0F;
         }
      }

      checkGlError("Set viewport");
      Minecraft var22 = this;
      ((Buffer)this.selectBuffer).clear();
      GL11.glSelectBuffer(this.selectBuffer);
      GL11.glRenderMode(7170);
      int var10002 = this.width / 2;
      int var10 = this.height / 2;
      int var9 = var10002;
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      ((Buffer)this.viewportBuffer).clear();
      GL11.glGetInteger(2978, this.viewportBuffer);
      ((Buffer)this.viewportBuffer).flip();
      ((Buffer)this.viewportBuffer).limit(16);
      GLU.gluPickMatrix(var9, var10, 5.0F, 5.0F, this.viewportBuffer);
      GLU.gluPerspective(70.0F, (float)this.width / this.height, 0.05F, 1000.0F);
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      this.moveCameraToPlayer(var1);
      LevelRenderer var10000 = this.levelRenderer;
      Player var10001 = this.player;
      Frustum var57 = Frustum.getInstance();
      Player var4 = var10001;
      LevelRenderer var17 = var10000;
      Tesselator var61 = Tesselator.instance;
      float var11 = 3.0F;
      AABB var35 = var4.bb;
      float var65 = var4.bb.x0 - var11;
      float var12 = var35.y0 - var11;
      float var13 = var35.z0 - var11;
      float var43 = var35.x1 + var11;
      float var48 = var35.y1 + var11;
      float var36 = var35.z1 + var11;
      AABB var68;
      int var37 = (int)(var68 = new AABB(var65, var12, var13, var43, var48, var36)).x0;
      int var44 = (int)(var68.x1 + 1.0F);
      int var49 = (int)var68.y0;
      int var53 = (int)(var68.y1 + 1.0F);
      int var66 = (int)var68.z0;
      int var69 = (int)(var68.z1 + 1.0F);
      GL11.glInitNames();
      GL11.glPushName(0);
      GL11.glPushName(0);

      for (int var38 = var37; var38 < var44; var38++) {
         GL11.glLoadName(var38);
         GL11.glPushName(0);

         for (int var71 = var49; var71 < var53; var71++) {
            GL11.glLoadName(var71);
            GL11.glPushName(0);

            for (int var14 = var66; var14 < var69; var14++) {
               Tile var15;
               if ((var15 = Tile.tiles[var17.level.getTile(var38, var71, var14)]) != null
                  && var15.mayPick()
                  && var57.isVisible(Tile.getTileAABB(var38, var71, var14))) {
                  GL11.glLoadName(var14);
                  GL11.glPushName(0);

                  for (int var72 = 0; var72 < 6; var72++) {
                     GL11.glLoadName(var72);
                     var61.init();
                     Tile.renderFaceNoTexture(var4, var61, var38, var71, var14, var72);
                     var61.flush();
                  }

                  GL11.glPopName();
               }
            }

            GL11.glPopName();
         }

         GL11.glPopName();
      }

      GL11.glPopName();
      GL11.glPopName();
      int var39 = GL11.glRenderMode(7168);
      ((Buffer)this.selectBuffer).flip();
      ((Buffer)this.selectBuffer).limit(this.selectBuffer.capacity());
      int[] var45 = new int[10];
      HitResult var50 = null;

      for (int var54 = 0; var54 < var39; var54++) {
         var9 = var22.selectBuffer.get();
         var22.selectBuffer.get();
         var22.selectBuffer.get();

         for (int var62 = 0; var62 < var9; var62++) {
            var45[var62] = var22.selectBuffer.get();
         }

         var22.hitResult = new HitResult(var45[0], var45[1], var45[2], var45[3], var45[4]);
         if (var50 != null) {
            var10 = var22.editMode;
            var4 = var22.player;
            HitResult var18 = var22.hitResult;
            var11 = var22.hitResult.distanceTo(var4, var10);
            var12 = var50.distanceTo(var4, var10);
            if (!(var11 < var12)) {
               continue;
            }
         }

         var50 = var22.hitResult;
      }

      var22.hitResult = var50;
      checkGlError("Picked");
      GL11.glClear(16640);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GLU.gluPerspective(70.0F, (float)this.width / this.height, 0.05F, 1000.0F);
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      this.moveCameraToPlayer(var1);
      checkGlError("Set up camera");
      GL11.glEnable(2884);
      Frustum var19 = Frustum.getInstance();
      Frustum var30 = var19;
      LevelRenderer var23 = this.levelRenderer;

      for (int var40 = 0; var40 < var23.chunks.length; var40++) {
         var23.chunks[var40].visible = var30.isVisible(var23.chunks[var40].aabb);
      }

      var4 = this.player;
      LevelRenderer var24 = this.levelRenderer;
      LevelRenderer var51 = this.levelRenderer;
      ArrayList var55 = null;

      for (int var59 = 0; var59 < var51.chunks.length; var59++) {
         Chunk var64;
         if ((var64 = var51.chunks[var59]).isDirty()) {
            if (var55 == null) {
               var55 = new ArrayList();
            }

            var55.add(var64);
         }
      }

      ArrayList var41 = var55;
      if (var55 != null) {
         Collections.sort(var55, new DirtyChunkSorter(var4));

         for (int var46 = 0; var46 < 4 && var46 < var41.size(); var46++) {
            ((Chunk)var41.get(var46)).rebuildAll();
         }
      }

      checkGlError("Update chunks");
      this.setupFog(0);
      GL11.glEnable(2912);
      this.levelRenderer.render(this.player, 0);
      checkGlError("Rendered level");

      for (int var25 = 0; var25 < this.entities.size(); var25++) {
         Entity var32;
         if ((var32 = (Entity)this.entities.get(var25)).isLit() && var19.isVisible(var32.bb)) {
            ((Entity)this.entities.get(var25)).render(var1);
         }
      }

      checkGlError("Rendered entities");
      this.particleEngine.render(this.player, var1, 0);
      checkGlError("Rendered particles");
      this.setupFog(1);
      this.levelRenderer.render(this.player, 1);

      for (int var26 = 0; var26 < this.entities.size(); var26++) {
         Entity var33;
         if (!(var33 = (Entity)this.entities.get(var26)).isLit() && var19.isVisible(var33.bb)) {
            ((Entity)this.entities.get(var26)).render(var1);
         }
      }

      this.particleEngine.render(this.player, var1, 1);
      LevelRenderer var27 = this.levelRenderer;
      GL11.glCallList(this.levelRenderer.surroundLists);
      GL11.glBlendFunc(770, 771);
      this.setupFog(0);
      LevelRenderer var28 = this.levelRenderer;
      GL11.glCallList(this.levelRenderer.surroundLists + 1);
      GL11.glEnable(3042);
      GL11.glDepthMask(false);
      this.levelRenderer.render(this.player, 2);
      GL11.glDepthMask(true);
      GL11.glDisable(3042);
      GL11.glDisable(2896);
      GL11.glDisable(3553);
      GL11.glDisable(2912);
      checkGlError("Rendered rest");
      if (this.hitResult != null) {
         GL11.glDisable(3008);
         this.levelRenderer.renderHit(this.player, this.hitResult, this.editMode, this.paintTexture);
         GL11.glEnable(3008);
      }

      checkGlError("Rendered hit");
      int var34 = this.width * 240 / this.height;
      int var42 = this.height * 240 / this.height;
      GL11.glClear(256);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glOrtho(0.0, var34, var42, 0.0, 100.0, 300.0);
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      GL11.glTranslatef(0.0F, 0.0F, -200.0F);
      checkGlError("GUI: Init");
      GL11.glPushMatrix();
      GL11.glTranslatef(var34 - 16, 16.0F, 0.0F);
      Tesselator var47 = Tesselator.instance;
      GL11.glScalef(16.0F, 16.0F, 16.0F);
      GL11.glRotatef(30.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-1.5F, 0.5F, -0.5F);
      GL11.glScalef(-1.0F, -1.0F, 1.0F);
      int var52 = this.textures.loadTexture("/terrain.png", 9728);
      GL11.glBindTexture(3553, var52);
      GL11.glEnable(3553);
      var47.init();
      Tile.tiles[this.paintTexture].render(var47, this.level, 0, -2, 0, 0);
      var47.flush();
      GL11.glDisable(3553);
      GL11.glPopMatrix();
      checkGlError("GUI: Draw selected");
      this.font.drawShadow("0.0.12a_03", 2, 2, 16777215);
      this.font.drawShadow(this.fpsString, 2, 12, 16777215);
      checkGlError("GUI: Draw text");
      var53 = var34 / 2;
      var9 = var42 / 2;
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      var47.init();
      var47.vertex(var53 + 1, var9 - 4, 0.0F);
      var47.vertex(var53, var9 - 4, 0.0F);
      var47.vertex(var53, var9 + 5, 0.0F);
      var47.vertex(var53 + 1, var9 + 5, 0.0F);
      var47.vertex(var53 + 5, var9, 0.0F);
      var47.vertex(var53 - 4, var9, 0.0F);
      var47.vertex(var53 - 4, var9 + 1, 0.0F);
      var47.vertex(var53 + 5, var9 + 1, 0.0F);
      var47.flush();
      checkGlError("GUI: Draw crosshair");
      checkGlError("Rendered gui");
      Display.update();
   }

   private void setupFog(int var1) {
      Tile var2;
      if ((var2 = Tile.tiles[this.level.getTile((int)this.player.x, (int)this.player.y, (int)this.player.z)]) != null && var2.getLiquidType() == 1) {
         GL11.glFogi(2917, 2048);
         GL11.glFogf(2914, 0.1F);
         GL11.glFog(2918, this.getBuffer(0.02F, 0.02F, 0.2F, 1.0F));
         GL11.glLightModel(2899, this.getBuffer(0.3F, 0.3F, 0.5F, 1.0F));
      } else if (var2 != null && var2.getLiquidType() == 2) {
         GL11.glFogi(2917, 2048);
         GL11.glFogf(2914, 0.2F);
         GL11.glFog(2918, this.getBuffer(0.5F, 0.3F, 0.0F, 1.0F));
         GL11.glLightModel(2899, this.getBuffer(0.4F, 0.3F, 0.3F, 1.0F));
      } else if (var1 == 0) {
         GL11.glFogi(2917, 2048);
         GL11.glFogf(2914, 0.001F);
         GL11.glFog(2918, this.fogColor0);
         GL11.glLightModel(2899, this.getBuffer(1.0F, 1.0F, 1.0F, 1.0F));
      } else if (var1 == 1) {
         GL11.glFogi(2917, 2048);
         GL11.glFogf(2914, 0.01F);
         GL11.glFog(2918, this.fogColor1);
         float var3 = 0.6F;
         GL11.glLightModel(2899, this.getBuffer(var3, var3, var3, 1.0F));
      }

      GL11.glEnable(2903);
      GL11.glColorMaterial(1028, 4608);
      GL11.glEnable(2896);
   }

   private FloatBuffer getBuffer(float var1, float var2, float var3, float var4) {
      ((Buffer)this.lb).clear();
      this.lb.put(var1).put(var2).put(var3).put(1.0F);
      ((Buffer)this.lb).flip();
      return this.lb;
   }

   public final void drawLoadingScreen(String var1, String var2) {
      int var3 = this.width * 240 / this.height;
      int var4 = this.height * 240 / this.height;
      GL11.glClear(16640);
      Tesselator var5 = Tesselator.instance;
      GL11.glEnable(3553);
      int var6 = this.textures.loadTexture("/dirt.png", 9728);
      GL11.glBindTexture(3553, var6);
      var5.init();
      var5.color(8421504);
      float var8 = 32.0F;
      var5.vertexUV(0.0F, var4, 0.0F, 0.0F, var4 / var8);
      var5.vertexUV(var3, var4, 0.0F, var3 / var8, var4 / var8);
      var5.vertexUV(var3, 0.0F, 0.0F, var3 / var8, 0.0F);
      var5.vertexUV(0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
      var5.flush();
      GL11.glEnable(3553);
      this.font.drawShadow(var1, (var3 - this.font.width(var1)) / 2, var4 / 2 - 4 - 8, 16777215);
      this.font.drawShadow(var2, (var3 - this.font.width(var2)) / 2, var4 / 2 - 4 + 4, 16777215);
      Display.update();

      try {
         Thread.sleep(200L);
      } catch (Exception var7) {
      }
   }
}
