package gh.asanteman.launcher.logic

/**
 * How much motion to run. A system animator scale of 0 ("remove animations")
 * wins over the in-app intensity and snaps every transition.
 */
data class AnimPolicy(
    val scale: Float,
    val particles: Int,
    val blur: Boolean,
    val tiltGain: Float,
) {
    val off: Boolean get() = scale <= 0.001f

    companion object {
        fun resolve(intensity: AnimIntensity, systemScale: Float): AnimPolicy {
            if (systemScale <= 0f || intensity == AnimIntensity.OFF) {
                return AnimPolicy(scale = 0f, particles = 0, blur = false, tiltGain = 0f)
            }
            return when (intensity) {
                AnimIntensity.FULL -> AnimPolicy(
                    scale = systemScale.coerceIn(0.05f, 1f),
                    particles = 36,
                    blur = systemScale >= 0.85f,
                    tiltGain = 1f,
                )
                AnimIntensity.REDUCED -> AnimPolicy(
                    scale = (systemScale * 0.4f).coerceIn(0.05f, 0.45f),
                    particles = 10,
                    blur = false,
                    tiltGain = 0.35f,
                )
                AnimIntensity.OFF -> AnimPolicy(0f, 0, false, 0f)
            }
        }
    }
}
