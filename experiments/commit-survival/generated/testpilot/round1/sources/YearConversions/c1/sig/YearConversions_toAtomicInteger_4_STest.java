package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toAtomicInteger(Object, Converter)}.
 */
public class YearConversions_toAtomicInteger_4_STest {

    @Test
    public void testToAtomicInteger() {
        // Mock a Converter – it will only be used for the fallback case.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input should return null.
        assertNull("Null source must produce null", YearConversions.toAtomicInteger(null, converter));

        // 2. java.time.Year should be converted to its int value.
        Year year = Year.of(2021);
        AtomicInteger fromYear = YearConversions.toAtomicInteger(year, converter);
        assertNotNull("Conversion from Year must not be null", fromYear);
        assertEquals("Year value should be transferred to AtomicInteger", 2021, fromYear.get());

        // 3. Integer should be wrapped directly.
        Integer intValue = 42;
        AtomicInteger fromInt = YearConversions.toAtomicInteger(intValue, converter);
        assertNotNull("Conversion from Integer must not be null", fromInt);
        assertEquals("Integer value should be transferred to AtomicInteger", 42, fromInt.get());

        // 4. String containing a parsable integer should be converted.
        String stringValue = "1999";
        AtomicInteger fromString = YearConversions.toAtomicInteger(stringValue, converter);
        assertNotNull("Conversion from String must not be null", fromString);
        assertEquals("String numeric value should be transferred to AtomicInteger", 1999, fromString.get());

        // 5. Fallback – when the source type is unknown, the Converter should be invoked.
        Object unknown = new Object();
        AtomicInteger expectedFallback = new AtomicInteger(777);
        Mockito.when(converter.convertIfNecessary(unknown, AtomicInteger.class)).thenReturn(expectedFallback);

        AtomicInteger fromUnknown = YearConversions.toAtomicInteger(unknown, converter);
        assertSame("Fallback conversion should return the instance supplied by the Converter",
                expectedFallback, fromUnknown);
        Mockito.verify(converter).convertIfNecessary(unknown, AtomicInteger.class);
    }
}
