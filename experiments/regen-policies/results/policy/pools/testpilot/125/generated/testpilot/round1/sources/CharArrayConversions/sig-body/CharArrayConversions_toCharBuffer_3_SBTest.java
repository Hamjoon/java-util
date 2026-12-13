package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharArrayConversions_toCharBuffer_3_SBTest {

    @Test
    public void testToCharBuffer() {
        // ----- Normal conversion -----
        char[] data = new char[] {'a', 'b', 'c'};
        Converter converter = Mockito.mock(Converter.class); // converter is unused by the method
        CharBuffer buffer = CharArrayConversions.toCharBuffer(data, converter);

        assertNotNull("Buffer should not be null", buffer);
        assertEquals("Buffer should contain three characters", 3, buffer.remaining());
        assertEquals("Buffer content should match the source array", "abc", buffer.toString());

        // ----- Verify that the returned CharBuffer shares the original array -----
        data[0] = 'z';
        buffer.position(0); // reset position to read from the start
        assertEquals("Modification of the source array must be reflected in the buffer", 'z', buffer.get());

        // ----- Passing an incompatible type should throw ClassCastException -----
        try {
            CharArrayConversions.toCharBuffer("not a char array", converter);
            fail("Expected ClassCastException when passing a non‑char[] object");
        } catch (ClassCastException expected) {
            // expected outcome
        }

        // ----- Passing null should throw NullPointerException (CharBuffer.wrap(null)) -----
        try {
            CharArrayConversions.toCharBuffer(null, converter);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected outcome
        }
    }
}
