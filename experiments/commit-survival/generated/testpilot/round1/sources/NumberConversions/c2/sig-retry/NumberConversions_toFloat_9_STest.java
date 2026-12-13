package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toFloat(Object, Converter)}.
 */
public class NumberConversions_toFloat_9_STest {

    @Test
    public void testToFloat() {
        // 1. null input should yield 0.0f (default for primitive float) when a Converter is supplied
        @SuppressWarnings("unchecked")
        Converter mockConverterForNull = Mockito.mock(Converter.class);
        Mockito.when(mockConverterForNull.convert(null, Float.class)).thenReturn(0.0f);
        assertEquals(0.0f, NumberConversions.toFloat(null, mockConverterForNull), 0.0f);
        Mockito.verify(mockConverterForNull).convert(null, Float.class);

        // 2. Direct Number conversion – Integer
        Integer intVal = 42;
        assertEquals(42.0f, NumberConversions.toFloat(intVal, null), 0.0f);

        // 3. Direct Number conversion – Double
        Double dblVal = 3.14159;
        assertEquals(3.14159f, NumberConversions.toFloat(dblVal, null), 0.0f);

        // 4. String conversion
        String strVal = "2.5";
        assertEquals(2.5f, NumberConversions.toFloat(strVal, null), 0.0f);

        // 5. Use a custom Converter for an unsupported type
        class Custom {}
        Custom custom = new Custom();

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the mock is asked to convert the custom object to Float, return 9.99f
        Mockito.when(mockConverter.convert(custom, Float.class)).thenReturn(9.99f);

        assertEquals(9.99f, NumberConversions.toFloat(custom, mockConverter), 0.0f);
        // Verify that the converter was indeed invoked
        Mockito.verify(mockConverter).convert(custom, Float.class);

        // 6. When no converter is supplied and the type is unsupported, an IllegalArgumentException is thrown
        Object unsupported = new Object();
        try {
            NumberConversions.toFloat(unsupported, null);
            fail("Expected IllegalArgumentException for unsupported type without a Converter");
        } catch (IllegalArgumentException e) {
            // Expected – optionally assert the message contains the class name
            assertThat(e.getMessage(), containsString(unsupported.getClass().getName()));
        }
    }
}
