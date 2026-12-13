package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converter_convert2AtomicBoolean_39_SBDTest {

    @Test
    public void testConvert2AtomicBoolean() throws Exception {
        // ----- Null input should return a new AtomicBoolean(false) -----
        AtomicBoolean nullResult = Converter.convert2AtomicBoolean(null);
        assertNotNull("Result must not be null", nullResult);
        assertFalse("AtomicBoolean should be false for null input", nullResult.get());

        // ----- Non‑null input should delegate to the internal Converter instance -----
        // Create a real Converter and spy on it
        Converter realConverter = new Converter();
        Converter spyConverter = spy(realConverter);

        // Replace the private static 'instance' field with our spy
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null); // save original to restore later
        try {
            instanceField.set(null, spyConverter);

            // Call the method under test
            AtomicBoolean actual = Converter.convert2AtomicBoolean("true");

            // Verify that the conversion result is as expected
            assertNotNull("Result must not be null", actual);
            assertTrue("AtomicBoolean should be true for input \"true\"", actual.get());

            // Verify that the spy's convert method was invoked exactly once
            verify(spyConverter, times(1)).convert("true", AtomicBoolean.class);
        } finally {
            // Restore the original static instance to avoid side‑effects on other tests
            instanceField.set(null, originalInstance);
        }
    }
}
