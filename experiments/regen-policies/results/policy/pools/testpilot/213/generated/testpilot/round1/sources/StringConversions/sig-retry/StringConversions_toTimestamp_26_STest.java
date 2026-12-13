package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toTimestamp(Object, Converter)}.
 */
public class StringConversions_toTimestamp_26_STest {

    @Test
    public void testToTimestamp() {
        // 1. Converting a java.util.Date should be delegated to the supplied Converter.
        Date now = new Date();
        Converter dateConverter = Mockito.mock(Converter.class);
        Timestamp expectedFromDate = new Timestamp(now.getTime());
        Mockito.when(dateConverter.convert(now, Timestamp.class)).thenReturn(expectedFromDate);

        Timestamp tsFromDate = StringConversions.toTimestamp(now, dateConverter);
        assertNotNull("Timestamp from Date must not be null", tsFromDate);
        assertSame("Result should be the exact instance returned by the mock Converter",
                expectedFromDate, tsFromDate);
        assertEquals("Timestamp should have same epoch as Date", now.getTime(), tsFromDate.getTime());

        // 2. Converting a well‑formed date‑time String should produce the expected Timestamp.
        String dateStr = "2023-01-02 03:04:05.123";
        Timestamp expected = Timestamp.valueOf("2023-01-02 03:04:05.123");
        Timestamp tsFromString = StringConversions.toTimestamp(dateStr, null);
        assertNotNull("Timestamp from String must not be null", tsFromString);
        assertEquals("Timestamp parsed from String does not match expected", expected, tsFromString);

        // 3. Null input should return null (graceful handling).
        assertNull("Null input should yield null result", StringConversions.toTimestamp(null, null));

        // 4. When a custom object is supplied, the provided Converter should be consulted.
        class Custom {}
        Custom custom = new Custom();
        Converter customConverter = Mockito.mock(Converter.class);
        Timestamp customResult = new Timestamp(123456789L);
        Mockito.when(customConverter.convert(custom, Timestamp.class)).thenReturn(customResult);

        Timestamp tsFromCustom = StringConversions.toTimestamp(custom, customConverter);
        assertSame("Result should be the exact instance returned by the mock Converter",
                customResult, tsFromCustom);
    }
}
