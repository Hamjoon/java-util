package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringConversions#toByteArray(Object, Converter)}.
 */
public class StringConversions_toByteArray_42_STest {

    // Simple custom type used to verify that the supplied Converter is consulted.
    private static class MyObj {
        // no fields needed
    }

    @Test
    public void testToByteArray() {
        // --------------------------------------------------------------------
        // 1. Verify that a plain String is converted to its UTF‑8 byte representation.
        // --------------------------------------------------------------------
        // Create a mock Converter that safely handles any internal calls (e.g., getOptions()).
        Converter mockConverter = Mockito.mock(Converter.class);
        // The implementation of StringConversions may call getOptions(); returning null is fine for the test.
        Mockito.when(mockConverter.getOptions()).thenReturn(null);

        String text = "Hello, 世界";
        byte[] expectedStringBytes = text.getBytes(StandardCharsets.UTF_8);
        byte[] actualStringBytes = StringConversions.toByteArray(text, mockConverter);
        assertArrayEquals("String should be converted to UTF‑8 bytes", expectedStringBytes, actualStringBytes);

        // --------------------------------------------------------------------
        // 2. Verify that a byte[] is returned unchanged (same reference).
        // --------------------------------------------------------------------
        byte[] originalBytes = new byte[] { 10, 20, 30 };
        byte[] returnedBytes = StringConversions.toByteArray(originalBytes, mockConverter);
        assertSame("When a byte[] is supplied it should be returned unchanged", originalBytes, returnedBytes);

        // --------------------------------------------------------------------
        // 3. Verify that a custom object is delegated to the supplied Converter.
        // --------------------------------------------------------------------
        MyObj myObj = new MyObj();
        byte[] converterResult = new byte[] { 1, 2, 3, 4 };
        // Configure the mock: when asked to convert MyObj to byte[] return converterResult.
        Mockito.when(mockConverter.convert(myObj, byte[].class)).thenReturn(converterResult);

        byte[] actualFromConverter = StringConversions.toByteArray(myObj, mockConverter);
        assertArrayEquals("Converter's result should be returned for unknown types", converterResult, actualFromConverter);
        // Verify that the converter was indeed invoked with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(myObj, byte[].class);
    }
}
