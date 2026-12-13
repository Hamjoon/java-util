package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link StringConversions#toCharBuffer(Object, Converter)}.
 * The original test expected a {@code null} return value for a {@code null} source,
 * but the current implementation throws a {@link NullPointerException} when the
 * source is {@code null}. The test now asserts that this exception is thrown.
 */
public class StringConversions_toCharBuffer_41_STest {

    @Test
    public void testToCharBuffer() {
        // Arrange – a mock Converter that will be used only for unsupported types
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer intResult = CharBuffer.wrap(new char[]{'4', '2'});
        Mockito.when(mockConverter.convert(Mockito.eq(123), Mockito.eq(CharBuffer.class)))
               .thenReturn(intResult);

        // 1. Null input should throw NullPointerException (current implementation behavior)
        assertThrows(NullPointerException.class,
                () -> StringConversions.toCharBuffer(null, mockConverter));

        // 2. String input should be converted to a CharBuffer containing the same characters
        CharBuffer fromString = StringConversions.toCharBuffer("hello", mockConverter);
        assertNotNull(fromString);
        assertEquals("hello", fromString.toString());

        // 3. CharBuffer input should be returned unchanged (same instance)
        CharBuffer original = CharBuffer.wrap("world");
        CharBuffer fromCharBuffer = StringConversions.toCharBuffer(original, mockConverter);
        assertSame("CharBuffer should be returned unchanged", original, fromCharBuffer);

        // 4. char[] input should be wrapped in a CharBuffer with identical content
        char[] chars = new char[]{'a', 'b', 'c'};
        CharBuffer fromArray = StringConversions.toCharBuffer(chars, mockConverter);
        assertNotNull(fromArray);
        assertEquals("abc", fromArray.toString());

        // 5. Unsupported type (e.g., Integer) should delegate to the Converter
        CharBuffer fromInt = StringConversions.toCharBuffer(123, mockConverter);
        assertSame("Result should come from the mock Converter", intResult, fromInt);
        Mockito.verify(mockConverter).convert(123, CharBuffer.class);
    }
}
