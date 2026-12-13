package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toInt(Object, Converter)}.
 */
public class YearConversions_toInt_3_STest {

    @Test
    public void testToInt() {
        // direct Integer – should be returned unchanged
        assertEquals(2020, YearConversions.toInt(Integer.valueOf(2020), null));

        // String that can be parsed as a year
        assertEquals(1999, YearConversions.toInt("1999", null));

        // java.time.Year instance – should yield its int value
        assertEquals(2005, YearConversions.toInt(java.time.Year.of(2005), null));

        // null input – defined contract returns 0
        assertEquals(0, YearConversions.toInt(null, null));

        // When the object cannot be handled directly, the supplied Converter should be used.
        // We mock a Converter that knows how to turn the string "custom" into the int 2010.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("custom", Integer.class)).thenReturn(2010);
        assertEquals(2010, YearConversions.toInt("custom", mockConverter));
    }
}
