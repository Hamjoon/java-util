package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code VoidConversions#toNull(Object, Converter)} method.
 */
public class VoidConversions_toNull_1_STest {

    @Test
    public void testToNull() {
        // Arrange: create a mock Converter – it should never be invoked.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: passing a non‑null value should still return null.
        Object resultFromString = VoidConversions.toNull("some value", mockConverter);
        assertNull("toNull should return null for non‑null input", resultFromString);

        // Act & Assert: passing a null value should also return null.
        Object resultFromNull = VoidConversions.toNull(null, mockConverter);
        assertNull("toNull should return null for null input", resultFromNull);

        // Verify: the Converter must not be used at all.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
