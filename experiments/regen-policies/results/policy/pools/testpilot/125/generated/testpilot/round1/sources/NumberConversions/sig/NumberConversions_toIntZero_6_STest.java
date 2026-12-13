package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toIntZero(Object, Converter)}.
 */
public class NumberConversions_toIntZero_6_STest {

    @Test
    public void testToIntZero() {
        // 1. Null input should return 0
        assertEquals(0, NumberConversions.toIntZero(null, null));

        // 2. Direct numeric types
        assertEquals(123, NumberConversions.toIntZero(123, null));
        assertEquals(456, NumberConversions.toIntZero(456L, null));
        assertEquals(78, NumberConversions.toIntZero(78.9, null)); // double truncated

        // 3. String representations of numbers
        assertEquals(55, NumberConversions.toIntZero("55", null));
        assertEquals(-12, NumberConversions.toIntZero("-12", null));

        // 4. Non‑numeric string should fall back to 0
        assertEquals(0, NumberConversions.toIntZero("not a number", null));

        // 5. Boolean values – true => 1, false => 0 (as per typical conversion rules)
        assertEquals(1, NumberConversions.toIntZero(Boolean.TRUE, null));
        assertEquals(0, NumberConversions.toIntZero(Boolean.FALSE, null));

        // 6. Use a custom Converter for an unknown type
        class CustomType { }
        CustomType custom = new CustomType();

        // Mock a Converter that knows how to turn CustomType into Integer 42
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, Integer.class)).thenReturn(42);

        // The method should delegate to the converter and return the converted value
        assertEquals(42, NumberConversions.toIntZero(custom, mockConverter));

        // Verify that the mock was actually called
        Mockito.verify(mockConverter).convert(custom, Integer.class);

        // 7. If the converter returns null, the method should still return 0
        Mockito.when(mockConverter.convert(custom, Integer.class)).thenReturn(null);
        assertEquals(0, NumberConversions.toIntZero(custom, mockConverter));
    }
}
