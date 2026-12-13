package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toAtomicLong(Object, Converter)}.
 */
public class StringConversions_toAtomicLong_10_STest {

    @Test
    public void testToAtomicLong() {
        // Create a mock Converter – the method under test should not need it for the
        // exercised code paths, but we provide a harmless stub anyway.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(AtomicLong.class))).thenReturn(null);

        // 1. Null input should yield an AtomicLong with value 0 (the current implementation's behaviour).
        AtomicLong nullResult = StringConversions.toAtomicLong(null, converter);
        assertNotNull("Null input should return a non‑null AtomicLong", nullResult);
        assertEquals("AtomicLong value for null input should be 0", 0L, nullResult.get());

        // 2. Passing an AtomicLong should return the same instance (no conversion).
        AtomicLong original = new AtomicLong(42L);
        assertSame("AtomicLong instance should be returned unchanged", original,
                StringConversions.toAtomicLong(original, converter));

        // 3. A Number (Long) should be converted to a new AtomicLong with the same value.
        AtomicLong fromLong = StringConversions.toAtomicLong(Long.valueOf(99L), converter);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("AtomicLong value should match Long input", 99L, fromLong.get());

        // 4. A numeric String should be parsed and wrapped in an AtomicLong.
        AtomicLong fromString = StringConversions.toAtomicLong("12345", converter);
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicLong value should match numeric String", 12345L, fromString.get());

        // 5. Whitespace around a numeric String should be ignored.
        AtomicLong fromStringWs = StringConversions.toAtomicLong("  777  ", converter);
        assertNotNull("Conversion from whitespace‑padded String should not be null", fromStringWs);
        assertEquals("AtomicLong value should ignore surrounding whitespace", 777L, fromStringWs.get());

        // 6. A non‑numeric String should cause a NumberFormatException.
        try {
            StringConversions.toAtomicLong("notANumber", converter);
            fail("Expected NumberFormatException for non‑numeric input");
        } catch (NumberFormatException expected) {
            // Expected path – test passes.
        }
    }
}
