package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Date;
import static org.mockito.Mockito.*;

public class InstantConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestamp() {
        // 1. Convert java.time.Instant to java.sql.Timestamp
        Instant instant = Instant.now();
        Timestamp tsFromInstant = InstantConversions.toTimestamp(instant, null);
        assertEquals("Instant should be converted to Timestamp with same epoch millis", Timestamp.from(instant), tsFromInstant);

        // 2. Convert java.util.Date to java.sql.Timestamp
        Date date = new Date();
        Timestamp tsFromDate = InstantConversions.toTimestamp(date, null);
        assertEquals("Date should be converted to Timestamp with same epoch millis", new Timestamp(date.getTime()), tsFromDate);

        // 3. Convert Long (epoch milliseconds) to java.sql.Timestamp
        long nowMillis = System.currentTimeMillis();
        Timestamp tsFromLong = InstantConversions.toTimestamp(nowMillis, null);
        assertEquals("Long epoch millis should be converted to Timestamp", new Timestamp(nowMillis), tsFromLong);

        // 4. Use a custom Converter for an unknown type
        class UnknownType {}
        UnknownType unknown = new UnknownType();
        Timestamp expected = new Timestamp(123456789L);
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(unknown), eq(Timestamp.class))).thenReturn(expected);

        Timestamp tsFromUnknown = InstantConversions.toTimestamp(unknown, mockConverter);
        assertSame("Custom converter should be used for unknown types", expected, tsFromUnknown);
        verify(mockConverter, times(1)).convert(eq(unknown), eq(Timestamp.class));
    }
}
