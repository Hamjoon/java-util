package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneId;
import java.time.Instant;

/**
 * Tests for {@link DoubleConversions#toOffsetTime(Object, Converter)}.
 */
public class DoubleConversions_toOffsetTime_9_SBTest {

    @Test
    public void testToOffsetTime() {
        // --------------------------------------------------------------
        // Arrange – a mock Converter that returns UTC as its ZoneId
        // --------------------------------------------------------------
        // Do NOT use deep stubs – they would try to mock java.time.ZoneId,
        // which is a sealed (final) class and cannot be mocked by Mockito.
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // ---- Successful conversion -------------------------------------------------
        double seconds = 3661.123456789; // 1 hour, 1 minute, 1 second + 123,456,789 ns
        OffsetTime result = DoubleConversions.toOffsetTime(seconds, converter);

        // Expected OffsetTime built the same way as the implementation
        long wholeSecs = (long) seconds;
        double frac = seconds - wholeSecs;
        long nanos = (long) (frac * 1_000_000_000.0);
        Instant expectedInstant = Instant.ofEpochSecond(wholeSecs, nanos);
        OffsetTime expected = OffsetTime.ofInstant(expectedInstant, ZoneId.of("UTC"));

        assertEquals("OffsetTime should match the expected value", expected, result);

        // ---- Failure on out‑of‑range value -----------------------------------------
        double negative = -1.0;
        try {
            DoubleConversions.toOffsetTime(negative, converter);
            fail("Expected IllegalArgumentException for negative input");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message contains the offending value
            assertThat(e.getMessage(),
                    Matchers.containsString("Input value [" + negative + "]"));
        }
    }
}
