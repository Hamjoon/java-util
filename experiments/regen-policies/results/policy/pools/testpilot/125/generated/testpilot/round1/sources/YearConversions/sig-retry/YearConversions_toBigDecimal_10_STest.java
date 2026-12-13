package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toBigDecimal(Object, Converter)}.
 */
public class YearConversions_toBigDecimal_10_STest {

    @Test
    public void testToBigDecimal() {
        // 1. Direct conversion from a Year instance – should yield the year value as a BigDecimal.
        Year year = Year.of(2021);
        BigDecimal fromYear = YearConversions.toBigDecimal(year, null);
        assertEquals("Year should be converted to its numeric value",
                     BigDecimal.valueOf(2021), fromYear);

        // 2. Null input – the method should return null rather than throwing.
        assertNull("Null input must produce null output",
                   YearConversions.toBigDecimal(null, null));

        // 3. Non‑Year input – the method should delegate to the supplied Converter.
        //    We mock a Converter that knows how to turn an Integer into a Year.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(1999, Year.class)).thenReturn(Year.of(1999));

        BigDecimal fromInt = YearConversions.toBigDecimal(1999, mockConverter);
        assertEquals("Converted Integer should become the corresponding Year value",
                     BigDecimal.valueOf(1999), fromInt);

        // Verify that the mock was actually invoked with the correct arguments.
        Mockito.verify(mockConverter).convert(1999, Year.class);
    }
}
