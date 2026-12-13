package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toBoolean(Object, Converter)}.
 */
public class StringConversions_toBoolean_11_STest {

    @Test
    public void testToBoolean() {
        // 1. Null input should return null (no conversion possible)
        assertNull(StringConversions.toBoolean(null, null));

        // 2. Direct Boolean values are returned unchanged
        assertEquals(Boolean.TRUE, StringConversions.toBoolean(Boolean.TRUE, null));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean(Boolean.FALSE, null));

        // 3. String values – case‑insensitive handling of "true"/"false"
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("true", null));
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("TRUE", null));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("false", null));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("FALSE", null));

        // 4. Numeric values – zero is false, any non‑zero is true
        assertEquals(Boolean.FALSE, StringConversions.toBoolean(Integer.valueOf(0), null));
        assertEquals(Boolean.TRUE,  StringConversions.toBoolean(Integer.valueOf(1), null));
        assertEquals(Boolean.TRUE,  StringConversions.toBoolean(Long.valueOf(-42L), null));
        assertEquals(Boolean.TRUE,  StringConversions.toBoolean(Double.valueOf(0.0001), null));

        // 5. Unrecognised strings should yield null (no boolean representation)
        assertNull(StringConversions.toBoolean("maybe", null));
        assertNull(StringConversions.toBoolean("yes", null));   // not a standard true/false token

        // 6. Delegation to a supplied Converter for an unknown type
        Object custom = new Object();

        // Converter is a raw type in this library, so we mock it as such
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, Boolean.class)).thenReturn(Boolean.TRUE);

        Boolean result = StringConversions.toBoolean(custom, mockConverter);
        assertEquals(Boolean.TRUE, result);
        Mockito.verify(mockConverter).convert(custom, Boolean.class);
    }
}
