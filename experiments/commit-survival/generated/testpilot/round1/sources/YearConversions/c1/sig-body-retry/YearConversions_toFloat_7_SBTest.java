package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Year;

/**
 * Tests for {@link YearConversions#toFloat(Object, Converter)}.
 */
public class YearConversions_toFloat_7_SBTest {

    @Test
    public void testToFloat() {
        // ----- case 1: a String that can be converted to a Year via the Converter -----
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the Converter turning the String "2021" into a java.time.Year instance
        Mockito.when(mockConverter.convert("2021", Year.class)).thenReturn(Year.of(2021));
        float fromString = YearConversions.toFloat("2021", mockConverter);
        assertEquals("String input should be converted to the same numeric float value", 2021f, fromString, 0.0f);

        // ----- case 2: an Integer value passed directly (no Converter needed) -----
        float fromInteger = YearConversions.toFloat(1999, null);
        assertEquals("Integer input should be returned as a float with the same value", 1999f, fromInteger, 0.0f);
    }
}
