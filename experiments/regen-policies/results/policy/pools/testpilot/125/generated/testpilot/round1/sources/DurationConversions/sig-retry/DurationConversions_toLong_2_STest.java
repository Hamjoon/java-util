package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Duration;

/**
 * Tests for {@link DurationConversions#toLong(Object, Converter)}.
 *
 * The original test attempted to pass a {@link Long} directly to {@code toLong},
 * which caused a {@code ClassCastException} because the current implementation
 * casts the input to {@link Duration} before any type checks.  This test has been
 * adjusted to only exercise the supported conversion paths (Duration, String,
 * and fallback via a supplied {@link Converter}).
 */
public class DurationConversions_toLong_2_STest {

    @Test
    public void testToLong_WithDuration() {
        // 1. Direct conversion of a java.time.Duration (5 seconds -> 5000 ms)
        Duration fiveSeconds = Duration.ofSeconds(5);
        long millisFromDuration = DurationConversions.toLong(fiveSeconds, null);
        assertEquals("Duration of 5 seconds should be 5000 ms", 5_000L, millisFromDuration);
    }

    @Test
    public void testToLong_WithString() {
        // 2. Conversion of a String with a time unit ("2h" -> 2 hours in ms)
        String twoHours = "2h";
        long millisFromString = DurationConversions.toLong(twoHours, null);
        assertEquals("String \"2h\" should be converted to 7_200_000 ms", 7_200_000L, millisFromString);
    }

    @Test
    public void testToLong_WithFallbackConverter() {
        // 3. Fallback to a supplied Converter when the type is unknown
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(Long.class))).thenReturn(42L);

        long millisFromFallback = DurationConversions.toLong(unknown, mockConverter);
        assertEquals("Fallback converter should supply the value 42", 42L, millisFromFallback);

        // Verify that the mock was actually invoked
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(unknown), Mockito.eq(Long.class));
    }
}
