package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Duration;

/**
 * Tests for {@link DurationConversions#toLong(Object, Converter)}.
 */
public class DurationConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // 1. Direct conversion of a java.time.Duration (5 seconds -> 5000 ms)
        Duration fiveSeconds = Duration.ofSeconds(5);
        long millisFromDuration = DurationConversions.toLong(fiveSeconds, null);
        assertEquals("Duration of 5 seconds should be 5000 ms", 5_000L, millisFromDuration);

        // 2. Conversion of a Number (Long) – should be returned unchanged
        Long numberValue = 12_345L;
        long millisFromNumber = DurationConversions.toLong(numberValue, null);
        assertEquals("Long number should be returned unchanged", 12_345L, millisFromNumber);

        // 3. Conversion of a String with a time unit ("2h" -> 2 hours in ms)
        String twoHours = "2h";
        long millisFromString = DurationConversions.toLong(twoHours, null);
        assertEquals("String \"2h\" should be converted to 7_200_000 ms", 7_200_000L, millisFromString);

        // 4. Fallback to a supplied Converter when the type is unknown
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
