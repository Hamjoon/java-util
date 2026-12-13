package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import org.junit.Test;
import java.nio.CharBuffer;
import static org.junit.Assert.*;

public class CharBufferConversions_toCharArray_5_SBTest {

    @Test
    public void testToCharArray() {
        // ----- non‑empty CharBuffer -----
        CharBuffer nonEmpty = CharBuffer.wrap(new char[]{'a', 'b', 'c', 'd'});
        char[] resultNonEmpty = CharBufferConversions.toCharArray(nonEmpty, null);
        assertArrayEquals(new char[]{'a', 'b', 'c', 'd'}, resultNonEmpty);

        // ----- empty CharBuffer -----
        CharBuffer empty = CharBuffer.allocate(0);
        char[] resultEmpty = CharBufferConversions.toCharArray(empty, null);
        // The implementation returns a shared empty array constant.
        assertSame(CharBufferConversions.EMPTY_CHAR_ARRAY, resultEmpty);
        // Also verify that the returned array is indeed empty.
        assertEquals(0, resultEmpty.length);
    }
}
