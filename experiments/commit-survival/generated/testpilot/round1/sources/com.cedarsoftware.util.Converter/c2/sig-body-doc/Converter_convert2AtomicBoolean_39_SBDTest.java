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
        // Create a mock of the internal Converter instance
        Converter mockConverter = mock(Converter.class);
        AtomicBoolean expected = new AtomicBoolean(true);
        when(mockConverter.convert("true", AtomicBoolean.class)).thenReturn(expected);

        // Replace the private static 'instance' field with our mock
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null); // save original to restore later
        try {
            instanceField.set(null, mockConverter);

            // Call the method under test
            AtomicBoolean actual = Converter.convert2AtomicBoolean("true");

            // Verify that the mock was used and the result is as expected
            assertSame("Returned AtomicBoolean should be the mock's result", expected, actual);
            verify(mockConverter, times(1)).convert("true", AtomicBoolean.class);
        } finally {
            // Restore the original static instance to avoid side‑effects on other tests
            instanceField.set(null, originalInstance);
        }
    }
}
