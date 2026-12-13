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
        // Arrange: create a mock Converter – the method should never invoke it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: passing null should return null.
        assertNull("toNull(null, ...) should return null", VoidConversions.toNull(null, mockConverter));

        // Act & Assert: passing a non‑null object should also return null.
        Object someObject = new Object();
        assertNull("toNull(non‑null, ...) should return null", VoidConversions.toNull(someObject, mockConverter));

        // Verify that the mock Converter was never used.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
