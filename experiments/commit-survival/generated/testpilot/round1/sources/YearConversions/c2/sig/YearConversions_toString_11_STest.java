package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Year;

/**
 * Tests for {@link YearConversions#toString(Object, Converter)}.
 */
public class YearConversions_toString_11_STest {

    @Test
    public void testToString() {
        // 1️⃣  When the source object is a java.time.Year it should be converted to its ISO‑8601 string.
        Year year = Year.of(2023);
        String yearString = YearConversions.toString(year, null);
        assertEquals("2023", yearString);

        // 2️⃣  When the source object is not a Year the supplied Converter should be used.
        //    Here we mock a Converter that knows how to turn an Integer into a String.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(42), Mockito.eq(String.class)))
               .thenReturn("42");

        String intString = YearConversions.toString(42, mockConverter);
        assertEquals("42", intString);

        // Verify that the mock was actually invoked for the Integer case.
        Mockito.verify(mockConverter).convert(42, String.class);
    }
}
