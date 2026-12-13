package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toAtomicInteger(Object, Converter)}.
 */
public class YearConversions_toAtomicInteger_4_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. Direct conversion from Number
        AtomicInteger fromNumber = YearConversions.toAtomicInteger(2021, null);
        assertNotNull("Result should not be null for Number input", fromNumber);
        assertEquals("AtomicInteger value should match the Number input", 2021, fromNumber.intValue());

        // 2. Direct conversion from java.time.Year
        AtomicInteger fromYear = YearConversions.toAtomicInteger(Year.of(2022), null);
        assertNotNull("Result should not be null for Year input", fromYear);
        assertEquals("AtomicInteger value should match the Year input", 2022, fromYear.intValue());

        // 3. Direct conversion from String (numeric)
        AtomicInteger fromString = YearConversions.toAtomicInteger("2023", null);
        assertNotNull("Result should not be null for numeric String input", fromString);
        assertEquals("AtomicInteger value should match the parsed String input", 2023, fromString.intValue());

        // 4. Fallback to supplied Converter for an unknown type
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicInteger expected = new AtomicInteger(1999);
        Mockito.when(mockConverter.convert(unknown, AtomicInteger.class)).thenReturn(expected);

        AtomicInteger fromUnknown = YearConversions.toAtomicInteger(unknown, mockConverter);
        assertNotNull("Result should not be null for unknown type when using Converter", fromUnknown);
        assertSame("Result should be the instance returned by the mock Converter", expected, fromUnknown);
    }
}
