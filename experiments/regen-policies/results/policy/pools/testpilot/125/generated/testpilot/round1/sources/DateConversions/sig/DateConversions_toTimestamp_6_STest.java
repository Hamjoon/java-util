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
        // 1) Convert a java.util.Date to a java.sql.Timestamp using a mock
        //    Converter. The mock is expected to be called exactly once with the
        //    original Date and the target class Timestamp.class.
        // -----------------------------------------------------------------
        Date date = new Date(1_630_454_400_000L); // 2021‑09‑01 00:00:00 UTC
        Converter mockConverter = Mockito.mock(Converter.class);
        Timestamp expectedFromDate = new Timestamp(date.getTime());

        Mockito.when(mockConverter.convert(date, Timestamp.class)).thenReturn(expectedFromDate);

        Timestamp actualFromDate = DateConversions.toTimestamp(date, mockConverter);
        assertEquals("Timestamp produced from Date should match expected value", expectedFromDate, actualFromDate);
        Mockito.verify(mockConverter).convert(date, Timestamp.class);
        Mockito.verifyNoMoreInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2) Pass an already‑converted Timestamp. The method should return the
        //    same instance without invoking the Converter at all.
        // -----------------------------------------------------------------
        Timestamp originalTimestamp = new Timestamp(1_630_454_400_000L);
        Converter unusedConverter = Mockito.mock(Converter.class);

        Timestamp resultTimestamp = DateConversions.toTimestamp(originalTimestamp, unusedConverter);
        assertSame("When the source object is already a Timestamp the same instance must be returned", 
                   originalTimestamp, resultTimestamp);
        Mockito.verifyNoInteractions(unusedConverter);
    }
}
