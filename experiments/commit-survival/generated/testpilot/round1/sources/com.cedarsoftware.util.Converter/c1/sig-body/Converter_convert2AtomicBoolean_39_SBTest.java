package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class Converter_convert2AtomicBoolean_39_SBTest {

    @Test
    public void testConvert2AtomicBoolean() throws Exception {
        // Preserve the original Converter.instance field so we can restore it after the test
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);

        try {
            // Create a mock Converter that knows how to convert to AtomicBoolean
            Converter mockConverter = Mockito.mock(Converter.class);
            Mockito.when(mockConverter.convert(Mockito.any(),
                    Mockito.eq(AtomicBoolean.class)))
                    .thenAnswer(invocation -> {
                        Object from = invocation.getArgument(0);
                        // Simple conversion logic for the purpose of the test
                        boolean value = Boolean.parseBoolean(String.valueOf(from));
                        return new AtomicBoolean(value);
                    });

            // Replace the static instance with our mock
            instanceField.set(null, mockConverter);

            // 1. Verify that a null argument yields an AtomicBoolean with value false
            AtomicBoolean fromNull = Converter.convert2AtomicBoolean(null);
            assertNotNull("Result must not be null for null input", fromNull);
            assertFalse("AtomicBoolean should be false when input is null", fromNull.get());

            // 2. Verify that a non‑null argument is delegated to the mock converter
            AtomicBoolean fromString = Converter.convert2AtomicBoolean("true");
            assertNotNull("Result must not be null for non‑null input", fromString);
            assertTrue("AtomicBoolean should be true for input \"true\"", fromString.get());

            // Ensure the mock's convert method was actually invoked
            Mockito.verify(mockConverter).convert("true", AtomicBoolean.class);
        } finally {
            // Restore the original Converter.instance to avoid side effects on other tests
            instanceField.set(null, originalInstance);
        }
    }
}
