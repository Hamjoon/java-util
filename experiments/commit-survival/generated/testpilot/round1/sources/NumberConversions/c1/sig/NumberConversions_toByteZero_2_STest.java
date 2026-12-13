// Use this package and copy the imports your test needs.
package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// com.cedarsoftware.util.convert.NumberConversions
// static Byte toByteZero(Object from, Converter converter)
public class NumberConversions_toByteZero_2_STest {

    @Test
    public void testToByteZero() {
        // -----------------------------------------------------------------
        // 1) Successful conversion – the mock Converter returns a non‑zero Byte.
        // -----------------------------------------------------------------
        Converter mockSuccess = Mockito.mock(Converter.class);
        Mockito.when(mockSuccess.convert(Mockito.any(), Mockito.eq(Byte.class)))
               .thenReturn(Byte.valueOf((byte) 7));

        Byte resultSuccess = NumberConversions.toByteZero(123, mockSuccess);
        assertEquals(Byte.valueOf((byte) 7), resultSuccess);

        // -----------------------------------------------------------------
        // 2) Converter returns null – the method should fall back to zero.
        // -----------------------------------------------------------------
        Converter mockNull = Mockito.mock(Converter.class);
        Mockito.when(mockNull.convert(Mockito.eq("notNumber"), Mockito.eq(Byte.class)))
               .thenReturn(null);

        Byte resultNull = NumberConversions.toByteZero("notNumber", mockNull);
        assertEquals(Byte.valueOf((byte) 0), resultNull);

        // -----------------------------------------------------------------
        // 3) Input object is null – should return zero and never call the converter.
        // -----------------------------------------------------------------
        Converter mockNoCall = Mockito.mock(Converter.class);
        Byte resultNullInput = NumberConversions.toByteZero(null, mockNoCall);
        assertEquals(Byte.valueOf((byte) 0), resultNullInput);
        Mockito.verify(mockNoCall, Mockito.never()).convert(Mockito.any(), Mockito.any());
    }
}
