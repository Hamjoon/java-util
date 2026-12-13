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
        // Arrange – create a mock Converter (the method should not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Normal object (String)
        String originalString = "testString";
        String resultString = Converter.identity(originalString, mockConverter);
        assertSame("Identity should return the same String instance", originalString, resultString);

        // 2. Wrapper type (Integer)
        Integer originalInteger = 42;
        Integer resultInteger = Converter.identity(originalInteger, mockConverter);
        assertSame("Identity should return the same Integer instance", originalInteger, resultInteger);

        // 3. Null value – should simply return null without NPE
        Object nullResult = Converter.identity(null, mockConverter);
        assertNull("Identity of null should be null", nullResult);

        // Verify that the mock Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
