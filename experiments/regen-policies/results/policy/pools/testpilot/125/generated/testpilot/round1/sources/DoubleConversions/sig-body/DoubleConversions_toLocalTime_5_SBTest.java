package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.LocalTime;

public class DoubleConversions_toLocalTime_5_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class); // not used by the method but required by signature

        // Act & Assert – valid conversions
        LocalTime midnight = DoubleConversions.toLocalTime(0.0, converter);
        assertEquals(LocalTime.MIDNIGHT, midnight);

        double seconds = 1.5; // 1 second + 0.5 second
        LocalTime expected = LocalTime.ofNanoOfDay((long) (seconds * 1_000_000_000L));
        LocalTime actual = DoubleConversions.toLocalTime(seconds, converter);
        assertEquals(expected, actual);

        // Act & Assert – out‑of‑range value should throw IllegalArgumentException
        try {
            DoubleConversions.toLocalTime(86400.0, converter); // exactly 24 hours, out of range
            fail("Expected IllegalArgumentException for out‑of‑range value");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("must be >= 0 && <= 86399.999999999"));
        }
    }
}
