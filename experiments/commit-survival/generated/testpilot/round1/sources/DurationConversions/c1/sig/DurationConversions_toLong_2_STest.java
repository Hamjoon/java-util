package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Duration;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DurationConversions#toLong(Object, Converter)}.
 */
public class DurationConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // 1. Direct conversion from a Number
        Integer intValue = 42;
        long resultFromNumber = DurationConversions.toLong(intValue, null);
        assertEquals(42L, resultFromNumber);

        // 2. Direct conversion from a java.time.Duration (milliseconds expected)
        Duration duration = Duration.ofSeconds(5); // 5 seconds = 5000 ms
        long resultFromDuration = DurationConversions.toLong(duration, null);
        assertEquals(5_000L, resultFromDuration);

        // 3. Direct conversion from a numeric String
        String numericString = "12345";
        long resultFromString = DurationConversions.toLong(numericString, null);
        assertEquals(12_345L, resultFromString);

        // 4. Delegation to the supplied Converter for an unknown type
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, Long.class)).thenReturn(999L);

        long resultFromConverter = DurationConversions.toLong(unknown, mockConverter);
        assertEquals(999L, resultFromConverter);
        // Verify that the mock was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, Long.class);
    }
}
