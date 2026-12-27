package com.jeremykenedy.jellyfishdrift;

import java.util.Random;

final class JellyfishDetail {
  static final String[][] SCHEMA = {
    {"bell_size", "Bell size", "natural", "small", "natural", "large"},
    {"tentacles", "Tentacle length", "natural", "short", "natural", "long"},
    {"current", "Ocean current", "gentle", "still", "gentle", "flowing"},
    {"palette", "Color", "species", "species", "pearl", "amber", "violet", "ice"},
    {"translucency", "Bell translucency", "natural", "subtle", "natural", "luminous"},
    {"particles", "Marine snow", "light", "off", "light", "dense"},
    {"pulse", "Bell contraction", "natural", "gentle", "natural", "strong"},
    {"camera", "Camera", "drift", "fixed", "drift"},
    {"frame_rate", "Frame rate", "30", "24", "30", "60"}
  };
  final float size, length, current, translucency, pulse;
  final int palette, particles, frameRate, camera;

  JellyfishDetail(String[] values, boolean randomize, Random random) {
    int[] selected = new int[SCHEMA.length];
    for (int i = 0; i < selected.length; i++) {
      String[] row = SCHEMA[i];
      String value = values[i];
      int at = 0;
      for (int n = 3; n < row.length; n++) if (row[n].equals(row[2])) at = n - 3;
      if (randomize || "random".equals(value)) at = random.nextInt(row.length - 3);
      else for (int n = 3; n < row.length; n++) if (row[n].equals(value)) at = n - 3;
      selected[i] = at;
    }
    size = new float[] {.7f, 1f, 1.35f}[selected[0]];
    length = new float[] {.7f, 1.15f, 1.65f}[selected[1]];
    current = new float[] {0, .25f, .65f}[selected[2]];
    palette = selected[3];
    translucency = new float[] {.3f, .58f, .85f}[selected[4]];
    particles = new int[] {0, 35, 90}[selected[5]];
    pulse = new float[] {.6f, 1, 1.5f}[selected[6]];
    camera = selected[7];
    frameRate = new int[] {24, 30, 60}[selected[8]];
  }

  static boolean supported(String key, String value) {
    for (String[] row : SCHEMA)
      if (row[0].equals(key)) {
        if ("random".equals(value)) return true;
        for (int i = 3; i < row.length; i++) if (row[i].equals(value)) return true;
      }
    return false;
  }
}
