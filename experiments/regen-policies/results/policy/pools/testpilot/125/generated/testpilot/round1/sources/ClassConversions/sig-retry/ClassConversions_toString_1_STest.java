package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ClassConversions#toString(Object, Converter)}.
 *
 * The {@code ClassConversions.toString} method is intended to convert a {@code Class}
 * instance to its {@code String} representation (normally the fully‑qualified class name).
 * The original test passed an {@code Integer} instance, which caused a
 * {@code ClassCastException} because the implementation casts the source object to
 * {@code Class}. This fixed version supplies a real {@code Class} object and verifies
 * the expected behaviour both with and without a {@code Converter}.
 */
public class ClassConversions_toString_1_STest {

    @Test
    public void testToString() {
        // 1. When no Converter is supplied the method should fall back to Class.toString()
        Class<?> clazz = Integer.class;
        String defaultResult = ClassConversions.toString(clazz, null);
        assertEquals("java.lang.Integer", defaultResult);

        // 2. When a Converter is supplied the method must delegate to it
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define the mock behaviour: whatever the input, return a fixed string
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenReturn("converted-by-mock");

        String delegatedResult = ClassConversions.toString(clazz, mockConverter);
        assertEquals("converted-by-mock", delegatedResult);

        // Verify that the mock was called exactly once with the correct target type
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(clazz, String.class);

        // 3. A null source value should result in null, regardless of the Converter
        String nullResult = ClassConversions.toString(null, mockConverter);
        assertNull(nullResult);
    }
}
