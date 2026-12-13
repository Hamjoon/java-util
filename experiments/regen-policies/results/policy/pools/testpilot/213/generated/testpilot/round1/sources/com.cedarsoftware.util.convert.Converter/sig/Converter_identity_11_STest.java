package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#identity(Object, Converter)}.
 */
public class Converter_identity_11_STest {

    @Test
    public void testIdentity() {
        // Arrange: a mock Converter that should never be used by identity()
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: identity should return the exact same instance for a non‑null value
        String str = "sample string";
        String strResult = Converter.identity(str, mockConverter);
        assertSame("identity should return the same String instance", str, strResult);

        // Act & Assert: identity should return null when the input is null
        String nullResult = Converter.identity(null, mockConverter);
        assertNull("identity should return null when the input is null", nullResult);

        // Act & Assert: identity works for other reference types as well
        Integer number = 123;
        Integer numberResult = Converter.identity(number, mockConverter);
        assertSame("identity should return the same Integer instance", number, numberResult);

        // Verify that the mock Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
