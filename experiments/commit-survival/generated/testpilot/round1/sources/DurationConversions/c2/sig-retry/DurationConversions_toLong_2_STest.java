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
        // Create a mock Converter – it will be used for every case that the
        // DurationConversions implementation cannot handle directly.
        Converter mockConverter = Mockito.mock(Converter.class);

        /* --------------------------------------------------------------------
         * 1. Simple Number conversion – the implementation casts to Duration
         *    first, so it will fall back to the Converter.  We therefore stub
         *    the mock to return the expected long value and verify that it is
         *    invoked.
         * -------------------------------------------------------------------- */
        Integer intValue = Integer.valueOf(42);
        Mockito.when(mockConverter.convert(intValue, Long.class)).thenReturn(42L);
        assertEquals(42L, DurationConversions.toLong(intValue, mockConverter));
        Mockito.verify(mockConverter).convert(intValue, Long.class);

        Long longValue = Long.valueOf(123_456_789L);
        Mockito.when(mockConverter.convert(longValue, Long.class)).thenReturn(123_456_789L);
        assertEquals(123_456_789L, DurationConversions.toLong(longValue, mockConverter));
        Mockito.verify(mockConverter).convert(longValue, Long.class);

        /* --------------------------------------------------------------------
         * 2. String containing a numeric value – again the method will delegate
         *    to the Converter, so we stub the expected result.
         * -------------------------------------------------------------------- */
        String strPos = "555";
        Mockito.when(mockConverter.convert(strPos, Long.class)).thenReturn(555L);
        assertEquals(555L, DurationConversions.toLong(strPos, mockConverter));
        Mockito.verify(mockConverter).convert(strPos, Long.class);

        String strNeg = "-999";
        Mockito.when(mockConverter.convert(strNeg, Long.class)).thenReturn(-999L);
        assertEquals(-999L, DurationConversions.toLong(strNeg, mockConverter));
        Mockito.verify(mockConverter).convert(strNeg, Long.class);

        /* --------------------------------------------------------------------
         * 3. java.time.Duration – this is the only type that the method handles
         *    directly, converting it to milliseconds.
         * -------------------------------------------------------------------- */
        Duration duration = Duration.ofMinutes(2).plusSeconds(30); // 150 seconds = 150,000 ms
        assertEquals(150_000L, DurationConversions.toLong(duration, mockConverter));

        /* --------------------------------------------------------------------
         * 4. An arbitrary object that the method cannot handle – the Converter
         *    must be invoked.
         * -------------------------------------------------------------------- */
        Object custom = new Object();
        Mockito.when(mockConverter.convert(custom, Long.class)).thenReturn(777L);
        long converted = DurationConversions.toLong(custom, mockConverter);
        assertEquals(777L, converted);
        Mockito.verify(mockConverter).convert(custom, Long.class);
    }
}
