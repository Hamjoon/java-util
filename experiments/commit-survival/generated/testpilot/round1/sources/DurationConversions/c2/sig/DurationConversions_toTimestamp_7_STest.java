package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link DurationConversions#toTimestamp(Object, Converter)}.
 */
public class DurationConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestamp() {
        // ------------------------------------------------------------
        // 1. Verify that an unknown object is delegated to the Converter.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();
        Timestamp expectedFromConverter = new Timestamp(123456789L);
        Mockito.when(mockConverter.convert(unknown, Timestamp.class)).thenReturn(expectedFromConverter);

        Timestamp resultFromConverter = DurationConversions.toTimestamp(unknown, mockConverter);
        assertSame("Result should be the Timestamp returned by the mock Converter",
                expectedFromConverter, resultFromConverter);
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(unknown, Timestamp.class);

        // ------------------------------------------------------------
        // 2. Verify that a java.util.Date is converted directly without using the Converter.
        // ------------------------------------------------------------
        Mockito.reset(mockConverter); // clear previous interactions
        Date date = new Date(1_609_459_200_000L); // 2021‑01‑01 00:00:00 UTC
        Timestamp expectedFromDate = new Timestamp(date.getTime());

        Timestamp resultFromDate = DurationConversions.toTimestamp(date, mockConverter);
        assertEquals("Timestamp created from Date should match the Date's epoch millis",
                expectedFromDate, resultFromDate);
        // Ensure the Converter was not consulted for a Date instance.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
