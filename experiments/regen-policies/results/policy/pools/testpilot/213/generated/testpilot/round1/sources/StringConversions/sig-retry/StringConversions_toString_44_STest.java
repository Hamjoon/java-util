package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toString(Object, Converter)}.
 */
public class StringConversions_toString_44_STest {

    @Test
    public void testToString() {
        // 1. Null handling – should return the literal "null" without invoking a converter.
        assertEquals("null", StringConversions.toString(null, null));

        // 2. Simple non‑null value – a String is returned unchanged and the converter is not used.
        Converter stringConverter = Mockito.mock(Converter.class);
        String original = "hello world";
        assertEquals(original, StringConversions.toString(original, stringConverter));
        // verify that the mock converter was never touched
        Mockito.verifyNoInteractions(stringConverter);

        // 3. Primitive array – should be rendered as a readable list.
        int[] numbers = {1, 2, 3};
        assertEquals("[1, 2, 3]", StringConversions.toString(numbers, null));

        // 4. Custom object – the supplied Converter must be called and its result returned.
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // the Converter API expects (Object, Class<T>) – we ask for a String result
        Mockito.when(mockConverter.convert(custom, String.class)).thenReturn("converted");

        String converted = StringConversions.toString(custom, mockConverter);
        assertEquals("converted", converted);
        // verify that convert was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(custom, String.class);
    }
}
