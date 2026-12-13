package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Test that the static convenience method {@code Converter.convertToAtomicBoolean}
 * correctly delegates to the {@code Converter} instance held in the private static
 * {@code instance} field.
 *
 * The original test failed because {@code Mockito.when(...)} was used with a
 * method call that Mockito could not recognise as a mock invocation (the
 * {@code convert} method is not mock‑able in that style).  The fix uses
 * {@code Mockito.doReturn(...).when(...)} which stubs the method without
 * requiring the method call to be evaluated inside {@code when()}.
 */
public class Converter_convertToAtomicBoolean_40_SBTest {

    @Test
    public void testConvertToAtomicBoolean() throws Exception {
        // ---- Arrange ---------------------------------------------------------
        // Create a mock Converter and program it to return a known AtomicBoolean.
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean expected = new AtomicBoolean(true);
        // Use doReturn to avoid the “MissingMethodInvocationException”.
        Mockito.doReturn(expected)
               .when(mockConverter)
               .convert("test-value", AtomicBoolean.class);

        // Replace the private static 'instance' field in Converter with the mock.
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null); // keep original to restore later
        instanceField.set(null, mockConverter);

        try {
            // ---- Act -----------------------------------------------------------
            AtomicBoolean actual = Converter.convertToAtomicBoolean("test-value");

            // ---- Assert --------------------------------------------------------
            // The method should return exactly the object supplied by the mock.
            assertSame("The returned AtomicBoolean should be the one supplied by the mock",
                       expected, actual);
            // Verify that the mock was called with the expected arguments.
            Mockito.verify(mockConverter).convert("test-value", AtomicBoolean.class);
        } finally {
            // ---- Cleanup --------------------------------------------------------
            // Restore the original static instance to avoid side‑effects for other tests.
            instanceField.set(null, originalInstance);
        }
    }
}
