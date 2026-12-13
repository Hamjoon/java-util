package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toCharBuffer_41_STest {

    @Test
    public void testToCharBuffer() {
        // 1. Null source should return null (converter is irrelevant)
        assertNull(StringConversions.toCharBuffer(null, null));

        // 2. When source is already a CharBuffer, the same instance is returned
        CharBuffer original = CharBuffer.wrap(new char[]{'a', 'b', 'c'});
        CharBuffer same = StringConversions.toCharBuffer(original, null);
        assertSame("Should return the original CharBuffer instance", original, same);

        // 3. Convert a String to CharBuffer – content must match
        CharBuffer fromString = StringConversions.toCharBuffer("hello", null);
        assertEquals("CharBuffer content from String should match", "hello", fromString.toString());

        // 4. Convert a char[] to CharBuffer – content must match
        char[] chars = new char[]{'x', 'y', 'z'};
        CharBuffer fromArray = StringConversions.toCharBuffer(chars, null);
        assertEquals("CharBuffer content from char[] should match", "xyz", fromArray.toString());

        // 5. For an unsupported type, the method should delegate to the provided Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer delegatedResult = CharBuffer.wrap(new char[]{'d', 'e', 'f'});
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(CharBuffer.class)))
               .thenReturn(delegatedResult);

        Integer unsupported = 12345;
        CharBuffer fromUnsupported = StringConversions.toCharBuffer(unsupported, mockConverter);
        assertSame("Result should be the one returned by the mock Converter", delegatedResult, fromUnsupported);
        Mockito.verify(mockConverter).convert(unsupported, CharBuffer.class);
    }
}
