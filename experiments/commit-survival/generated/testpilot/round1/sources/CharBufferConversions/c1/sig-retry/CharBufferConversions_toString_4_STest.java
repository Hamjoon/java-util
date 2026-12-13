package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.CharBuffer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toString_4_STest {

    @Test
    public void testToString() {
        // ----- 1. Null handling -------------------------------------------------
        Converter mockConverter = mock(Converter.class);
        try {
            CharBufferConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when passing null as the source object");
        } catch (NullPointerException ignored) {
            // expected behaviour – the implementation does not handle null values
        }
        // No interaction with the converter for a null value
        verifyNoInteractions(mockConverter);

        // ----- 2. CharBuffer conversion -----------------------------------------
        CharBuffer cb = CharBuffer.wrap("hello world");
        String cbResult = CharBufferConversions.toString(cb, mockConverter);
        assertEquals("CharBuffer should be converted to its string content", "hello world", cbResult);
        // Converter must not be invoked for CharBuffer
        verify(mockConverter, never()).convert(any(), any());

        // ----- 3. Delegation to Converter for non‑CharSequence objects ----------
        Integer nonChar = 42;
        when(mockConverter.convert(nonChar, String.class)).thenReturn("converted-42");
        String convResult = CharBufferConversions.toString(nonChar, mockConverter);
        assertEquals("Converter should be used for non‑CharSequence objects", "converted-42", convResult);
        // Verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(nonChar, String.class);
    }
}
