package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link NumberConversions#toYear(Object, Converter)}.
 */
public class NumberConversions_toYear_37_STest {

    @Test
    public void testToYear() {
        // Create a mock Converter that will be used for the fallback conversion path.
        Converter mockConverter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // 1. Direct conversion from a Number (Integer)
        // --------------------------------------------------------------------
        Year fromInt = NumberConversions.toYear(2020, mockConverter);
        assertEquals("Integer conversion failed", Year.of(2020), fromInt);

        // --------------------------------------------------------------------
        // 2. Direct conversion from a String that represents a year
        // --------------------------------------------------------------------
        Year fromString = NumberConversions.toYear("2021", mockConverter);
        assertEquals("String conversion failed", Year.of(2021), fromString);

        // --------------------------------------------------------------------
        // 3. Passing an already‑converted Year should return the same instance
        // --------------------------------------------------------------------
        Year originalYear = Year.of(1995);
        Year fromYear = NumberConversions.toYear(originalYear, mockConverter);
        assertSame("Year instance should be returned unchanged", originalYear, fromYear);

        // --------------------------------------------------------------------
        // 4. Null input should yield null (no conversion attempted)
        // --------------------------------------------------------------------
        Year fromNull = NumberConversions.toYear(null, mockConverter);
        assertNull("Null input should return null", fromNull);

        // --------------------------------------------------------------------
        // 5. Fallback conversion using the supplied Converter
        // --------------------------------------------------------------------
        class CustomObj {}
        CustomObj custom = new CustomObj();

        // Configure the mock to return a specific Year when asked to convert CustomObj.
        Mockito.when(mockConverter.convert(eq(custom), eq(Year.class)))
               .thenReturn(Year.of(1988));

        Year fromCustom = NumberConversions.toYear(custom, mockConverter);
        assertEquals("Fallback conversion via Converter failed", Year.of(1988), fromCustom);

        // Verify that the mock was invoked exactly once for the custom object.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(eq(custom), eq(Year.class));
    }
}
