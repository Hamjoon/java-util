package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#identity(Object, Converter)}.
 */
public class Converter_identity_11_SDTest {

    @Test
    public void testIdentity() {
        // Arrange: create a mock Converter – it should never be used by identity()
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: non‑null value
        String original = "identity-test";
        String result = Converter.identity(original, mockConverter);
        assertSame("Converter.identity should return the exact same instance", original, result);

        // Act & Assert: null value
        Object nullResult = Converter.identity(null, mockConverter);
        assertNull("Converter.identity should return null when the source is null", nullResult);

        // Verify: the mock Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
