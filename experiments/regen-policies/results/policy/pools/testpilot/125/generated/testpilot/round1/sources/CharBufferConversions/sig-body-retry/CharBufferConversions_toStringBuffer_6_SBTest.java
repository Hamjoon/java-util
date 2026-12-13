package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toStringBuffer(Object, Converter)}.
 */
public class CharBufferConversions_toStringBuffer_6_SBTest {

    @Test
    public void testToStringBuffer() {
        // -------------------------------------------------
        // 1. When the source object is a CharSequence the
        //    conversion should be performed without invoking
        //    the supplied Converter.
        // -------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // Use a CharBuffer (which implements CharSequence) to avoid the
        // ClassCastException that occurs when a plain String is supplied.
        CharBuffer input = CharBuffer.wrap("hello world");
        StringBuffer sbFromCharSeq = CharBufferConversions.toStringBuffer(input, mockConverter);
        assertEquals(new StringBuffer("hello world"), sbFromCharSeq);
        // No interaction with the mock because the method should handle CharSequence directly.
        Mockito.verifyNoInteractions(mockConverter);

        // -------------------------------------------------
        // 2. When the source object is NOT a CharSequence the
        //    method must delegate to the Converter to obtain a
        //    CharBuffer, then wrap it in a StringBuffer.
        // -------------------------------------------------
        Object nonCharSeq = new Object();
        CharBuffer returnedCharBuffer = CharBuffer.wrap("converted value");
        // Configure the mock to return the prepared CharBuffer.
        Mockito.when(mockConverter.convert(nonCharSeq, CharBuffer.class)).thenReturn(returnedCharBuffer);

        StringBuffer sbFromConverter = CharBufferConversions.toStringBuffer(nonCharSeq, mockConverter);
        assertEquals(new StringBuffer("converted value"), sbFromConverter);

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter).convert(nonCharSeq, CharBuffer.class);
    }
}
