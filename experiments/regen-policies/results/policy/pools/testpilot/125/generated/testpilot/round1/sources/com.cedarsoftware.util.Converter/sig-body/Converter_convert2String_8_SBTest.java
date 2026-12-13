package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link Converter#convert2String(Object)}.
 */
public class Converter_convert2String_8_SBTest {

    @Test
    public void testConvert2String() throws Exception {
        // Save the original private static instance so we can restore it later
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);

        // Create a mock Converter that will be used for the duration of the test
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define behaviour for a non‑null conversion
        Mockito.when(mockConverter.convert("hello", String.class)).thenReturn("mockedString");

        // Replace the private static instance with our mock
        instanceField.set(null, mockConverter);

        try {
            // 1. Null input should yield an empty string
            assertEquals("Empty string expected for null input", "", Converter.convert2String(null));

            // 2. Non‑null input should be delegated to the mock and return its result
            String result = Converter.convert2String("hello");
            assertEquals("mockedString", result);

            // Verify that the mock's convert method was called exactly once with the expected arguments
            Mockito.verify(mockConverter, Mockito.times(1)).convert("hello", String.class);
        } finally {
            // Restore the original instance to avoid side‑effects on other tests
            instanceField.set(null, originalInstance);
        }
    }
}
