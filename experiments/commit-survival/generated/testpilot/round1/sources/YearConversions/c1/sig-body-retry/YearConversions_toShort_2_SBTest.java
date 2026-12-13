package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Year;

/**
 * Tests for {@link YearConversions#toShort(Object, Converter)}.
 */
public class YearConversions_toShort_2_SBTest {

    @Test
    public void testToShort() {
        // Create a mock Converter that knows how to turn a String into a java.time.Year.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("2022"), Mockito.eq(Year.class)))
               .thenReturn(Year.of(2022));

        // 1. Direct numeric conversion – the method should simply cast the int to short.
        assertEquals((short) 12345, YearConversions.toShort(12345, mockConverter));

        // 2. String conversion via the mocked Converter – the mock returns a Year,
        //    which is then converted to its int value and cast to short.
        assertEquals((short) 2022, YearConversions.toShort("2022", mockConverter));

        // 3. Null input – YearConversions delegates to toInt, which returns 0 for null.
        //    The short cast of 0 is still 0.
        assertEquals((short) 0, YearConversions.toShort(null, mockConverter));
    }
}
