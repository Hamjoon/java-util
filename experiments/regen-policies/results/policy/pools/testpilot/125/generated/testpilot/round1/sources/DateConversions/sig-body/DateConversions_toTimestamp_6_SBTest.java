package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import java.util.Date;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class DateConversions_toTimestamp_6_SBTest {

    @Test
    public void testToTimestamp() {
        // -----------------------------------------------------------------
        // 1) Direct conversion of a java.util.Date (no custom Converter)
        // -----------------------------------------------------------------
        Date now = new Date();
        Timestamp tsFromDate = DateConversions.toTimestamp(now, null);
        assertEquals("Timestamp should reflect the same epoch millis as the Date",
                     now.getTime(), tsFromDate.getTime());

        // -----------------------------------------------------------------
        // 2) Conversion using a mocked Converter – we control the long value
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        long expectedMillis = 1609459200000L; // 2021‑01‑01 00:00:00 UTC
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        // The actual input value is irrelevant because the mock returns the
        // predetermined long regardless of the argument.
        Timestamp tsFromMock = DateConversions.toTimestamp("irrelevant input", mockConverter);
        assertEquals("Timestamp should contain the long value supplied by the mock Converter",
                     expectedMillis, tsFromMock.getTime());
    }
}
