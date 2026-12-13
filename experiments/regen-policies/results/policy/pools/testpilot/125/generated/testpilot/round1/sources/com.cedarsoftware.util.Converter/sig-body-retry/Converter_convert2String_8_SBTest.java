package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Converter#convert2String(Object)}.
 */
public class Converter_convert2String_8_SBTest {

    /**
     * Simple concrete subclass of {@link Converter} that overrides {@code convert}
     * so we can control its behaviour without using Mockito (which cannot mock
     * final or static methods by default).
     */
    private static final class StubConverter extends Converter {
        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> target) {
            // Only stub the specific case we need for the test.
            if ("hello".equals(source) && target == String.class) {
                return (T) "mockedString";
            }
            // Fallback to the real implementation for any other case.
            return super.convert(source, target);
        }
    }

    @Test
    public void testConvert2String() throws Exception {
        // Save the original private static instance so we can restore it later.
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);

        // Replace the private static instance with our stub implementation.
        StubConverter stub = new StubConverter();
        instanceField.set(null, stub);

        try {
            // 1. Null input should yield an empty string.
            assertEquals("Empty string expected for null input", "", Converter.convert2String(null));

            // 2. Non‑null input should be delegated to the stub and return its result.
            String result = Converter.convert2String("hello");
            assertEquals("mockedString", result);
        } finally {
            // Restore the original instance to avoid side‑effects on other tests.
            instanceField.set(null, originalInstance);
        }
    }
}
