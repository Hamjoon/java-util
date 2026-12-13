package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

public class BigDecimalConversions_toString_13_STest {

    @Test
    public void testToString() {
        // Create a mock Converter that will be used for non‑BigDecimal inputs.
        Converter mockConverter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // 1. When the source object is a BigDecimal the method should return the
        //    plain string representation and must NOT delegate to the Converter.
        // --------------------------------------------------------------------
        BigDecimal bd = new BigDecimal("12345.678900");
        String fromBigDecimal = BigDecimalConversions.toString(bd, mockConverter);
        assertEquals("12345.678900", fromBigDecimal);
        // Verify that the mock Converter was never invoked for a BigDecimal.
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(Class.class), Mockito.any());

        // --------------------------------------------------------------------
        // 2. When the source object is NOT a BigDecimal the method should delegate
        //    to the supplied Converter and return whatever the Converter supplies.
        // --------------------------------------------------------------------
        Mockito.when(mockConverter.convert(String.class, 42)).thenReturn("42");
        String fromInteger = BigDecimalConversions.toString(42, mockConverter);
        assertEquals("42", fromInteger);
        // Verify that the Converter was called exactly once with the expected args.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(String.class, 42);

        // --------------------------------------------------------------------
        // 3. When the source object is null the method should return null (no
        //    conversion or delegation should occur).
        // --------------------------------------------------------------------
        String fromNull = BigDecimalConversions.toString(null, mockConverter);
        assertNull(fromNull);
        // No additional interactions should have been recorded beyond the ones
        // already verified.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
