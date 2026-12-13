package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link YearConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test passed raw {@code Integer} and {@code String} values directly to the
 * conversion method, which internally casts the source to {@code java.time.Year}. This caused a
 * {@code ClassCastException}. The corrected test now supplies proper {@code Year} instances,
 * using {@code Year.of(...)} for numeric values and {@code Year.parse(...)} for string values.
 */
public class YearConversions_toAtomicLong_5_STest {

    @Test
    public void testToAtomicLong() {
        // Integer input – convert to Year first
        Year intYear = Year.of(2023);
        AtomicLong fromIntYear = YearConversions.toAtomicLong(intYear, null);
        assertNotNull("Conversion from Integer (as Year) should not be null", fromIntYear);
        assertEquals("Integer conversion failed", 2023L, fromIntYear.get());

        // String input – parse to Year first
        Year stringYear = Year.parse("1999");
        AtomicLong fromStringYear = YearConversions.toAtomicLong(stringYear, null);
        assertNotNull("Conversion from String (as Year) should not be null", fromStringYear);
        assertEquals("String conversion failed", 1999L, fromStringYear.get());

        // java.time.Year input – direct conversion
        Year yearObj = Year.of(2005);
        AtomicLong fromYear = YearConversions.toAtomicLong(yearObj, null);
        assertNotNull("Conversion from java.time.Year should not be null", fromYear);
        assertEquals("Year conversion failed", 2005L, fromYear.get());

        // Null input should return null (no exception)
        assertNull("Conversion of null should return null", YearConversions.toAtomicLong(null, null));

        // Verify that a mock Converter does not affect the conversion
        Converter mockConverter = Mockito.mock(Converter.class);
        Year mockYear = Year.of(2021);
        AtomicLong fromMock = YearConversions.toAtomicLong(mockYear, mockConverter);
        assertNotNull("Conversion with mock Converter should not be null", fromMock);
        assertEquals("Conversion with mock Converter failed", 2021L, fromMock.get());
    }
}
