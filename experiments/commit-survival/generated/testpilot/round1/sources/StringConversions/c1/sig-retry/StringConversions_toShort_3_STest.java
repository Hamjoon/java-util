package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toShort(Object, Converter)}.
 */
public class StringConversions_toShort_3_STest {

    @Test
    public void testToShort() {
        // --------------------------------------------------------------------
        // 1. Null input should return 0 (the default short value) as per implementation
        // --------------------------------------------------------------------
        assertEquals("null source should produce Short 0", Short.valueOf((short) 0),
                StringConversions.toShort(null, null));

        // --------------------------------------------------------------------
        // 2. Direct Number conversion (no Converter required)
        // --------------------------------------------------------------------
        assertEquals("Integer 12 → Short 12", Short.valueOf((short) 12),
                StringConversions.toShort(12, null));
        assertEquals("Long 12345 → Short 12345 (truncated to short range)", Short.valueOf((short) 12345),
                StringConversions.toShort(12345L, null));
        assertEquals("Byte -8 → Short -8", Short.valueOf((short) -8),
                StringConversions.toShort((byte) -8, null));

        // --------------------------------------------------------------------
        // 3. String conversion (numeric strings)
        // --------------------------------------------------------------------
        assertEquals("String \"123\" → Short 123", Short.valueOf((short) 123),
                StringConversions.toShort("123", null));
        assertEquals("String \" 45 \" (with whitespace) → Short 45", Short.valueOf((short) 45),
                StringConversions.toShort(" 45 ", null));

        // --------------------------------------------------------------------
        // 4. Invalid numeric string should throw NumberFormatException
        // --------------------------------------------------------------------
        try {
            StringConversions.toShort("not-a-number", null);
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException ignored) {
            // expected
        }

        // --------------------------------------------------------------------
        // 5. Delegation to a Converter for non‑numeric objects
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);

        // a) Converter is asked to convert a numeric string when it is supplied
        Mockito.when(mockConverter.convert("99", Short.class)).thenReturn(Short.valueOf((short) 99));
        assertEquals("Converter should handle String \"99\" → Short 99",
                Short.valueOf((short) 99), StringConversions.toShort("99", mockConverter));

        // b) Converter is asked to convert an arbitrary object
        Object customObj = new Object();
        Mockito.when(mockConverter.convert(customObj, Short.class)).thenReturn(Short.valueOf((short) 77));
        assertEquals("Converter should handle custom object → Short 77",
                Short.valueOf((short) 77), StringConversions.toShort(customObj, mockConverter));

        // Verify that the mock was called exactly as expected
        Mockito.verify(mockConverter).convert("99", Short.class);
        Mockito.verify(mockConverter).convert(customObj, Short.class);
    }
}
