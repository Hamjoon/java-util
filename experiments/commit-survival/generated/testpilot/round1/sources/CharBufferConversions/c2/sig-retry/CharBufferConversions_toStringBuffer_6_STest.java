package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toStringBuffer(Object, Converter)}.
 */
public class CharBufferConversions_toStringBuffer_6_STest {

    @Test
    public void testToStringBuffer() {
        // -----------------------------------------------------------------
        // 1. When the source object is a CharSequence (e.g., StringBuilder),
        //    the method should create a new StringBuffer with the same content
        //    and must NOT invoke the supplied Converter.
        // -----------------------------------------------------------------
        StringBuilder sourceSeq = new StringBuilder("char-seq-test");
        Converter mockConverterForSeq = Mockito.mock(Converter.class);

        StringBuffer bufferFromSeq = CharBufferConversions.toStringBuffer(sourceSeq, mockConverterForSeq);
        assertNotNull("Resulting StringBuffer should not be null", bufferFromSeq);
        assertEquals("Content should be copied from the CharSequence",
                     sourceSeq.toString(),
                     bufferFromSeq.toString());

        // Verify that the converter was never used for a CharSequence input
        Mockito.verifyNoInteractions(mockConverterForSeq);

        // -----------------------------------------------------------------
        // 2. When the source object is of an unsupported type (e.g., Integer),
        //    the method should delegate to the Converter. The mock Converter
        //    is programmed to return a specific StringBuffer instance.
        // -----------------------------------------------------------------
        Integer sourceInt = 12345;
        StringBuffer expectedBuffer = new StringBuffer("converted-12345");
        Converter mockConverterForInt = Mockito.mock(Converter.class);
        // Note: Converter.convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverterForInt.convert(sourceInt, StringBuffer.class))
               .thenReturn(expectedBuffer);

        StringBuffer bufferFromInt = CharBufferConversions.toStringBuffer(sourceInt, mockConverterForInt);
        assertSame("The Converter's result should be returned unchanged",
                   expectedBuffer,
                   bufferFromInt);

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverterForInt, Mockito.times(1))
               .convert(sourceInt, StringBuffer.class);
    }
}
