package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toTimestamp(Object, Converter)}.
 */
public class DateConversions_toTimestamp_6_STest {

    @Test
    public void testToTimestamp() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from java.util.Date – no Converter needed.
        // -----------------------------------------------------------------
        Date date = new Date(1_633_024_800_000L); // 2021‑10‑01 00:00:00 UTC
        Timestamp tsFromDate = DateConversions.toTimestamp(date, null);
        assertNotNull("Timestamp should not be null when converting a Date", tsFromDate);
        assertEquals("Timestamp should carry the same epoch millis as the source Date",
                date.getTime(), tsFromDate.getTime());

        // -----------------------------------------------------------------
        // 2) Fallback conversion via a supplied Converter.
        //    The Converter is expected to be invoked when the source object
        //    type is not directly handled by DateConversions.
        // -----------------------------------------------------------------
        Object unknownSource = new Object();
        Timestamp expected = new Timestamp(123_456_789L);

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the mock: when asked to convert the unknown source to Timestamp,
        // return the pre‑created expected Timestamp.
        Mockito.when(mockConverter.convert(Mockito.eq(unknownSource), Mockito.eq(Timestamp.class)))
               .thenReturn(expected);

        Timestamp tsFromConverter = DateConversions.toTimestamp(unknownSource, mockConverter);
        assertSame("The Timestamp returned should be the exact instance supplied by the mock Converter",
                expected, tsFromConverter);

        // Verify that the mock Converter was called exactly once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(unknownSource, Timestamp.class);
    }
}
