package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toString(Object, Converter)}.
 */
public class StringConversions_toString_44_SBUTest {

    @Test
    public void testToString() {
        // Arrange: a mock Converter (should never be used)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should return null
        assertNull("Null input must produce null output", StringConversions.toString(null, mockConverter));

        // 2. Normal object – use an Integer (its toString is well‑known)
        Integer intValue = 42;
        assertEquals("Integer toString should be delegated",
                "42", StringConversions.toString(intValue, mockConverter));

        // 3. Mocked object with a stubbed toString()
        Object mockObject = Mockito.mock(Object.class);
        Mockito.when(mockObject.toString()).thenReturn("mocked-toString");
        assertEquals("Stubbed toString should be returned",
                "mocked-toString", StringConversions.toString(mockObject, mockConverter));

        // Verify that the Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
