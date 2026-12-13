package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.CharBuffer;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toCharArray_5_SBTest {

    // Simple placeholder class to force the conversion path that uses the Converter.
    private static class MyObj {}

    @Test
    public void testToCharArray() {
        // -------------------------------------------------
        // 1) Normal conversion – the mock Converter returns a non‑empty CharBuffer.
        // -------------------------------------------------
        MyObj source = new MyObj();
        Converter mockConverter = mock(Converter.class);
        CharBuffer nonEmptyBuffer = CharBuffer.wrap(new char[]{'J', 'U', 'N', 'I', 'T'});
        // The real Converter interface has a generic convert(Object, Class) method.
        // We stub it for the exact arguments we will pass.
        when(mockConverter.convert(eq(source), eq(CharBuffer.class))).thenReturn(nonEmptyBuffer);

        char[] result = CharBufferConversions.toCharArray(source, mockConverter);
        assertArrayEquals(new char[]{'J', 'U', 'N', 'I', 'T'}, result);

        // -------------------------------------------------
        // 2) Empty conversion – the mock Converter returns an empty CharBuffer.
        // -------------------------------------------------
        Object emptySource = new Object(); // any object that forces conversion
        Converter emptyMock = mock(Converter.class);
        CharBuffer emptyBuffer = CharBuffer.allocate(0); // zero‑capacity buffer
        when(emptyMock.convert(eq(emptySource), eq(CharBuffer.class))).thenReturn(emptyBuffer);

        char[] emptyResult = CharBufferConversions.toCharArray(emptySource, emptyMock);
        assertEquals(0, emptyResult.length);
    }
}
