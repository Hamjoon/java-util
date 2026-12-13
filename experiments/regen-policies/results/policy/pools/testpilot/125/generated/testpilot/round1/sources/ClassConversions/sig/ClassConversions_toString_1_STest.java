package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ClassConversions#toString(Object, Converter)}.
 */
public class ClassConversions_toString_1_STest {

    @Test
    public void testToString() {
        // 1. When no Converter is supplied the method should fall back to Object.toString()
        Integer intValue = 42;
        String defaultResult = ClassConversions.toString(intValue, null);
        assertEquals("42", defaultResult);

        // 2. When a Converter is supplied the method must delegate to it
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define the mock behaviour: whatever the input, return a fixed string
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenReturn("converted-by-mock");

        Object someObject = new Object();
        String delegatedResult = ClassConversions.toString(someObject, mockConverter);
        assertEquals("converted-by-mock", delegatedResult);

        // Verify that the mock was called exactly once with the correct target type
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(someObject, String.class);

        // 3. A null source value should result in null, regardless of the Converter
        String nullResult = ClassConversions.toString(null, mockConverter);
        assertNull(nullResult);
    }
}
