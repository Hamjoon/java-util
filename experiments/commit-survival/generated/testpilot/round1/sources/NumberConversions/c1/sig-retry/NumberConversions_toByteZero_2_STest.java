// Use this package and copy the imports your test needs.
package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link NumberConversions#toByteZero(Object, Converter)}.
 *
 * The original test stubbed the converter with a specific {@code Byte.class}
 * argument, but {@code NumberConversions.toByteZero} invokes the converter
 * with the primitive {@code byte.class}.  Because the stub did not match,
 * the mock returned {@code null} and the method fell back to {@code 0}.
 *
 * The fix relaxes the second argument matcher to {@code any(Class.class)},
 * ensuring the stub is applied regardless of whether the primitive or wrapper
 * class is used.
 */
public class NumberConversions_toByteZero_2_STest {

    @Test
    public void testToByteZero() {
        // -----------------------------------------------------------------
        // 1) Successful conversion – the mock Converter returns a non‑zero Byte.
        // -----------------------------------------------------------------
        Converter mockSuccess = Mockito.mock(Converter.class);
        // Match any target type (Byte.class or byte.class)
        Mockito.when(mockSuccess.convert(Mockito.any(), Mockito.any(Class.class)))
               .thenReturn(Byte.valueOf((byte) 7));

        Byte resultSuccess = NumberConversions.toByteZero(123, mockSuccess);
        assertEquals(Byte.valueOf((byte) 7), resultSuccess);

        // -----------------------------------------------------------------
        // 2) Converter returns null – the method should fall back to zero.
        // -----------------------------------------------------------------
        Converter mockNull = Mockito.mock(Converter.class);
        // Stub to return null for any target type
        Mockito.when(mockNull.convert(Mockito.eq("notNumber"), Mockito.any(Class.class)))
               .thenReturn(null);

        Byte resultNull = NumberConversions.toByteZero("notNumber", mockNull);
        assertEquals(Byte.valueOf((byte) 0), resultNull);

        // -----------------------------------------------------------------
        // 3) Input object is null – should return zero and never call the converter.
        // -----------------------------------------------------------------
        Converter mockNoCall = Mockito.mock(Converter.class);
        Byte resultNullInput = NumberConversions.toByteZero(null, mockNoCall);
        assertEquals(Byte.valueOf((byte) 0), resultNullInput);
        Mockito.verify(mockNoCall, Mockito.never())
               .convert(Mockito.any(), Mockito.any());
    }
}
