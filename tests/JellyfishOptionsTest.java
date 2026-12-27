package com.jeremykenedy.jellyfishdrift;

import java.util.Random;

public final class JellyfishOptionsTest {
  public static void main(String[] args) {
    verifyDensitySettings();
    verifyMotionAndSpeciesSettings();
    verifyExplicitAndRandomSelections();
    verifySettingsProviderValues();
    verifyOptionalClock();
    float[] vertices = new JellyGeometry().vertices;
    check(vertices.length > 5000 && vertices.length % 12 == 0, "closed triangle mesh");
    for (float value : vertices) check(Float.isFinite(value), "finite mesh coordinates");
    check(
        JellyGeometry.contraction(0, 1, 1) != JellyGeometry.contraction(1, 1, 1),
        "bell contracts over time");
    check(JellyGeometry.rise(100, 1, 1) > JellyGeometry.rise(0, 1, 1), "jellyfish travel upwards");
    String[] extras = new String[JellyfishDetail.SCHEMA.length];
    for (int row = 0; row < extras.length; row++) {
      String[] schema = JellyfishDetail.SCHEMA[row];
      extras[row] = schema[2];
      for (int option = 3; option < schema.length; option++)
        check(SettingsValues.isSupported(schema[0], schema[option]), "accepted extra choice");
      check(!SettingsValues.isSupported(schema[0], "invalid"), "bad extra choice rejected");
    }
    for (int row = 0; row < extras.length; row++) {
      String[] schema = JellyfishDetail.SCHEMA[row];
      check(SettingsValues.isSupported(schema[0], "random"), "random extra choice");
      for (int option = 3; option < schema.length; option++) {
        extras[row] = schema[option];
        check(
            new JellyfishDetail(extras, false, new Random(1)).frameRate > 0,
            "explicit detail choice");
      }
      extras[row] = "invalid";
      check(new JellyfishDetail(extras, false, new Random(1)).frameRate > 0, "detail fallback");
      extras[row] = "random";
      check(new JellyfishDetail(extras, false, new Random(1)).frameRate > 0, "per choice random");
      extras[row] = schema[2];
    }
    check(new JellyfishDetail(extras, true, new Random(1)).frameRate > 0, "random all details");
    JellyfishDetail detail = new JellyfishDetail(extras, false, new Random(1));
    check(detail.frameRate == 30 && detail.length > 1 && detail.particles == 35, "detail defaults");
    System.out.println("Jellyfish settings tests passed.");
  }

  private static void verifyDensitySettings() {
    check(JellyfishOptions.countFor("few") == 3, "few density");
    check(JellyfishOptions.countFor("handful") == 7, "default density");
    check(JellyfishOptions.countFor("unknown") == 7, "safe density fallback");
    check(JellyfishOptions.countFor("many") == 11, "many density");
    check(JellyfishOptions.countFor("ton") == 17, "ton density");
    check(JellyfishOptions.countFor("schools") == 25, "schools density");
  }

  private static void verifyMotionAndSpeciesSettings() {
    check(JellyfishOptions.speedFor("slow") == 0.55f, "slow motion");
    check(JellyfishOptions.speedFor("normal") == 1f, "normal motion");
    check(JellyfishOptions.speedFor("unknown") == 1f, "safe motion fallback");
    check(JellyfishOptions.speedFor("fast") == 1.65f, "fast motion");
    check(JellyfishOptions.speciesFor("moon") == 0, "moon jelly");
    check(JellyfishOptions.speciesFor("sea_nettle") == 1, "sea nettle");
    check(JellyfishOptions.speciesFor("purple_stripe") == 2, "purple stripe");
    check(JellyfishOptions.speciesFor("unknown") == 0, "safe species fallback");
  }

  private static void verifyExplicitAndRandomSelections() {
    JellyfishOptions invalid =
        JellyfishOptions.resolve(
            "invalid", "invalid", "invalid", "invalid", "invalid", false, new Random(1));
    check(
        !invalid.lightBackground
            && invalid.count == 3
            && invalid.speed == 0.55f
            && invalid.species == 0
            && !invalid.shimmer,
        "invalid stored choices fall back to the original first supported values");
    JellyfishOptions explicit =
        JellyfishOptions.resolve("light", "few", "fast", "sea_nettle", "on", false, new Random(1));
    check(
        explicit.lightBackground
            && explicit.count == 3
            && explicit.speed == 1.65f
            && explicit.species == 1
            && explicit.shimmer,
        "explicit options");
    JellyfishOptions perSetting =
        JellyfishOptions.resolve(
            "random", "random", "random", "random", "random", false, new Random(27));
    check(perSetting.count >= 3 && perSetting.count <= 25, "random count bounds");
    check(perSetting.speed >= 0.55f && perSetting.speed <= 1.65f, "random speed bounds");
    check(perSetting.species >= 0 && perSetting.species <= 2, "random species bounds");
    JellyfishOptions all =
        JellyfishOptions.resolve("dark", "few", "slow", "moon", "off", true, new Random(5));
    check(
        all.count >= 3
            && all.count <= 25
            && all.speed >= 0.55f
            && all.speed <= 1.65f
            && all.species >= 0
            && all.species <= 2,
        "randomize all options");
    check(
        !JellyfishOptions.resolve("dark", "few", "slow", "moon", "off", false, new Random(3))
            .shimmer,
        "explicit shimmer off");
    check(
        JellyfishOptions.resolve(
                "light", "many", "fast", "purple_stripe", "on", false, new Random(3))
            .lightBackground,
        "later explicit options resolve");
    for (int index = 0; index < 5; index++) {
      JellyfishOptions option =
          JellyfishOptions.resolve(
              "dark", "handful", "normal", "moon", "off", false, new FixedRandom(index));
      check(option.count >= 3 && option.count <= 25, "random density option range");
    }
  }

  private static void verifySettingsProviderValues() {
    check(!SettingsValues.isSupported(null, "dark"), "null key rejected");
    check(!SettingsValues.isSupported("background", null), "null value rejected");
    check(SettingsValues.isSupported("background", "light"), "light background accepted");
    check(SettingsValues.isSupported("background", "dark"), "dark background accepted");
    check(SettingsValues.isSupported("background", "random"), "random background accepted");
    check(!SettingsValues.isSupported("background", "blue"), "invalid background rejected");
    check(SettingsValues.isSupported("density", "few"), "few density accepted");
    check(SettingsValues.isSupported("density", "handful"), "handful density accepted");
    check(SettingsValues.isSupported("density", "many"), "many density accepted");
    check(SettingsValues.isSupported("density", "ton"), "ton density accepted");
    check(SettingsValues.isSupported("density", "schools"), "density accepted");
    check(SettingsValues.isSupported("density", "random"), "random density accepted");
    check(!SettingsValues.isSupported("density", "huge"), "invalid density rejected");
    check(SettingsValues.isSupported("motion", "slow"), "slow motion accepted");
    check(SettingsValues.isSupported("motion", "normal"), "normal motion accepted");
    check(SettingsValues.isSupported("motion", "fast"), "motion accepted");
    check(SettingsValues.isSupported("motion", "random"), "random motion accepted");
    check(!SettingsValues.isSupported("motion", "instant"), "invalid motion rejected");
    check(SettingsValues.isSupported("species", "moon"), "moon jelly accepted");
    check(SettingsValues.isSupported("species", "sea_nettle"), "sea nettle accepted");
    check(SettingsValues.isSupported("species", "purple_stripe"), "purple stripe accepted");
    check(SettingsValues.isSupported("species", "random"), "random species accepted");
    check(!SettingsValues.isSupported("species", "shark"), "invalid species rejected");
    check(SettingsValues.isSupported("light_rays", "off"), "rays off accepted");
    check(SettingsValues.isSupported("light_rays", "on"), "rays accepted");
    check(SettingsValues.isSupported("light_rays", "random"), "random rays accepted");
    check(!SettingsValues.isSupported("light_rays", "yes"), "invalid rays rejected");
    check(SettingsValues.isSupported("randomize_all", "true"), "randomize all accepted");
    check(SettingsValues.isSupported("randomize_all", "false"), "randomize toggle accepted");
    check(!SettingsValues.isSupported("unknown", "value"), "unknown key rejected");
  }

  private static void verifyOptionalClock() {
    check(SettingsValues.isSupported("show_clock", "true"), "clock opt-in accepted");
    check(SettingsValues.isSupported("show_clock", "false"), "clock opt-out accepted");
    check(!SettingsValues.isSupported("show_clock", "on"), "ambiguous clock value rejected");
  }

  private static void check(boolean result, String message) {
    if (!result) throw new AssertionError(message);
  }

  private static final class FixedRandom extends Random {
    private final int value;

    FixedRandom(int value) {
      this.value = value;
    }

    @Override
    public int nextInt(int bound) {
      return Math.min(value, bound - 1);
    }
  }
}
