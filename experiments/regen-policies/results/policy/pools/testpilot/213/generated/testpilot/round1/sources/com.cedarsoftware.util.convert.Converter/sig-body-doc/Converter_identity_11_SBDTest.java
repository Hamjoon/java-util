package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#identity(Object, Converter)}.
 */
public class Converter_identity_11_SBDTest {

    @Test
    public void testIdentity() {
        // Arrange: create a mock Converter – it should not be used by identity()
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: non‑null value should be returned unchanged (same reference)
        String original = "identity-test";
        String returned = Converter.identity(original, mockConverter);
        assertSame("Converter.identity should return the original object unchanged", original, returned);

        // Act & Assert: null value should be returned as null
        Object nullReturned = Converter.identity(null, mockConverter);
        assertNull("Converter.identity should return null when given null", nullReturned);

        // Verify: the mock Converter must not have been interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
