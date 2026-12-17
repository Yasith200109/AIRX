package com.yasith.airx

import com.yasith.airx.protocol.AapTransportAssessment
import com.yasith.airx.protocol.AccessoryChannel
import com.yasith.airx.protocol.ChannelAvailability
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AapTransportAssessmentTest {
    @Test fun classicAapIsNeverMisreportedAsPubliclyAvailable() {
        val classic = AapTransportAssessment.assess(35, 0x81).first()
        assertEquals(AccessoryChannel.AAP_L2CAP, classic.channel)
        assertEquals(ChannelAvailability.PLATFORM_RESTRICTED, classic.availability)
    }

    @Test fun oldAndroidCannotOpenPublicLeCocSocket() {
        val leCoc = AapTransportAssessment.assess(28, 0x81).last()
        assertEquals(ChannelAvailability.PLATFORM_RESTRICTED, leCoc.availability)
    }

    @Test fun missingRemotePsmMustNotBeGuessed() {
        val leCoc = AapTransportAssessment.assess(35, null).last()
        assertEquals(ChannelAvailability.RESEARCH_REQUIRED, leCoc.availability)
        assertTrue(leCoc.notes.contains("must not be guessed"))
    }

    @Test fun validDynamicPsmOnlyEnablesLeCocAssessment() {
        val result = AapTransportAssessment.assess(35, 0x81)
        assertEquals(ChannelAvailability.AVAILABLE, result.last().availability)
        assertEquals(ChannelAvailability.PLATFORM_RESTRICTED, result.first().availability)
    }

    @Test fun invalidPsmIsRejected() {
        val leCoc = AapTransportAssessment.assess(35, 0x1001).last()
        assertEquals(ChannelAvailability.RESEARCH_REQUIRED, leCoc.availability)
    }
}
