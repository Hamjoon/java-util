package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringBufferConversions#toString(Object, Converter)}.
 */
public class StringBufferConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        // For a non‑CharSequence object we expect the converter to be used.
        Integer nonCharSeq = 42;
        Mockito.when(mockConverter.convert(nonCharSeq, String.class))
               .thenReturn("converted-42");

        // Act & Assert

        // 1. CharSequence (StringBuilder) – should be converted directly, converter never invoked.
        StringBuilder sb = new StringBuilder("hello world");
        String resultFromBuilder = StringBufferConversions.toString(sb, mockConverter);
        assertEquals("hello world", resultFromBuilder);
        // Verify that the converter was not called for the CharSequence case.
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.any(Class.class));

        // 2. Non‑CharSequence – should delegate to the converter.
        String resultFromInteger = StringBufferConversions.toString(nonCharSeq, mockConverter);
        assertEquals("converted-42", resultFromInteger);
        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(nonCharSeq, String.class);
    }
}
