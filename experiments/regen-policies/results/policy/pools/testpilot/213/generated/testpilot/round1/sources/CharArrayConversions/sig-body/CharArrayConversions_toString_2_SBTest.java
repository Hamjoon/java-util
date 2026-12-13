package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharArrayConversions_toString_2_SBTest {

    @Test
    public void testToString() {
        // Normal conversion from char[] to String
        char[] chars = {'J', 'a', 'v', 'a'};
        Converter mockConverter = Mockito.mock(Converter.class);
        String result = CharArrayConversions.toString(chars, mockConverter);
        assertEquals("Java", result);

        // The converter should not be used at all
        Mockito.verifyZeroInteractions(mockConverter);

        // Null input should result in NullPointerException (new String(null) throws NPE)
        try {
            CharArrayConversions.toString(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // Passing an object that is not a char[] should throw ClassCastException
        try {
            CharArrayConversions.toString("not a char array", mockConverter);
            fail("Expected ClassCastException for non‑char[] input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
