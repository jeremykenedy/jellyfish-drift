package com.jeremykenedy.jellyfishdrift;

import android.content.Context;
import android.content.SharedPreferences;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class JellyfishSceneView extends GLSurfaceView implements GLSurfaceView.Renderer {
  private final JellyfishOptions options;
  private final JellyfishDetail detail;
  private final FloatBuffer geometry, quad;
  private final int vertices;
  private final float[] projection = new float[16],
      view = new float[16],
      viewProjection = new float[16],
      model = new float[16];
  private int jelly, ocean;
  private static final float[][] COLORS = {
    {.63f, .90f, 1f},
    {1f, .54f, .24f},
    {.82f, .50f, 1f},
    {.9f, .95f, 1f},
    {1f, .64f, .28f},
    {.7f, .44f, 1f},
    {.3f, .82f, 1f}
  };

  private float aspect = 1.77778f;
  private volatile boolean running;
  private long started, next;
  private final Runnable frame =
      new Runnable() {
        @Override
        public void run() {
          if (!running) return;
          requestRender();
          long now = SystemClock.uptimeMillis();
          next = Math.max(next, now) + 1000 / detail.frameRate;
          postDelayed(this, Math.max(1, next - now));
        }
      };

  JellyfishSceneView(Context context) {
    super(context);
    SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
    boolean randomize = prefs.getBoolean("randomize_all", false);
    Random random = new Random();
    options =
        JellyfishOptions.resolve(
            prefs.getString("background", "dark"),
            prefs.getString("density", "handful"),
            prefs.getString("motion", "normal"),
            prefs.getString("species", "moon"),
            prefs.getString("light_rays", "off"),
            randomize,
            random);
    String[] values = new String[JellyfishDetail.SCHEMA.length];
    for (int i = 0; i < values.length; i++)
      values[i] = prefs.getString(JellyfishDetail.SCHEMA[i][0], JellyfishDetail.SCHEMA[i][2]);
    detail = new JellyfishDetail(values, randomize, random);
    float[] points = new JellyGeometry().vertices;
    vertices = points.length / 4;
    geometry = buffer(points);
    quad = buffer(new float[] {-1, -1, 1, -1, -1, 1, 1, 1});
    setEGLContextClientVersion(2);
    setPreserveEGLContextOnPause(true);
    setRenderer(this);
    setRenderMode(RENDERMODE_WHEN_DIRTY);
  }

  void start() {
    if (running) return;
    running = true;
    started = SystemClock.uptimeMillis();
    next = started;
    onResume();
    post(frame);
  }

  void stop() {
    if (!running) return;
    running = false;
    removeCallbacks(frame);
    onPause();
  }

  private static FloatBuffer buffer(float[] points) {
    FloatBuffer result =
        ByteBuffer.allocateDirect(points.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    result.put(points).position(0);
    return result;
  }

  private String asset(String name) {
    try (java.io.InputStream in = getContext().getAssets().open(name)) {
      java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
      byte[] bytes = new byte[4096];
      int n;
      while ((n = in.read(bytes)) != -1) out.write(bytes, 0, n);
      return out.toString("UTF-8");
    } catch (java.io.IOException failed) {
      throw new IllegalStateException(name, failed);
    }
  }

  private static int shader(int kind, String source) {
    int result = GLES20.glCreateShader(kind);
    GLES20.glShaderSource(result, source);
    GLES20.glCompileShader(result);
    int[] ok = new int[1];
    GLES20.glGetShaderiv(result, GLES20.GL_COMPILE_STATUS, ok, 0);
    if (ok[0] == 0) throw new IllegalStateException(GLES20.glGetShaderInfoLog(result));
    return result;
  }

  private static int program(String vertex, String fragment) {
    int v = shader(GLES20.GL_VERTEX_SHADER, vertex),
        f = shader(GLES20.GL_FRAGMENT_SHADER, fragment),
        p = GLES20.glCreateProgram();
    GLES20.glAttachShader(p, v);
    GLES20.glAttachShader(p, f);
    GLES20.glLinkProgram(p);
    int[] ok = new int[1];
    GLES20.glGetProgramiv(p, GLES20.GL_LINK_STATUS, ok, 0);
    if (ok[0] == 0) throw new IllegalStateException(GLES20.glGetProgramInfoLog(p));
    GLES20.glDeleteShader(v);
    GLES20.glDeleteShader(f);
    return p;
  }

  @Override
  public void onSurfaceCreated(GL10 gl, EGLConfig config) {
    jelly = program(asset("jelly.vert"), asset("jelly.frag"));
    ocean =
        program(
            "attribute vec2 position;varying vec2 uv;void"
                + " main(){uv=position*.5+.5;gl_Position=vec4(position,0.,1.);}",
            asset("ocean.frag"));
  }

  @Override
  public void onSurfaceChanged(GL10 gl, int w, int h) {
    GLES20.glViewport(0, 0, w, h);
    aspect = w / (float) Math.max(h, 1);
    Matrix.perspectiveM(projection, 0, 44, aspect, .1f, 80);
  }

  private static void uniform(int p, String key, float value) {
    GLES20.glUniform1f(GLES20.glGetUniformLocation(p, key), value);
  }

  private void background(float time) {
    GLES20.glDisable(GLES20.GL_BLEND);
    GLES20.glUseProgram(ocean);
    uniform(ocean, "time", time);
    uniform(ocean, "aspect", aspect);
    uniform(ocean, "brightness", options.lightBackground ? 2.7f : 1f);
    uniform(ocean, "water", options.lightBackground ? 1 : 2);
    uniform(ocean, "rays", options.shimmer ? .7f : 0);
    uniform(ocean, "particles", detail.particles);
    uniform(ocean, "shade", .2f);
    int location = GLES20.glGetAttribLocation(ocean, "position");
    quad.position(0);
    GLES20.glEnableVertexAttribArray(location);
    GLES20.glVertexAttribPointer(location, 2, GLES20.GL_FLOAT, false, 0, quad);
    GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
    GLES20.glDisableVertexAttribArray(location);
  }

  @Override
  public void onDrawFrame(GL10 gl) {
    GLES20.glClearColor(0, 0, .02f, 1);
    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
    if (!running) return;
    float time = (SystemClock.uptimeMillis() - started) / 1000f * options.speed;
    background(time);
    float drift = detail.camera == 0 ? 0 : (float) Math.sin(time * .035) * .25f;
    Matrix.setLookAtM(view, 0, drift, 0, 13, 0, 0, -2, 0, 1, 0);
    Matrix.multiplyMM(viewProjection, 0, projection, 0, view, 0);
    GLES20.glUseProgram(jelly);
    GLES20.glEnable(GLES20.GL_BLEND);
    GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
    GLES20.glDisable(GLES20.GL_DEPTH_TEST);
    GLES20.glUniformMatrix4fv(
        GLES20.glGetUniformLocation(jelly, "viewProjection"), 1, false, viewProjection, 0);
    uniform(jelly, "time", time);
    uniform(jelly, "species", options.species);
    uniform(jelly, "length", detail.length);
    uniform(jelly, "current", detail.current);
    uniform(jelly, "pulse", detail.pulse);
    uniform(jelly, "opacity", detail.translucency);
    float[] color = detail.palette == 0 ? COLORS[options.species] : COLORS[detail.palette + 2];
    GLES20.glUniform3f(GLES20.glGetUniformLocation(jelly, "color"), color[0], color[1], color[2]);
    int attr = GLES20.glGetAttribLocation(jelly, "data");
    geometry.position(0);
    GLES20.glEnableVertexAttribArray(attr);
    GLES20.glVertexAttribPointer(attr, 4, GLES20.GL_FLOAT, false, 16, geometry);
    for (int i = options.count - 1; i >= 0; i--) {
      float phase = i * 2.399963f;
      float x =
          (float) Math.sin(phase + 1.7f) * 6.1f
              + (float) Math.sin(time * .105 + phase) * (.2f + detail.current);
      float rise = JellyGeometry.rise(time, phase, .72f + .055f * (i % 5));
      float y = (float) Math.sin(rise * .35f + phase) * 4.8f;
      float z = -(i % 5) * 1.15f;
      float scale = detail.size * (options.count <= 7 ? 1.16f : .75f) * (i % 4 == 0 ? 1.22f : .87f);
      Matrix.setIdentityM(model, 0);
      Matrix.translateM(model, 0, x, y, z);
      Matrix.rotateM(model, 0, (float) Math.sin(time * .14 + phase) * 9, 0, 0, 1);
      Matrix.rotateM(model, 0, time * 1.6f + phase * 32, 0, 1, 0);
      Matrix.scaleM(model, 0, scale, scale, scale);
      GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(jelly, "model"), 1, false, model, 0);
      uniform(jelly, "phase", phase);
      GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertices);
    }
    GLES20.glDisableVertexAttribArray(attr);
  }
}
