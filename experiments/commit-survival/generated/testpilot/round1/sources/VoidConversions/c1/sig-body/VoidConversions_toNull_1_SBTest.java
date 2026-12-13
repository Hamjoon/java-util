package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link VoidConversions#toNull(Object, Converter)}.
 */
public class VoidConversions_toNull_1_SBTest {

    @Test
    public void testToNull() {
        // Arrange: create a mock Converter – the method under test should never invoke it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: passing null should return null.
        Object resultFromNull = VoidConversions.toNull(null, mockConverter);
        assertNull("Result should be null when input is null", resultFromNull);

        // Act & Assert: passing a non‑null object should also return null.
        Object resultFromString = VoidConversions.toNull("any value", mockConverter);
        assertNull("Result should be null for any non‑null input", resultFromString);

        // Verify: the converter must not have been interacted with.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
