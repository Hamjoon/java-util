package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toString(Object, Converter)}.
 */
public class YearConversions_toString_11_STest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter that will be used only for non‑Year values.
        Converter mockConverter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // 1) When the source object is a java.time.Year the method should return
        //    the ISO‑8601 string representation of the year and must NOT invoke
        //    the supplied Converter.
        // --------------------------------------------------------------------
        Year year = Year.of(2023);
        String yearString = YearConversions.toString(year, mockConverter);
        assertEquals("2023", yearString);
        // No interaction with the mock – the conversion is handled directly.
        Mockito.verifyZeroInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 2) When the source object is NOT a Year the method should delegate to
        //    the supplied Converter.  We simulate this by configuring the mock
        //    to return a known value for an Integer input.
        // --------------------------------------------------------------------
        Integer intValue = 2024;
        Mockito.when(mockConverter.convert(intValue, String.class)).thenReturn("2024");

        String intString = YearConversions.toString(intValue, mockConverter);
        assertEquals("2024", intString);
        // Verify that the converter was called exactly once with the expected args.
        Mockito.verify(mockConverter).convert(intValue, String.class);
    }
}
