package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Year;

/**
 * Tests for {@link YearConversions#toDouble(Object, Converter)}.
 *
 * The original test used {@code Integer} and {@code String} values, which caused a
 * {@code ClassCastException} because {@code YearConversions.toDouble} expects a
 * {@code java.time.Year} (or an object that can be converted to one).  This fixed
 * version supplies {@code Year} instances directly and mocks the {@code Converter}
 * to return a {@code Year} for the custom type.
 */
public class YearConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble() {
        // Direct Year instance – should be converted to its numeric value as a double.
        assertEquals(2020.0, YearConversions.toDouble(Year.of(2020), null), 0.0);

        // Another direct Year instance.
        assertEquals(2021.0, YearConversions.toDouble(Year.of(2021), null), 0.0);

        // Custom object that requires a Converter to obtain a Year value.
        class CustomYear {
            final int year;
            CustomYear(int y) { this.year = y; }
        }
        CustomYear custom = new CustomYear(1999);

        // Mock a Converter that knows how to turn CustomYear into a java.time.Year.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(custom), Mockito.eq(Year.class)))
               .thenReturn(Year.of(1999));

        // The toDouble method should delegate to the mock Converter and return the double value.
        double result = YearConversions.toDouble(custom, mockConverter);
        assertEquals(1999.0, result, 0.0);
    }
}
