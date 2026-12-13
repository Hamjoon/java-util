package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Fixed version of the test that works even when the {@code Converter.instance}
 * field is declared {@code static final}. The test removes the {@code final}
 * modifier via reflection before injecting the Mockito mock.
 */
public class Converter_convert2byte_22_SBTest {

    @Test
    public void testConvert2byte() throws Exception {
        // -----------------------------------------------------------------
        // 1) Obtain the private static "instance" field inside Converter
        // -----------------------------------------------------------------
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);

        // The field is likely declared "static final".  In order to replace its
        // value we must clear the FINAL flag first.
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(instanceField, instanceField.getModifiers() & ~Modifier.FINAL);

        // Keep a reference to the original instance so we can restore it later.
        Object originalInstance = instanceField.get(null);

        // -----------------------------------------------------------------
        // 2) Create a Mockito mock for Converter and inject it
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        instanceField.set(null, mockConverter);

        try {
            // -----------------------------------------------------------------
            // 1) Non‑null argument – should delegate to instance.convert(...)
            // -----------------------------------------------------------------
            // Define mock behaviour: any input converted to byte returns 7
            Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(byte.class)))
                   .thenReturn((byte) 7);

            byte result = Converter.convert2byte("any value");
            assertEquals("Non‑null conversion should return the mocked byte value", 7, result);

            // Verify that the mock was called exactly once with the correct arguments
            Mockito.verify(mockConverter, Mockito.times(1))
                   .convert("any value", byte.class);

            // Reset interactions before the next part of the test
            Mockito.reset(mockConverter);

            // -----------------------------------------------------------------
            // 2) Null argument – should return 0 and never call instance.convert(...)
            // -----------------------------------------------------------------
            byte nullResult = Converter.convert2byte(null);
            assertEquals("Null conversion should return 0", 0, nullResult);

            // Ensure that convert was never invoked for a null argument
            Mockito.verify(mockConverter, Mockito.never())
                   .convert(Mockito.any(), Mockito.any());

        } finally {
            // -----------------------------------------------------------------
            // 3) Restore the original static instance to avoid side‑effects for other tests
            // -----------------------------------------------------------------
            instanceField.set(null, originalInstance);
        }
    }
}
