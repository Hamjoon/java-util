package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.sql.Timestamp;
import java.util.Date;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toTimestamp_26_STest {

    @Test
    public void testToTimestamp() {
        // 1. Convert a java.util.Date – should produce a Timestamp with the same epoch millis
        Date now = new Date();
        Timestamp tsFromDate = StringConversions.toTimestamp(now, null);
        assertEquals(new Timestamp(now.getTime()), tsFromDate);

        // 2. Convert a well‑formed timestamp String – should be parsed correctly
        String tsString = "2023-01-01 12:34:56.789";
        Timestamp expectedFromString = Timestamp.valueOf(tsString);
        Timestamp tsFromString = StringConversions.toTimestamp(tsString, null);
        assertEquals(expectedFromString, tsFromString);

        // 3. When the source object cannot be handled directly, the supplied Converter must be used
        Object unknown = new Object();
        Timestamp fallback = new Timestamp(123456789L);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(Timestamp.class)))
               .thenReturn(fallback);

        Timestamp tsFromConverter = StringConversions.toTimestamp(unknown, mockConverter);
        assertSame(fallback, tsFromConverter);
        Mockito.verify(mockConverter).convert(unknown, Timestamp.class);
    }
}
