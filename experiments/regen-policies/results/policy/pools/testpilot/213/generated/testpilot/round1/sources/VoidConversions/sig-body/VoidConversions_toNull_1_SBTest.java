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
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Object nonNullInput = new Object();

        // Act
        Object resultWithNonNull = VoidConversions.toNull(nonNullInput, mockConverter);
        Object resultWithNull = VoidConversions.toNull(null, mockConverter);

        // Assert
        assertNull("toNull should always return null for non‑null input", resultWithNonNull);
        assertNull("toNull should always return null for null input", resultWithNull);

        // Verify that the converter was never used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
