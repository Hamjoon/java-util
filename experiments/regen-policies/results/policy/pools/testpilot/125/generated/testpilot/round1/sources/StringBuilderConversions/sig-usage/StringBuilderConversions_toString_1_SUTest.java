package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringBuilderConversions#toString(Object, Converter)}.
 */
public class StringBuilderConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // 1. Null source should return null (no conversion attempted)
        Converter nullConverter = Mockito.mock(Converter.class);
        assertNull(StringBuilderConversions.toString(null, nullConverter));
        Mockito.verifyZeroInteractions(nullConverter);

        // 2. When the source is a StringBuilder the method should return its
        //    toString() value and must NOT invoke the Converter.
        Converter sbConverter = Mockito.mock(Converter.class);
        StringBuilder sb = new StringBuilder("hello world");
        String sbResult = StringBuilderConversions.toString(sb, sbConverter);
        assertEquals("hello world", sbResult);
        Mockito.verifyZeroInteractions(sbConverter);

        // 3. For a non‑StringBuilder object the method should delegate to the
        //    Converter and return whatever the Converter supplies.
        Converter intConverter = Mockito.mock(Converter.class);
        Integer sourceInt = 42;
        Mockito.when(intConverter.convert(sourceInt, String.class)).thenReturn("converted‑42");

        String intResult = StringBuilderConversions.toString(sourceInt, intConverter);
        assertEquals("converted‑42", intResult);
        Mockito.verify(intConverter, Mockito.times(1)).convert(sourceInt, String.class);
    }
}
