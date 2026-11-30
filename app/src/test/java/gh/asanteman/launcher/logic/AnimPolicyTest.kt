package gh.asanteman.launcher.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnimPolicyTest {
    @Test
    fun systemRemoveAnimationsForcesOff() {
        val policy = AnimPolicy.resolve(AnimIntensity.FULL, systemScale = 0f)
        assertTrue(policy.off)
        assertEquals(0, policy.particles)
        assertFalse(policy.blur)
        assertEquals(0f, policy.tiltGain)
    }

    @Test
    fun fullIntensityKeepsParticlesAndBlur() {
        val policy = AnimPolicy.resolve(AnimIntensity.FULL, systemScale = 1f)
        assertEquals(1f, policy.scale)
        assertEquals(36, policy.particles)
        assertTrue(policy.blur)
        assertEquals(1f, policy.tiltGain)
    }

    @Test
    fun reducedIntensityDropsBlurAndParticleCount() {
        val policy = AnimPolicy.resolve(AnimIntensity.REDUCED, systemScale = 1f)
        assertEquals(0.4f, policy.scale, 0.001f)
        assertEquals(10, policy.particles)
        assertFalse(policy.blur)
        assertFalse(policy.off)
    }

    @Test
    fun userOffWinsOverSystemScale() {
        val policy = AnimPolicy.resolve(AnimIntensity.OFF, systemScale = 1f)
        assertTrue(policy.off)
        assertEquals(0, policy.particles)
    }
}
