package goetyrelics;

/** Two banks of 32 pixel-art frames on an 8 by 8 sheet. No custom shader state. */
final class AstralMaterial {
 private AstralMaterial() {}
 static int frame(double ticks,boolean casting,boolean sprinting) {
  int phase=(int)Math.floor(ticks*.625)&31;
  return casting?32+phase:sprinting?(phase*2)&31:phase;
 }
}
