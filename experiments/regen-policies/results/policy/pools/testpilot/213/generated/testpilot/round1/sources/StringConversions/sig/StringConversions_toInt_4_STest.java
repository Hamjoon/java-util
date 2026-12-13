package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toInt(Object, Converter)}.
 */
public class StringConversions_toInt_4_STest {

    @Test
    public void testToInt() {
        // 1. Null input should return null (no conversion performed)
        assertNull(StringConversions.toInt(null, null));

        // 2. Direct Integer input should be returned unchanged
        Integer original = 42;
        assertEquals(original, StringConversions.toInt(original, null));

        // 3. Numeric String should be parsed to Integer
        assertEquals(Integer.valueOf(123), StringConversions.toInt("123", null));

        // 4. When a custom Converter is supplied, it should be used for non‑numeric values
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define behaviour: converting the string "abc" to Integer yields 999
        Mockito.when(mockConverter.convert("abc", Integer.class)).thenReturn(999);
        Integer converted = StringConversions.toInt("abc", mockConverter);
        assertEquals(Integer.valueOf(999), converted);
        // Verify that the converter was actually invoked
        Mockito.verify(mockConverter).convert("abc", Integer.class);
    }
}
