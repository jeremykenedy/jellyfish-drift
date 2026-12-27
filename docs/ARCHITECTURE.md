# Architecture

Jellyfish Drift uses Android GLSurfaceView and OpenGL ES 2.0 to draw continuously animated geometry. A parametric umbrella mesh contracts with each animal's swimming cycle. Sixteen separate tentacle tubes and four folded oral arms respond to individual phase offsets and ocean current. The scene draws translucent surfaces in depth order against a moving underwater light field.

The DreamService and preview activity share the renderer. Their lifecycle starts drawing while visible and stops scheduled frames when paused. Time comes from elapsed uptime, so motion continues at the intended speed when individual frames are dropped. Frame rate can be selected independently of movement speed.

Preferences remain local to each installation. The exported provider validates supported values and exposes a schema containing the original choices and added controls. Random settings resolve once per scene activation. The optional clock follows device time formatting and remains independent of randomization.

The app requests no network permission and uses no third party runtime dependencies. Geometry and option resolution have host tests. Android rendering, actual frame rate, settings persistence and lifecycle require native verification.
