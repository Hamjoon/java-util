package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code ByteArrayConversions#toStringBuilder(Object, Converter)} method.
 */
public class ByteArrayConversions_toStringBuilder_6_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange: create a dummy input and a mock Converter that returns a known string.
        Object dummyInput = new Object();
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(dummyInput), Mockito.eq(String.class)))
               .thenReturn("mocked‑string");

        // Act: invoke the method under test.
        StringBuilder result = ByteArrayConversions.toStringBuilder(dummyInput, mockConverter);

        // Assert: the result must be a non‑null StringBuilder containing the string supplied by the mock.
        assertNotNull("Resulting StringBuilder should not be null", result);
        assertEquals("StringBuilder should contain the string returned by the Converter",
                     "mocked‑string", result.toString());

        // Verify that the mock Converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(dummyInput), Mockito.eq(String.class));
    }
}
