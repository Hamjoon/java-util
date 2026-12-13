package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Date;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toSqlDate(Object, Converter)}.
 */
public class DoubleConversions_toSqlDate_3_STest {

    @Test
    public void testToSqlDate() {
        // -----------------------------------------------------------------
        // 1) Convert a Double representing epoch milliseconds to java.sql.Date
        // -----------------------------------------------------------------
        double epochMillis = 1622505600000d; // 2021‑06‑01 00:00:00 UTC
        Date expectedDate = new Date((long) epochMillis);

        // Use a mock Converter – the method should not need it for a Double input
        Converter mockConverter = Mockito.mock(Converter.class);
        java.util.Date actualDate = DoubleConversions.toSqlDate(Double.valueOf(epochMillis), mockConverter);

        assertEquals("The converted java.sql.Date should match the expected value", expectedDate, actualDate);
        // Ensure the mock Converter was never invoked
        Mockito.verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2) Pass an already‑converted java.sql.Date – should be returned unchanged
        // -----------------------------------------------------------------
        Date originalDate = new Date(0L); // 1970‑01‑01
        java.util.Date returnedDate = DoubleConversions.toSqlDate(originalDate, mockConverter);

        assertSame("When the input is already a java.sql.Date the same instance must be returned",
                originalDate, returnedDate);
        // No additional interactions with the mock
        Mockito.verifyNoInteractions(mockConverter);
    }
}
