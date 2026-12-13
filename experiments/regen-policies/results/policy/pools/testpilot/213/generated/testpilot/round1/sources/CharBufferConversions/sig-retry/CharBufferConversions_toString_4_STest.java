package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.CharBuffer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toString_4_STest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter that will be used only for the fallback case
        Converter mockConverter = Mockito.mock(Converter.class);
        when(mockConverter.convert(any(), eq(String.class))).thenReturn("converted");

        // 1. null input should throw NPE (current implementation behaviour)
        assertThrows(NullPointerException.class,
                () -> CharBufferConversions.toString(null, mockConverter));
        verifyNoInteractions(mockConverter);

        // 2. CharSequence (StringBuilder) – should return its string representation
        StringBuilder sb = new StringBuilder("builder");
        assertEquals("builder", CharBufferConversions.toString(sb, mockConverter));
        // converter still untouched
        verifyNoMoreInteractions(mockConverter);

        // 3. char[] – should be turned into a String
        char[] chars = new char[]{'a', 'b', 'c'};
        assertEquals("abc", CharBufferConversions.toString(chars, mockConverter));
        verifyNoMoreInteractions(mockConverter);

        // 4. java.nio.CharBuffer – should return its content as a String
        CharBuffer nioBuffer = CharBuffer.wrap("nio");
        assertEquals("nio", CharBufferConversions.toString(nioBuffer, mockConverter));
        verifyNoMoreInteractions(mockConverter);

        // 5. Fallback – an object that is not a recognised char‑buffer type
        Integer notACharBuffer = 42;
        assertEquals("converted", CharBufferConversions.toString(notACharBuffer, mockConverter));
        // verify that the converter was invoked exactly once for the fallback case
        verify(mockConverter, times(1)).convert(notACharBuffer, String.class);
    }
}
