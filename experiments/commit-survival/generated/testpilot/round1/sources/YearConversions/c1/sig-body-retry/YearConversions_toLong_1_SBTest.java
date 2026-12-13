package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Year;

/**
 * Tests for {@link YearConversions#toLong(Object, Converter)}.
 */
public class YearConversions_toLong_1_SBTest {

    @Test
    public void testToLong() {
        // direct numeric values – no converter needed
        assertEquals(2021L, YearConversions.toLong(2021, null));
        assertEquals(2022L, YearConversions.toLong(2022L, null));

        // numeric string – should be parsed to a long
        assertEquals(2023L, YearConversions.toLong("2023", null));

        // an object that the built‑in conversion cannot handle – delegate to the supplied Converter
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // YearConversions ultimately asks the Converter for a java.time.Year instance
        Mockito.when(mockConverter.convert(unknown, Year.class)).thenReturn(Year.of(1999));
        assertEquals(1999L, YearConversions.toLong(unknown, mockConverter));
    }
}
