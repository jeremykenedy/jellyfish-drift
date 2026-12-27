package com.jeremykenedy.jellyfishdrift;

import java.util.ArrayList;

final class JellyGeometry {
  final float[] vertices;

  JellyGeometry() {
    ArrayList<Float> points = new ArrayList<>();
    sheet(points, 36, 18, 0, 0);
    for (int i = 0; i < 16; i++) sheet(points, 6, 30, 1, i);
    for (int i = 0; i < 4; i++) sheet(points, 4, 30, 2, i);
    vertices = new float[points.size()];
    for (int i = 0; i < vertices.length; i++) vertices[i] = points.get(i);
  }

  private static void sheet(ArrayList<Float> points, int columns, int rows, int mode, int number) {
    for (int y = 0; y < rows; y++)
      for (int x = 0; x < columns; x++) {
        vertex(points, x / (float) columns, y / (float) rows, mode, number);
        vertex(points, (x + 1f) / columns, y / (float) rows, mode, number);
        vertex(points, (x + 1f) / columns, (y + 1f) / rows, mode, number);
        vertex(points, x / (float) columns, y / (float) rows, mode, number);
        vertex(points, (x + 1f) / columns, (y + 1f) / rows, mode, number);
        vertex(points, x / (float) columns, (y + 1f) / rows, mode, number);
      }
  }

  private static void vertex(ArrayList<Float> out, float u, float v, int mode, int index) {
    out.add(u);
    out.add(v);
    out.add((float) mode);
    out.add((float) index);
  }

  static float contraction(float time, float phase, float strength) {
    return 1 - strength * .12f * (float) Math.pow(.5 + .5 * Math.sin(time * 1.7 + phase), 3);
  }

  static float rise(float time, float phase, float speed) {
    return time * speed * .07f + .025f * (float) Math.sin(time * 1.7 + phase);
  }
}
