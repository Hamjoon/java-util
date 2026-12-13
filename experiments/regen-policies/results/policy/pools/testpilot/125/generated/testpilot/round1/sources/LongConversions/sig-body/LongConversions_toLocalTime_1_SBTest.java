package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LongConversions;
import com.cedarsoftware.util.convert.Converter;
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

        // Act & Assert – valid conversion for midnight (0 ms)
        LocalTime midnight = LongConversions.toLocalTime(0L, converter);
        assertEquals(LocalTime.MIDNIGHT, midnight);

        // Act & Assert – valid conversion for a typical time (12:34:56.789)
        long typicalMillis = 45_296_789L; // (12*3600 + 34*60 + 56)*1000 + 789
        LocalTime expectedTypical = LocalTime.of(12, 34, 56, 789_000_000);
        LocalTime actualTypical = LongConversions.toLocalTime(typicalMillis, converter);
        assertEquals(expectedTypical, actualTypical);

        // Act & Assert – negative millis should throw IllegalArgumentException
        try {
            LongConversions.toLocalTime(-1L, converter);
            fail("Expected IllegalArgumentException for negative millis");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("must be >= 0"));
        }

        // Act & Assert – millis greater than the maximum in a day should throw IllegalArgumentException
        try {
            LongConversions.toLocalTime(86_400_000L, converter); // 24 hours in ms, out of range
            fail("Expected IllegalArgumentException for millis exceeding a day");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("must be >= 0"));
        }
    }
}
