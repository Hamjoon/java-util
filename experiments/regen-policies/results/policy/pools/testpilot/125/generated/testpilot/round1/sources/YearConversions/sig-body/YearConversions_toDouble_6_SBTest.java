package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toDouble(Object, Converter)}.
 */
public class YearConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble() {
        // Simple numeric input – should be converted directly to a double.
        assertEquals(2020.0, YearConversions.toDouble(Integer.valueOf(2020), null), 0.0);

        // String that can be parsed as an integer – should be converted to a double.
        assertEquals(2021.0, YearConversions.toDouble("2021", null), 0.0);

        // Custom object that requires a Converter to obtain an int value.
        class CustomYear {
            final int year;
            CustomYear(int y) { this.year = y; }
        }
        CustomYear custom = new CustomYear(1999);

        // Mock a Converter that knows how to turn CustomYear into an Integer.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(custom), Mockito.eq(Integer.class)))
               .thenReturn(1999);

        // The toDouble method should delegate to the mock Converter and return the double value.
        double result = YearConversions.toDouble(custom, mockConverter);
        assertEquals(1999.0, result, 0.0);
    }
}
