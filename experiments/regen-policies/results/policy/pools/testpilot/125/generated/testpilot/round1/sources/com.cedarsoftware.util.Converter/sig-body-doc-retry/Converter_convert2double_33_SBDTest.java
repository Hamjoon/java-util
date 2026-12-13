package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Converter#convert2double(Object)}.
 */
public class Converter_convert2double_33_SBDTest {

    @Test
    public void testConvert2double() throws Exception {
        // 1. Null input must return the constant zero value.
        assertEquals(CommonValues.DOUBLE_ZERO, Converter.convert2double(null), 0.0);

        // 2. For non‑null input the method should delegate to the static Converter instance.
        //    Replace the private static final 'instance' field with a Mockito mock.
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);

        // Remove the final modifier so we can replace the value.
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(instanceField, instanceField.getModifiers() & ~Modifier.FINAL);

        Object originalInstance = instanceField.get(null);   // preserve original

        try {
            Converter mockConverter = Mockito.mock(Converter.class);
            // Whatever the input, the mock will return 42.0 when asked to convert to double.
            Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(double.class)))
                   .thenReturn(42.0);

            // Inject the mock.
            instanceField.set(null, mockConverter);

            // Invoke the static method with a dummy argument.
            double converted = Converter.convert2double("any value");

            // Verify that the delegation worked and the expected value is returned.
            assertEquals(42.0, converted, 0.0);
        } finally {
            // Restore the original static instance to avoid side‑effects for other tests.
            instanceField.set(null, originalInstance);
        }
    }
}
