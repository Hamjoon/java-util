package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.StringConversions;
import java.sql.Timestamp;
import java.util.Date;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed unit tests for {@link StringConversions#toTimestamp(Object, Converter)}.
 *
 * The original test passed a {@link java.util.Date} directly to {@code toTimestamp}
 * without providing a {@link Converter}.  The current implementation expects a
 * {@code String} source or a {@code Converter} that knows how to handle the source
 * type, otherwise a {@code ClassCastException} is thrown.  This test now supplies
 * a mock {@code Converter} for the {@code Date} case and verifies that the method
 * correctly delegates to the converter.  The remaining scenarios (well‑formed
 * {@code String} and fallback conversion) are unchanged.
 */
public class StringConversions_toTimestamp_26_STest {

    @Test
    public void testToTimestamp() {
        // --------------------------------------------------------------------
        // 1. Convert a java.util.Date – must be handled via a supplied Converter
        // --------------------------------------------------------------------
        Date now = new Date();
        Timestamp expectedFromDate = new Timestamp(now.getTime());

        // Mock a Converter that knows how to turn the Date into a Timestamp
        Converter dateConverter = Mockito.mock(Converter.class);
        Mockito.when(dateConverter.convert(Mockito.eq(now), Mockito.eq(Timestamp.class)))
               .thenReturn(expectedFromDate);

        Timestamp tsFromDate = StringConversions.toTimestamp(now, dateConverter);
        assertEquals("Timestamp produced from Date should match expected value", expectedFromDate, tsFromDate);
        Mockito.verify(dateConverter).convert(now, Timestamp.class);

        // --------------------------------------------------------------------
        // 2. Convert a well‑formed timestamp String – parsed directly, no Converter
        // --------------------------------------------------------------------
        String tsString = "2023-01-01 12:34:56.789";
        Timestamp expectedFromString = Timestamp.valueOf(tsString);
        Timestamp tsFromString = StringConversions.toTimestamp(tsString, null);
        assertEquals("Timestamp parsed from String should match expected value", expectedFromString, tsFromString);

        // --------------------------------------------------------------------
        // 3. When the source object cannot be handled directly, the supplied
        //    Converter must be used (fallback scenario)
        // --------------------------------------------------------------------
        Object unknown = new Object();
        Timestamp fallback = new Timestamp(123456789L);
        Converter fallbackConverter = Mockito.mock(Converter.class);
        Mockito.when(fallbackConverter.convert(Mockito.eq(unknown), Mockito.eq(Timestamp.class)))
               .thenReturn(fallback);

        Timestamp tsFromConverter = StringConversions.toTimestamp(unknown, fallbackConverter);
        assertSame("Fallback Converter should return the exact Timestamp instance", fallback, tsFromConverter);
        Mockito.verify(fallbackConverter).convert(unknown, Timestamp.class);
    }
}
