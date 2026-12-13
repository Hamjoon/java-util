package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Duration;

import static org.junit.Assert.*;

public class DurationConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // Create a mock Converter – it will be used only for the custom object case.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Simple Number conversion – should return the long value directly, without invoking the converter.
        assertEquals(42L, DurationConversions.toLong(Integer.valueOf(42), mockConverter));
        assertEquals(123456789L, DurationConversions.toLong(Long.valueOf(123456789L), mockConverter));

        // 2. String containing a numeric value – should be parsed to long.
        assertEquals(555L, DurationConversions.toLong("555", mockConverter));
        assertEquals(-999L, DurationConversions.toLong("-999", mockConverter));

        // 3. java.time.Duration – should be converted to milliseconds.
        Duration duration = Duration.ofMinutes(2).plusSeconds(30); // 150 seconds = 150,000 ms
        assertEquals(150_000L, DurationConversions.toLong(duration, mockConverter));

        // 4. An arbitrary object that the method cannot handle directly – the Converter should be invoked.
        Object custom = new Object();
        Mockito.when(mockConverter.convert(custom, Long.class)).thenReturn(777L);
        long converted = DurationConversions.toLong(custom, mockConverter);
        assertEquals(777L, converted);
        Mockito.verify(mockConverter).convert(custom, Long.class);
    }
}
