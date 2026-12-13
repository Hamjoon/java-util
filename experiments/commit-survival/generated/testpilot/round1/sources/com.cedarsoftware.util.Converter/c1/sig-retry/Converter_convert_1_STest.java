package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convert(Object, Class)}.
 * The test covers a few typical conversion scenarios:
 * <ul>
 *   <li>String → Integer</li>
 *   <li>Integer → String</li>
 *   <li>String → Boolean</li>
 *   <li>Null handling</li>
 * </ul>
 */
public class Converter_convert_1_STest {

    @Test
    public void testConvert() {
        // 1. String to Integer
        Integer intFromString = Converter.convert("123", Integer.class);
        assertEquals("String \"123\" should convert to Integer 123", Integer.valueOf(123), intFromString);

        // 2. Integer to String
        String stringFromInt = Converter.convert(456, String.class);
        assertEquals("Integer 456 should convert to String \"456\"", "456", stringFromInt);

        // 3. String to Boolean (case‑insensitive)
        Boolean boolFromString = Converter.convert("TrUe", Boolean.class);
        assertTrue("String \"TrUe\" should convert to Boolean true", boolFromString);

        // 4. Null handling – converting null should throw IllegalArgumentException for unsupported target types
        assertThrows("Converting null to an unsupported target type should throw IllegalArgumentException",
                IllegalArgumentException.class,
                () -> Converter.convert(null, Object.class));

        // 5. Verify that converting a value to its own type returns the same instance (or an equal value)
        String original = "same";
        String sameResult = Converter.convert(original, String.class);
        // For immutable types the instance may be the same; we only require equality.
        assertEquals("Converting a value to its own type should be equal to the original", original, sameResult);
    }
}
