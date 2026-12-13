package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toLong(Object, Converter)}.
 */
public class StringConversions_toLong_5_STest {

    @Test
    public void testToLong() {
        // 1. Convert a numeric String – should be parsed to a Long.
        Long fromString = StringConversions.toLong("12345", null);
        assertEquals(Long.valueOf(12345L), fromString);

        // 2. Convert an Integer – should be widened to a Long.
        Long fromInteger = StringConversions.toLong(Integer.valueOf(7), null);
        assertEquals(Long.valueOf(7L), fromInteger);

        // 3. Convert a null source – should return null.
        assertNull(StringConversions.toLong(null, null));

        // 4. Use a custom Converter for a type that StringConversions does not handle directly.
        class CustomType {}
        CustomType custom = new CustomType();

        // Create a mock Converter that returns a specific Long for the custom type,
        // and returns null for any other conversion request.
        Converter mockConverter = Mockito.mock(Converter.class);
        // specific stub – note the argument order matches Converter.convert(Object, Class<T>)
        Mockito.when(mockConverter.convert(Mockito.eq(custom), Mockito.eq(Long.class)))
               .thenReturn(Long.valueOf(99L));
        // default behaviour for other inputs
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenReturn(null);

        Long fromCustom = StringConversions.toLong(custom, mockConverter);
        assertEquals(Long.valueOf(99L), fromCustom);

        // Verify that the mock Converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter).convert(custom, Long.class);
    }
}
