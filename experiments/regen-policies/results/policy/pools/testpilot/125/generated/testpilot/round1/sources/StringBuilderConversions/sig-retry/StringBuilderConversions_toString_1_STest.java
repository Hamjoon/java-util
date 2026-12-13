package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringBuilderConversions#toString(Object, Converter)}.
 */
public class StringBuilderConversions_toString_1_STest {

    @Test
    public void testToString() {
        // 1. Null input should return null and never invoke the converter.
        Converter nullConverter = mock(Converter.class);
        assertNull(StringBuilderConversions.toString(null, nullConverter));
        verifyNoInteractions(nullConverter);

        // 2. CharSequence (StringBuilder) input should be converted by calling toString()
        //    and the supplied converter must not be used.
        Converter sbConverter = mock(Converter.class);
        StringBuilder sb = new StringBuilder("hello world");
        String sbResult = StringBuilderConversions.toString(sb, sbConverter);
        assertEquals("hello world", sbResult);
        verifyNoInteractions(sbConverter);

        // 3. Non‑CharSequence input (e.g., Integer) should delegate to the converter.
        Converter intConverter = mock(Converter.class);
        Integer input = 12345;
        // note: Converter.convert(source, targetClass)
        when(intConverter.convert(eq(input), eq(String.class))).thenReturn("12345");

        String intResult = StringBuilderConversions.toString(input, intConverter);
        assertEquals("12345", intResult);
        verify(intConverter, times(1)).convert(eq(input), eq(String.class));
        verifyNoMoreInteractions(intConverter);
    }
}
