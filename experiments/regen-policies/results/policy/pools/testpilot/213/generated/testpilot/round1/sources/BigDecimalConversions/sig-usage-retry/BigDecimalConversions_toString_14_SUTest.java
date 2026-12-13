package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

/**
 * Tests for {@link BigDecimalConversions#toString(Object, Converter)}.
 */
public class BigDecimalConversions_toString_14_SUTest {

    @Test
    public void testToString_WithBigDecimal_ReturnsPlainStringAndDoesNotUseConverter() {
        // -----------------------------------------------------------------
        // 1. When the source object is a BigDecimal the method should return
        //    its plain string representation and must NOT invoke the Converter.
        // -----------------------------------------------------------------
        BigDecimal bd = new BigDecimal("12345.6789");
        Converter mockConverter = Mockito.mock(Converter.class);

        String result = BigDecimalConversions.toString(bd, mockConverter);
        assertEquals("12345.6789", result);

        // The converter must not be used for a true BigDecimal instance.
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToString_WithNonBigDecimal_ThrowsClassCastException() {
        // -----------------------------------------------------------------
        // 2. When the source object is NOT a BigDecimal the current implementation
        //    throws a ClassCastException (it attempts to cast before delegating).
        //    The test verifies that this exception is indeed thrown.
        // -----------------------------------------------------------------
        Integer intValue = 42;
        Converter mockConverter = Mockito.mock(Converter.class);

        // The method is expected to throw a ClassCastException for non‑BigDecimal input.
        assertThrows(ClassCastException.class, () -> BigDecimalConversions.toString(intValue, mockConverter));

        // No interaction with the converter should have occurred because the cast fails first.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
