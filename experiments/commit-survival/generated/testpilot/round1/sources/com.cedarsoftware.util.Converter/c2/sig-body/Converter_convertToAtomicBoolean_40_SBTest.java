package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertSame;

public class Converter_convertToAtomicBoolean_40_SBTest {

    @Test
    public void testConvertToAtomicBoolean() throws Exception {
        // Arrange – create a mock Converter that will be used as the static instance
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean expected = new AtomicBoolean(true);
        Mockito.when(mockConverter.convert("test-value", AtomicBoolean.class)).thenReturn(expected);

        // Replace the private static 'instance' field in Converter with our mock
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);          // keep original to restore later
        instanceField.set(null, mockConverter);

        try {
            // Act – call the static convenience method
            AtomicBoolean actual = Converter.convertToAtomicBoolean("test-value");

            // Assert – the method should delegate to the mock and return its result
            assertSame("The returned AtomicBoolean should be the one supplied by the mock",
                    expected, actual);
            Mockito.verify(mockConverter).convert("test-value", AtomicBoolean.class);
        } finally {
            // Restore the original static instance to avoid side‑effects for other tests
            instanceField.set(null, originalInstance);
        }
    }
}
