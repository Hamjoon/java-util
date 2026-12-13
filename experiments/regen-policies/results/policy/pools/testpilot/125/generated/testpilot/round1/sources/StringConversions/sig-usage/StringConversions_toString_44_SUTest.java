package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toString(Object, Converter)}.
 */
public class StringConversions_toString_44_SUTest {

    @Test
    public void testToString() {
        /* -------------------------------------------------
         *  1. Normal object conversion – the Converter should be
         *     invoked and its result returned.
         * ------------------------------------------------- */
        Converter intConverter = Mockito.mock(Converter.class);
        Mockito.when(intConverter.convert(123, String.class)).thenReturn("123");

        String intResult = StringConversions.toString(123, intConverter);
        assertEquals("123", intResult);
        Mockito.verify(intConverter, Mockito.times(1)).convert(123, String.class);
        Mockito.verifyNoMoreInteractions(intConverter);

        /* -------------------------------------------------
         *  2. Input already a String – the method must return the
         *     original instance without delegating to the Converter.
         * ------------------------------------------------- */
        Converter stringConverter = Mockito.mock(Converter.class);
        String original = "already a string";

        String stringResult = StringConversions.toString(original, stringConverter);
        assertSame("The original String instance should be returned unchanged", original, stringResult);
        // No interaction with the mock is expected.
        Mockito.verifyZeroInteractions(stringConverter);

        /* -------------------------------------------------
         *  3. Null input – the method should return null and not
         *     call the Converter.
         * ------------------------------------------------- */
        Converter nullConverter = Mockito.mock(Converter.class);
        assertNull("Null input must produce null output", StringConversions.toString(null, nullConverter));
        Mockito.verifyZeroInteractions(nullConverter);
    }
}
