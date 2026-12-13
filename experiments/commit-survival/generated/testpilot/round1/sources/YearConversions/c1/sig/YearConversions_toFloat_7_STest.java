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
        // Arrange – a mock Converter (not used by the current implementation but required by the signature)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert a java.time.Year instance
        Year year = Year.of(1999);
        float resultYear = YearConversions.toFloat(year, converter);
        assertEquals(1999f, resultYear, 0.0f);

        // 2. Convert an Integer (Number) instance
        Integer intValue = 2005;
        float resultInt = YearConversions.toFloat(intValue, converter);
        assertEquals(2005f, resultInt, 0.0f);

        // 3. Convert a String representation of a year
        String stringValue = "2010";
        float resultString = YearConversions.toFloat(stringValue, converter);
        assertEquals(2010f, resultString, 0.0f);

        // 4. Verify that an unsupported type triggers an IllegalArgumentException
        try {
            YearConversions.toFloat(new Object(), converter);
            fail("Expected IllegalArgumentException for unsupported input type");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
