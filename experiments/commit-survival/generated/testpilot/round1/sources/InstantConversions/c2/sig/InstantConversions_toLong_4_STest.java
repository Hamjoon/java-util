package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Instant;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link InstantConversions#toLong(Object, Converter)}.
 */
public class InstantConversions_toLong_4_STest {

    @Test
    public void testToLong() {
        // 1. Direct conversion of a java.time.Instant to its epoch‑millisecond value.
        long expectedEpochMillis = 1_622_547_800_000L; // arbitrary fixed epoch millis
        Instant instant = Instant.ofEpochMilli(expectedEpochMillis);
        long actualFromInstant = InstantConversions.toLong(instant, null);
        assertEquals("Instant should be converted to its epoch milli value", expectedEpochMillis, actualFromInstant);

        // 2. Conversion of a String that cannot be handled directly by InstantConversions.
        //    The method should delegate to the supplied Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        String numericString = "123456789";
        long expectedFromString = 123_456_789L;
        // Configure the mock to return the expected long when asked to convert the string.
        Mockito.when(mockConverter.convert(numericString, Long.class)).thenReturn(expectedFromString);

        long actualFromString = InstantConversions.toLong(numericString, mockConverter);
        assertEquals("String should be delegated to the Converter and return the mocked value",
                     expectedFromString, actualFromString);

        // Verify that the mock was indeed called once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(numericString, Long.class);
    }
}
