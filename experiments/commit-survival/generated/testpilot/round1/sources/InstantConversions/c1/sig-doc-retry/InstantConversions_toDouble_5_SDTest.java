package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Instant;
import java.util.Date;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class InstantConversions_toDouble_5_SDTest {

    @Test
    public void testToDouble() {
        // ----- Instant ----- 
        // 123 seconds + 456,000,000 nanoseconds = 123.456 seconds
        Instant instant = Instant.ofEpochSecond(123, 456_000_000);
        double instantResult = InstantConversions.toDouble(instant, null);
        assertEquals(123.456, instantResult, 1e-9);

        // ----- java.util.Date ----- 
        // Date stores milliseconds; 123,456 ms = 123.456 seconds
        Date date = new Date(123_456L);
        // Convert Date to Instant before invoking the conversion method
        double dateResult = InstantConversions.toDouble(date.toInstant(), null);
        assertEquals(123.456, dateResult, 1e-9);

        // ----- Number (Long) ----- 
        Long longValue = 789L;
        double longResult = InstantConversions.toDouble(longValue, null);
        assertEquals(789.0, longResult, 0.0);

        // ----- String via Converter ----- 
        // The method should delegate to the supplied Converter for unknown types.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert("321.654", Double.class)).thenReturn(321.654);
        double stringResult = InstantConversions.toDouble("321.654", mockConverter);
        assertEquals(321.654, stringResult, 1e-9);
    }
}
