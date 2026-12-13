package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InstantConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestamp() {
        // -----------------------------------------------------------------
        // 1. Convert java.time.Instant to java.sql.Timestamp (no custom converter)
        // -----------------------------------------------------------------
        Instant instant = Instant.now();
        Timestamp tsFromInstant = InstantConversions.toTimestamp(instant, null);
        assertEquals("Instant should be converted to Timestamp with same epoch millis",
                Timestamp.from(instant), tsFromInstant);

        // -----------------------------------------------------------------
        // 2. Convert java.util.Date to java.sql.Timestamp using a custom Converter
        // -----------------------------------------------------------------
        Date date = new Date();
        Timestamp expectedFromDate = new Timestamp(date.getTime());

        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(date), eq(Timestamp.class))).thenReturn(expectedFromDate);

        Timestamp tsFromDate = InstantConversions.toTimestamp(date, mockConverter);
        assertEquals("Date should be converted to Timestamp via the custom Converter",
                expectedFromDate, tsFromDate);
        verify(mockConverter, times(1)).convert(eq(date), eq(Timestamp.class));

        // -----------------------------------------------------------------
        // 3. Convert Long (epoch milliseconds) to java.sql.Timestamp using a custom Converter
        // -----------------------------------------------------------------
        long nowMillis = System.currentTimeMillis();
        Timestamp expectedFromLong = new Timestamp(nowMillis);
        when(mockConverter.convert(eq(nowMillis), eq(Timestamp.class))).thenReturn(expectedFromLong);

        Timestamp tsFromLong = InstantConversions.toTimestamp(nowMillis, mockConverter);
        assertEquals("Long epoch millis should be converted to Timestamp via the custom Converter",
                expectedFromLong, tsFromLong);
        verify(mockConverter, times(1)).convert(eq(nowMillis), eq(Timestamp.class));

        // -----------------------------------------------------------------
        // 4. Use a custom Converter for an unknown type
        // -----------------------------------------------------------------
        class UnknownType {}
        UnknownType unknown = new UnknownType();
        Timestamp expectedFromUnknown = new Timestamp(123456789L);
        when(mockConverter.convert(eq(unknown), eq(Timestamp.class))).thenReturn(expectedFromUnknown);

        Timestamp tsFromUnknown = InstantConversions.toTimestamp(unknown, mockConverter);
        assertSame("Custom converter should be used for unknown types",
                expectedFromUnknown, tsFromUnknown);
        verify(mockConverter, times(1)).convert(eq(unknown), eq(Timestamp.class));
    }
}
