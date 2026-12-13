package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toFloat(Object, Converter)}.
 */
public class YearConversions_toFloat_7_STest {

    @Test
    public void testToFloat() {
        // A mock Converter is supplied because the implementation does not use it for the
        // supported source types (Year, Number, CharSequence).  It is created only to satisfy
        // the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a java.time.Year instance.
        Year year = Year.of(2021);
        float resultFromYear = YearConversions.toFloat(year, mockConverter);
        assertEquals("Year should be converted to its numeric value as float", 2021.0f, resultFromYear, 0.0f);

        // 2. Convert a Number (Integer) instance.
        Integer intValue = 123;
        float resultFromInteger = YearConversions.toFloat(intValue, mockConverter);
        assertEquals("Integer should be converted to its float value", 123.0f, resultFromInteger, 0.0f);

        // 3. Convert a CharSequence (String) that represents a valid year.
        String stringValue = "456";
        float resultFromString = YearConversions.toFloat(stringValue, mockConverter);
        assertEquals("String containing a numeric year should be parsed to float", 456.0f, resultFromString, 0.0f);
    }
}
