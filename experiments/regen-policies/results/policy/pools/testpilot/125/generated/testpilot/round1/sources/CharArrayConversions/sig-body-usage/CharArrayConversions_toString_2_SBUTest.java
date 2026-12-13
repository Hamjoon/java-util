package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toString(Object, Converter)}.
 */
public class CharArrayConversions_toString_2_SBUTest {

    @Test
    public void testToString() {
        // 1. Normal conversion with a real char array
        char[] source = new char[] { 'J', 'u', 'n', 'i', 't' };
        String result = CharArrayConversions.toString(source, null);
        assertEquals("JUnit", result);

        // 2. Conversion when a Converter mock is supplied (should be ignored)
        Converter mockConverter = Mockito.mock(Converter.class);
        String resultWithMock = CharArrayConversions.toString(source, mockConverter);
        assertEquals("JUnit", resultWithMock);
        // Verify that the mock was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);

        // 3. Passing null as the source should throw NullPointerException
        try {
            CharArrayConversions.toString(null, null);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected
        }

        // 4. Passing an object that is not a char[] should throw ClassCastException
        Object notACharArray = "not a char array";
        try {
            CharArrayConversions.toString(notACharArray, null);
            fail("Expected ClassCastException when source is not a char[]");
        } catch (ClassCastException expected) {
            // expected
        }
    }
}
