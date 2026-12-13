package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.CharBuffer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toCharArray_5_SBTest {

    @Test
    public void testToCharArray() {
        // -------------------------------------------------
        // 1) Normal conversion – source is a non‑empty CharBuffer.
        // -------------------------------------------------
        CharBuffer nonEmptySource = CharBuffer.wrap(new char[]{'J', 'U', 'N', 'I', 'T'});
        // The converter is not used when the source is already a CharBuffer,
        // but we still pass a mock to satisfy the method signature.
        Converter mockConverter = mock(Converter.class);
        char[] result = CharBufferConversions.toCharArray(nonEmptySource, mockConverter);
        assertArrayEquals(new char[]{'J', 'U', 'N', 'I', 'T'}, result);

        // -------------------------------------------------
        // 2) Empty conversion – source is an empty CharBuffer.
        // -------------------------------------------------
        CharBuffer emptySource = CharBuffer.allocate(0); // zero‑capacity buffer
        Converter emptyMock = mock(Converter.class);
        char[] emptyResult = CharBufferConversions.toCharArray(emptySource, emptyMock);
        assertEquals(0, emptyResult.length);
    }
}
