package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link VoidConversions#toNull(Object, Converter)}.
 */
public class VoidConversions_toNull_1_STest {

    @Test
    public void testToNull() {
        // Arrange: a mock Converter – we expect it never to be used.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: any non‑null input should yield null.
        Object resultFromString = VoidConversions.toNull("some value", mockConverter);
        assertNull("Conversion of a non‑null value should return null", resultFromString);

        // Act & Assert: a null input should also yield null.
        Object resultFromNull = VoidConversions.toNull(null, mockConverter);
        assertNull("Conversion of a null value should return null", resultFromNull);

        // Verify: the Converter must not have been invoked at all.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
