package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#identity(Object, Converter)}.
 */
public class Converter_identity_11_SBTest {

    @Test
    public void testIdentity() {
        // Create a mock Converter – the method under test must not use it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Normal object – should return the same instance.
        String originalString = "sample";
        String returnedString = Converter.identity(originalString, mockConverter);
        assertSame("Identity should return the original String instance", originalString, returnedString);

        // 2. Different type (Integer) – still the same instance.
        Integer originalInteger = 123;
        Integer returnedInteger = Converter.identity(originalInteger, mockConverter);
        assertSame("Identity should return the original Integer instance", originalInteger, returnedInteger);

        // 3. Null value – should return null.
        Object returnedNull = Converter.identity(null, mockConverter);
        assertNull("Identity of null should be null", returnedNull);

        // Verify that the mock Converter was never interacted with.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
