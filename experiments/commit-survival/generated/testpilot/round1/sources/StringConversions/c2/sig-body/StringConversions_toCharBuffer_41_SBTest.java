package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import java.nio.CharBuffer;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringConversions_toCharBuffer_41_SBTest {

    @Test
    public void testToCharBuffer() {
        // The Converter argument is not used by the implementation, but we provide a dummy (null) value.
        // 1. Simple String input
        CharBuffer cbString = StringConversions.toCharBuffer("hello", null);
        assertNotNull(cbString);
        assertEquals("hello", cbString.toString());
        assertEquals(5, cbString.length());

        // 2. Integer input – should be converted via asString (i.e., String.valueOf)
        CharBuffer cbInt = StringConversions.toCharBuffer(123, null);
        assertNotNull(cbInt);
        assertEquals("123", cbInt.toString());
        assertEquals(3, cbInt.length());

        // 3. Null input – asString should return the literal "null"
        CharBuffer cbNull = StringConversions.toCharBuffer(null, null);
        assertNotNull(cbNull);
        assertEquals("null", cbNull.toString());
        assertEquals(4, cbNull.length());

        // 4. Verify that the returned CharBuffer is a distinct object each call
        CharBuffer cbAnotherString = StringConversions.toCharBuffer("hello", null);
        assertNotSame(cbString, cbAnotherString);
        // The content should be equal though
        assertThat(cbAnotherString.toString(), equalTo(cbString.toString()));

        // 5. Ensure the CharBuffer is read‑only (attempting to put should throw ReadOnlyBufferException)
        try {
            cbString.put('X');
            fail("Expected ReadOnlyBufferException when modifying a CharBuffer wrapped around a String");
        } catch (java.nio.ReadOnlyBufferException expected) {
            // expected exception
        }
    }
}
