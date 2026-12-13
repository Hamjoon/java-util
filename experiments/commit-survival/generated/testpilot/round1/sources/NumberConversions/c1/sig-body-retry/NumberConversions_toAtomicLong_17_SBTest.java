package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link NumberConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test expected the {@link Converter} to be invoked when converting a {@link String},
 * but the actual implementation parses the {@link String} directly and does not delegate to the
 * converter. This test now reflects the real behaviour:
 * <ul>
 *   <li>When a {@link Number} is supplied, the value is taken directly.</li>
 *   <li>When a {@link String} is supplied, the method parses the string to a {@code long}.</li>
 *   <li>If a {@link Converter} is supplied it is only used for non‑numeric, non‑string inputs;
 *       for a {@link String} it is ignored.</li>
 * </ul>
 */
public class NumberConversions_toAtomicLong_17_SBTest {

    @Test
    public void testToAtomicLong() {
        // 1. Direct numeric conversion without a Converter
        AtomicLong fromLong = NumberConversions.toAtomicLong(456L, null);
        assertNotNull("Result should not be null", fromLong);
        assertEquals("AtomicLong should contain the original long value", 456L, fromLong.get());

        // 2. Conversion of a String (parses the string directly, no Converter needed)
        AtomicLong fromString = NumberConversions.toAtomicLong("123", null);
        assertNotNull("Result should not be null when converting a String", fromString);
        assertEquals("AtomicLong should contain the parsed long value", 123L, fromString.get());

        // 3. Ensure that providing a Converter does not affect String conversion
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong fromStringWithConverter = NumberConversions.toAtomicLong("123", mockConverter);
        assertNotNull("Result should not be null when a Converter is supplied", fromStringWithConverter);
        assertEquals("AtomicLong should still contain the parsed long value", 123L, fromStringWithConverter.get());

        // The mock should not have been interacted with because the method parses the String itself
        Mockito.verifyNoInteractions(mockConverter);
    }
}
