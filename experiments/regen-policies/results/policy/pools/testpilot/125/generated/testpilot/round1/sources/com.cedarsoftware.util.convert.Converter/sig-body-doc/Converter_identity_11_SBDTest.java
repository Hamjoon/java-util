package com.cedarsoftware.util.convert;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Converter_identity_11_SBDTest {

    @Test
    public void testIdentity() {
        // Create a mock Converter – the identity method should never invoke any of its methods.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Verify that a non‑null object is returned unchanged (same reference).
        String originalString = "hello world";
        String resultString = Converter.identity(originalString, mockConverter);
        assertSame("Identity should return the same String instance", originalString, resultString);

        // 2. Verify with a different type (Integer) to ensure generic handling.
        Integer originalInt = 42;
        Integer resultInt = Converter.identity(originalInt, mockConverter);
        assertSame("Identity should return the same Integer instance", originalInt, resultInt);

        // 3. Verify that null is handled correctly (returns null).
        Object nullObj = null;
        Object resultNull = Converter.identity(nullObj, mockConverter);
        assertNull("Identity of null should be null", resultNull);

        // 4. Ensure the mock Converter was never interacted with.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
