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

        // 3. String representations (case‑insensitive, common synonyms)
        assertTrue(StringConversions.toBoolean("true", null));
        assertTrue(StringConversions.toBoolean("TRUE", null));
        assertTrue(StringConversions.toBoolean("yes", null));
        assertTrue(StringConversions.toBoolean("1", null));
        assertTrue(StringConversions.toBoolean("on", null));

        assertFalse(StringConversions.toBoolean("false", null));
        assertFalse(StringConversions.toBoolean("FALSE", null));
        assertFalse(StringConversions.toBoolean("no", null));
        assertFalse(StringConversions.toBoolean("0", null));
        assertFalse(StringConversions.toBoolean("off", null));

        // 4. Numeric values – zero is false, any other number is true
        assertFalse(StringConversions.toBoolean(Integer.valueOf(0), null));
        assertTrue(StringConversions.toBoolean(Integer.valueOf(42), null));
        assertFalse(StringConversions.toBoolean(Long.valueOf(0L), null));
        assertTrue(StringConversions.toBoolean(Long.valueOf(-7L), null));
        assertFalse(StringConversions.toBoolean(Double.valueOf(0.0), null));
        assertTrue(StringConversions.toBoolean(Double.valueOf(3.14), null));

        // 5. Objects that are not directly convertible – the supplied Converter should be used.
        // Create a dummy object and a mock Converter that returns Boolean.TRUE for it.
        Object dummy = new Object();
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // Note: Converter's signature is <T> T convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert(dummy, Boolean.class)).thenReturn(Boolean.TRUE);

        // The method should delegate to the mock and return the value supplied by it.
        assertTrue(StringConversions.toBoolean(dummy, mockConverter));

        // Verify that the mock was indeed called once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dummy, Boolean.class);
    }
}
