package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteArrayConversions#toStringBuilder(Object, Converter)}.
 */
public class ByteArrayConversions_toStringBuilder_6_STest {

    @Test
    public void testToStringBuilder() {
        // Arrange: a StringBuilder instance that should be returned unchanged
        StringBuilder original = new StringBuilder("already a StringBuilder");
        // A mock Converter – the method should not invoke any conversion on it
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = (Converter<Object>) Mockito.mock(Converter.class);

        // Act: call the static method under test
        StringBuilder result = ByteArrayConversions.toStringBuilder(original, mockConverter);

        // Assert: the same instance is returned and the converter is never used
        assertSame("The method should return the original StringBuilder instance unchanged", original, result);
        Mockito.verifyNoInteractions(mockConverter);
    }
}
