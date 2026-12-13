package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Year;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link YearConversions#toString(Object, Converter)}.
 */
public class YearConversions_toString_11_SUTest {

    @Test
    public void testToString() {
        // -----------------------------------------------------------------
        // 1. When the source object is a java.time.Year the method should
        //    return the Year’s string representation and must NOT invoke the
        //    supplied Converter.
        // -----------------------------------------------------------------
        Year year = Year.of(2021);
        Converter yearOnlyConverter = Mockito.mock(Converter.class);

        String yearResult = YearConversions.toString(year, yearOnlyConverter);
        assertEquals("2021", yearResult);
        // No interaction with the converter is expected for a Year instance.
        Mockito.verifyZeroInteractions(yearOnlyConverter);

        // -----------------------------------------------------------------
        // 2. When the source object is NOT a Year the method should delegate
        //    to the provided Converter.  We mock the Converter to return a
        //    known string and verify that it is called with the correct
        //    arguments.
        // -----------------------------------------------------------------
        Converter delegatingConverter = Mockito.mock(Converter.class);
        Mockito.when(delegatingConverter.convert(any(), eq(String.class)))
               .thenReturn("delegated");

        Object nonYear = new Object();   // any non‑Year object
        String delegatedResult = YearConversions.toString(nonYear, delegatingConverter);
        assertEquals("delegated", delegatedResult);
        Mockito.verify(delegatingConverter).convert(nonYear, String.class);
    }
}
