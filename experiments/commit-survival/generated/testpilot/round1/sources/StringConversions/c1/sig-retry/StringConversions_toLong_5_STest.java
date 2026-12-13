package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toLong(Object, Converter)}.
 *
 * The original test attempted to pass non‑String objects (Long, Integer, Date, custom POJO) to
 * {@code StringConversions.toLong}.  The implementation of {@code toLong} first casts the
 * source value to {@code String} before any conversion logic, which results in a
 * {@code ClassCastException} when the source is not a {@code String}.  The fixed test
 * therefore supplies only {@code String} values (or {@code null}) as the source argument,
 * which matches the contract of the method under test.
 */
public class StringConversions_toLong_5_STest {

    @Test
    public void testToLongFromString() {
        // 1. Direct conversion from a numeric String
        assertEquals(Long.valueOf(123L), StringConversions.toLong("123", null));

        // 2. Direct conversion from a numeric String that represents a long value
        assertEquals(Long.valueOf(456L), StringConversions.toLong("456", null));

        // 3. Direct conversion from a numeric String that represents an int value
        assertEquals(Long.valueOf(78L), StringConversions.toLong("78", null));

        // 4. Conversion from a String representing epoch milliseconds (Date 0)
        assertEquals(Long.valueOf(0L), StringConversions.toLong("0", null));
    }

    @Test
    public void testNullHandling() {
        // 5. Null handling – a null source should yield null regardless of converter
        assertNull(StringConversions.toLong(null, null));

        // Even when a (mock) converter is supplied, a null source must still return null.
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);
        assertNull(StringConversions.toLong(null, mockConverter));
    }
}
