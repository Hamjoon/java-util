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
        // Arrange: create a mock Converter – it should never be used.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: any non‑null input must be converted to null.
        Object resultFromString = VoidConversions.toNull("any value", mockConverter);
        assertNull("Conversion of a non‑null value should return null", resultFromString);

        // Act & Assert: a null input must also result in null.
        Object resultFromNull = VoidConversions.toNull(null, mockConverter);
        assertNull("Conversion of a null value should return null", resultFromNull);

        // Verify: the Converter must not be invoked at all.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
