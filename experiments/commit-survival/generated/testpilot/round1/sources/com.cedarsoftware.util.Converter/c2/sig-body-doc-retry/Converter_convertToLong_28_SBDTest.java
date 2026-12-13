package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converter_convertToLong_28_SBDTest {

    @Test
    public void testConvertToLong() {
        // null input should return null
        assertNull(Converter.convertToLong(null));

        // Integer to Long conversion
        assertEquals(Long.valueOf(42L), Converter.convertToLong(Integer.valueOf(42)));

        // Long to Long conversion (identity)
        assertEquals(Long.valueOf(123L), Converter.convertToLong(Long.valueOf(123L)));

        // Double to Long conversion (truncates toward zero)
        assertEquals(Long.valueOf(3L), Converter.convertToLong(Double.valueOf(3.14)));

        // String numeric to Long conversion
        assertEquals(Long.valueOf(456L), Converter.convertToLong("456"));

        // Invalid numeric string should result in IllegalArgumentException
        try {
            Converter.convertToLong("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException e) {
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}
