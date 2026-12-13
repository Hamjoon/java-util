package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.nio.CharBuffer;

public class CharArrayConversions_toCharBuffer_3_SBTest {

    @Test
    public void testToCharBuffer() {
        // Arrange – a normal char[] input
        char[] source = new char[] {'a', 'b', 'c'};
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method

        // Act – convert to CharBuffer
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, mockConverter);

        // Assert – buffer is non‑null and contains the same characters
        assertNotNull("Returned CharBuffer should not be null", buffer);
        assertEquals("Buffer should have the same length as source array", source.length, buffer.remaining());
        assertEquals("First character should match", 'a', buffer.get(0));
        assertEquals("Second character should match", 'b', buffer.get(1));
        assertEquals("Third character should match", 'c', buffer.get(2));

        // Assert – the CharBuffer shares the underlying array (modifying source reflects in buffer)
        source[0] = 'z';
        assertEquals("Buffer should reflect changes to the original array", 'z', buffer.get(0));

        // Negative case 1 – passing an object of the wrong type should throw ClassCastException
        try {
            CharArrayConversions.toCharBuffer("not a char array", mockConverter);
            fail("Expected ClassCastException when passing a non‑char[] object");
        } catch (ClassCastException expected) {
            // expected path
        }

        // Negative case 2 – passing null should throw NullPointerException
        try {
            CharArrayConversions.toCharBuffer(null, mockConverter);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
