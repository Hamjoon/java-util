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
    public void testToTimestampFromDate() {
        // -----------------------------------------------------------------
        // 1) Convert a java.util.Date to a java.sql.Timestamp.
        //    The implementation creates the Timestamp directly and does NOT
        //    delegate to the supplied Converter. Therefore we verify that the
        //    result matches the expected value and that the mock Converter is
        //    never invoked.
        // -----------------------------------------------------------------
        Date date = new Date(1_630_454_400_000L); // 2021‑09‑01 00:00:00 UTC
        Converter mockConverter = Mockito.mock(Converter.class);

        Timestamp expected = new Timestamp(date.getTime());

        Timestamp actual = DateConversions.toTimestamp(date, mockConverter);
        assertEquals("Timestamp produced from Date should match expected value",
                     expected, actual);

        // The method should not use the Converter for a Date input.
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToTimestampWhenAlreadyTimestamp() {
        // -----------------------------------------------------------------
        // 2) Pass an already‑converted Timestamp. The method should return the
        //    same instance without invoking the Converter at all.
        // -----------------------------------------------------------------
        Timestamp originalTimestamp = new Timestamp(1_630_454_400_000L);
        Converter unusedConverter = Mockito.mock(Converter.class);

        Timestamp resultTimestamp = DateConversions.toTimestamp(originalTimestamp, unusedConverter);
        assertSame("When the source object is already a Timestamp the same instance must be returned",
                   originalTimestamp, resultTimestamp);

        // No interaction with the Converter should have occurred.
        Mockito.verifyNoInteractions(unusedConverter);
    }
}
