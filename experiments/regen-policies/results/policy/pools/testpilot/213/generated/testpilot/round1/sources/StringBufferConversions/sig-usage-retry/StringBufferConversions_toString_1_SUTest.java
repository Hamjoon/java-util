package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StringBufferConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = mock(Converter.class);
        // The converter should never be called – the implementation returns the object's
        // toString() directly for non‑CharSequence values.
        when(mockConverter.convert(any(), eq(String.class))).thenReturn("converted");

        // 1. CharSequence (StringBuilder) – should bypass the converter
        StringBuilder sb = new StringBuilder("hello");
        String resultFromBuilder = StringBufferConversions.toString(sb, mockConverter);
        assertEquals("hello", resultFromBuilder);
        // verify converter was never invoked for CharSequence
        verify(mockConverter, never()).convert(any(), any());

        // 2. Non‑CharSequence object – should also bypass the converter and return obj.toString()
        Object customObj = new Object();
        String resultFromObject = StringBufferConversions.toString(customObj, mockConverter);
        assertEquals(customObj.toString(), resultFromObject);
        // still no interaction with the converter
        verify(mockConverter, never()).convert(any(), any());

        // 3. Null input – should return null and not call the converter
        String resultFromNull = StringBufferConversions.toString(null, mockConverter);
        assertNull(resultFromNull);

        // No interactions with the converter at all
        verifyNoMoreInteractions(mockConverter);
    }
}
