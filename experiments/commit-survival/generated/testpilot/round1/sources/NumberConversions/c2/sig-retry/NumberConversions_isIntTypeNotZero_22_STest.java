package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_isIntTypeNotZero_22_STest {

    @Test
    public void testIsIntTypeNotZero() {
        // Mock a Converter that can turn a String into an Integer
        Converter mockConverter = Mockito.mock(Converter.class);
        // Note: Converter.convert(source, targetClass)
        Mockito.when(mockConverter.convert("7", Integer.class)).thenReturn(7);
        Mockito.when(mockConverter.convert("0", Integer.class)).thenReturn(0);
        Mockito.when(mockConverter.convert("abc", Integer.class)).thenReturn(null);

        // Direct integer types
        assertTrue(NumberConversions.isIntTypeNotZero(Integer.valueOf(5), mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(Integer.valueOf(0), mockConverter));

        // Long values (still considered integer types)
        assertTrue(NumberConversions.isIntTypeNotZero(Long.valueOf(10L), mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(Long.valueOf(0L), mockConverter));

        // Byte and Short values
        assertFalse(NumberConversions.isIntTypeNotZero(Byte.valueOf((byte) 0), mockConverter));
        assertTrue(NumberConversions.isIntTypeNotZero(Short.valueOf((short) 2), mockConverter));

        // Non‑integer numeric type should be treated as not an int type
        assertFalse(NumberConversions.isIntTypeNotZero(Double.valueOf(3.14), mockConverter));

        // String values that rely on the Converter
        assertTrue(NumberConversions.isIntTypeNotZero("7", mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero("0", mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero("abc", mockConverter));
    }
}
