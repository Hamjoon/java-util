package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.CharBuffer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toString_4_STest {

    @Test
    public void testToString() {
        // ------------------------------------------------------------
        // 1. Verify that a CharSequence (CharBuffer) is converted directly
        //    without delegating to the Converter.
        // ------------------------------------------------------------
        CharBuffer charBuf = CharBuffer.wrap("hello world");
        Converter mockConverter = mock(Converter.class);

        String resultFromCharBuffer = CharBufferConversions.toString(charBuf, mockConverter);
        assertEquals("hello world", resultFromCharBuffer);
        // The mock converter should never be invoked for CharSequence inputs.
        verifyNoInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2. Verify that a char[] array is converted to a String directly.
        // ------------------------------------------------------------
        char[] chars = new char[] { 'a', 'b', 'c', 'd' };
        String resultFromCharArray = CharBufferConversions.toString(chars, mockConverter);
        assertEquals("abcd", resultFromCharArray);
        // No interaction with the converter for the char[] case.
        verifyNoMoreInteractions(mockConverter);
    }
}
