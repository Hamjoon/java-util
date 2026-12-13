package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toInt(Object, Converter)}.
 */
public class StringConversions_toInt_4_STest {

    @Test
    public void testToInt() {
        // Create a mock Converter that will be consulted only when the built‑in conversion cannot handle the input.
        Converter converter = Mockito.mock(Converter.class);

        // 1) Numeric String – should be parsed directly, converter must NOT be invoked.
        Integer fromNumericString = StringConversions.toInt("456", converter);
        assertEquals(Integer.valueOf(456), fromNumericString);
        Mockito.verify(converter, Mockito.never()).convert(Mockito.any(), Mockito.eq(Integer.class));

        // 2) Non‑numeric String – built‑in conversion fails, converter should be called and its result returned.
        Mockito.when(converter.convert("abc", Integer.class)).thenReturn(99);
        Integer fromNonNumericString = StringConversions.toInt("abc", converter);
        assertEquals(Integer.valueOf(99), fromNonNumericString);
        Mockito.verify(converter, Mockito.times(1)).convert("abc", Integer.class);

        // 3) Arbitrary Object – built‑in conversion cannot handle it, converter must be used.
        Object customObj = new Object();
        Mockito.when(converter.convert(customObj, Integer.class)).thenReturn(7);
        Integer fromObject = StringConversions.toInt(customObj, converter);
        assertEquals(Integer.valueOf(7), fromObject);
        Mockito.verify(converter, Mockito.times(1)).convert(customObj, Integer.class);
    }
}
