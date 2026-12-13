package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converter_convert2AtomicBoolean_39_SBTest {

    @Test
    public void testConvert2AtomicBoolean() throws Exception {
        // ----------- 1. Null input should yield AtomicBoolean(false) -------------
        AtomicBoolean resultNull = Converter.convert2AtomicBoolean(null);
        assertNotNull("Result must not be null", resultNull);
        assertFalse("AtomicBoolean should be false for null input", resultNull.get());

        // ----------- 2. Non‑null input should be delegated to the internal instance -------------
        // Save the original static 'instance' field so we can restore it later
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);

        // Create a mock Converter that will be used as the static 'instance'
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the mock to return a specific AtomicBoolean when convert is called
        AtomicBoolean expected = new AtomicBoolean(true);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(AtomicBoolean.class)))
               .thenReturn(expected);

        // Replace the static field with our mock
        instanceField.set(null, mockConverter);

        try {
            // Call the method under test with a non‑null argument
            AtomicBoolean result = Converter.convert2AtomicBoolean("any value");
            // Verify that the mock's convert method was invoked exactly once
            Mockito.verify(mockConverter, Mockito.times(1))
                   .convert("any value", AtomicBoolean.class);
            // The result should be the same instance we stubbed
            assertSame("Result should be the stubbed AtomicBoolean", expected, result);
        } finally {
            // Restore the original static instance to avoid side‑effects for other tests
            instanceField.set(null, originalInstance);
        }
    }
}
