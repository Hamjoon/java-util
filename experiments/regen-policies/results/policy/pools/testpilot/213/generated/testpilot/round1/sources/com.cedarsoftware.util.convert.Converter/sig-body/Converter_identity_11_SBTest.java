package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.ClassValueMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Converter_identity_11_SBTest {

    @Test
    public void testIdentity() {
        // Arrange
        String sampleString = "testString";
        Integer sampleInteger = 42;
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert for a non‑null String
        String resultString = Converter.identity(sampleString, mockConverter);
        assertSame("Identity should return the same String instance", sampleString, resultString);

        // Act & Assert for a non‑null Integer
        Integer resultInteger = Converter.identity(sampleInteger, mockConverter);
        assertSame("Identity should return the same Integer instance", sampleInteger, resultInteger);

        // Act & Assert for a null value
        Object resultNull = Converter.identity(null, mockConverter);
        assertNull("Identity should return null when input is null", resultNull);

        // Verify that the converter argument is never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
