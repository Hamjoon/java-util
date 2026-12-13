package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test attempted to pass a {@code String} which caused a
 * {@code ClassCastException} because {@code YearConversions.toAtomicLong}
 * expects a {@code Year} or a {@code Number}.  This fixed version uses
 * appropriate input types and verifies that the {@code Converter} is not
 * invoked for those cases.
 */
public class YearConversions_toAtomicLong_5_STest {

    @Test
    public void testToAtomicLong() {
        // Create a mock Converter – it should never be called for the supported inputs.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert a java.time.Year instance.
        Year year2022 = Year.of(2022);
        AtomicLong fromYear = YearConversions.toAtomicLong(year2022, converter);
        assertNotNull("Result should not be null for a valid Year", fromYear);
        assertEquals("AtomicLong should contain the Year value", 2022L, fromYear.get());

        // 2. Convert a Number (Integer) directly – the method should handle Numbers without delegating to the Converter.
        AtomicLong fromInteger = YearConversions.toAtomicLong(Integer.valueOf(1999), converter);
        assertNotNull("Result should not be null for a valid Integer", fromInteger);
        assertEquals("AtomicLong should contain the integer value as long", 1999L, fromInteger.get());

        // Verify that the mock converter was never used.
        Mockito.verifyNoInteractions(converter);

        // 3. Null input should result in null output (no conversion attempted).
        assertNull("Result should be null when the source object is null",
                YearConversions.toAtomicLong(null, converter));
    }
}
