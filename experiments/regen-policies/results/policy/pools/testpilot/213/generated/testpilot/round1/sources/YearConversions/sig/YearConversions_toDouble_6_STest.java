package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Year;

public class YearConversions_toDouble_6_STest {

    @Test
    public void testToDouble() {
        // Direct conversion of a java.time.Year instance – should return the year as a double.
        Year year = Year.of(2022);
        double fromYear = YearConversions.toDouble(year, null);
        assertEquals(2022.0, fromYear, 0.0);

        // Conversion of a Number (Integer) – should be handled without a Converter.
        Integer intYear = 1999;
        double fromInteger = YearConversions.toDouble(intYear, null);
        assertEquals(1999.0, fromInteger, 0.0);

        // Conversion of a String – requires a Converter to turn the String into a Double.
        String stringYear = "2025";
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(stringYear, Double.class)).thenReturn(2025.0);
        double fromString = YearConversions.toDouble(stringYear, mockConverter);
        assertEquals(2025.0, fromString, 0.0);
    }
}
