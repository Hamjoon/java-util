package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LongConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.LocalTime;

public class LongConversions_toLocalTime_1_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – valid conversion for 0 milliseconds (midnight)
        LocalTime midnight = LongConversions.toLocalTime(Long.valueOf(0L), converter);
        assertEquals(LocalTime.MIDNIGHT, midnight);

        // Act & Assert – valid conversion for a typical time (12:34:56.789)
        long millis = ((12L * 3600) + (34L * 60) + 56L) * 1000 + 789L; // 45296789 ms
        LocalTime expected = LocalTime.of(12, 34, 56, 789_000_000);
        LocalTime actual = LongConversions.toLocalTime(Long.valueOf(millis), converter);
        assertEquals(expected, actual);

        // Act & Assert – negative value should throw IllegalArgumentException
        try {
            LongConversions.toLocalTime(Long.valueOf(-1L), converter);
            fail("Expected IllegalArgumentException for negative milliseconds");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("must be >= 0"));
        }

        // Act & Assert – value greater than the maximum milliseconds in a day should throw IllegalArgumentException
        try {
            // 86,400,000 ms = 24 hours, which is out of the valid range (max 86,399,999)
            LongConversions.toLocalTime(Long.valueOf(86_400_000L), converter);
            fail("Expected IllegalArgumentException for milliseconds exceeding a day");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("must be >= 0"));
        }
    }
}
