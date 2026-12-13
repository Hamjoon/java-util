package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.Year;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toBigDecimal(Object, Converter)}.
 *
 * The current implementation of {@code YearConversions.toBigDecimal} only supports
 * conversion from {@link java.time.Year} instances. Supplying any other type results
 * in a {@link ClassCastException}. This test class verifies the correct behaviour
 * for supported and unsupported inputs.
 */
public class YearConversions_toBigDecimal_10_STest {

    @Test
    public void testToBigDecimalFromYear() {
        // Arrange – a mock Converter (not used by the current implementation but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert a java.time.Year instance
        Year year = Year.of(2023);
        BigDecimal result = YearConversions.toBigDecimal(year, mockConverter);

        // Assert – the numeric value of the year is returned as a BigDecimal
        assertEquals("Year should be converted to its numeric value as BigDecimal",
                new BigDecimal(2023), result);
    }

    @Test
    public void testToBigDecimalFromNull() {
        Converter mockConverter = Mockito.mock(Converter.class);
        assertNull("Null input should result in null output",
                YearConversions.toBigDecimal(null, mockConverter));
    }

    @Test
    public void testToBigDecimalFromUnsupportedTypes() {
        Converter mockConverter = Mockito.mock(Converter.class);

        // Integer – not supported, should throw ClassCastException
        try {
            YearConversions.toBigDecimal(Integer.valueOf(1999), mockConverter);
            fail("Expected ClassCastException when converting Integer");
        } catch (ClassCastException expected) {
            // expected behaviour
        }

        // String – not supported, should throw ClassCastException
        try {
            YearConversions.toBigDecimal("2005", mockConverter);
            fail("Expected ClassCastException when converting String");
        } catch (ClassCastException expected) {
            // expected behaviour
        }
    }
}
