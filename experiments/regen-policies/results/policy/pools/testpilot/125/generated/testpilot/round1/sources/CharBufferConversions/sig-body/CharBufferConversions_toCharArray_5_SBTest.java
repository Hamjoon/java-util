package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.CharBuffer;

import static org.junit.Assert.*;

public class CharBufferConversions_toCharArray_5_SBTest {

    @Test
    public void testToCharArray() {
        // A simple Converter that knows how to turn any Object into a CharBuffer
        Converter converter = new Converter() {
            @SuppressWarnings("unchecked")
            @Override
            public <T> T convert(Object from, Class<T> toClass) {
                if (toClass == CharBuffer.class) {
                    // null handling – return an empty CharBuffer so that the
                    // CharBufferConversions logic can deal with it.
                    if (from == null) {
                        return (T) CharBuffer.allocate(0);
                    }
                    // Use the object's toString() representation as the source of characters
                    CharBuffer buffer = CharBuffer.wrap(from.toString());
                    return (T) buffer;
                }
                // For any other conversion request we simply return null – it will never be used
                return null;
            }
        };

        // ----- non‑empty input -------------------------------------------------
        String source = "Hello, World!";
        char[] result = CharBufferConversions.toCharArray(source, converter);
        assertArrayEquals(source.toCharArray(), result);

        // ----- empty input -----------------------------------------------------
        String empty = "";
        char[] emptyResult = CharBufferConversions.toCharArray(empty, converter);
        // The method should return an empty array (length 0)
        assertEquals(0, emptyResult.length);
        // Also verify that the returned array is the same instance as the internal EMPTY_CHAR_ARRAY
        // (this is optional – we only need to be sure it is empty)
        assertSame(CharBufferConversions.EMPTY_CHAR_ARRAY, emptyResult);
    }
}
