package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toString(Object, Converter)}.
 */
public class BigDecimalConversions_toString_13_SUTest {

    @Test
    public void testToString() {
        // -----------------------------------------------------------------
        // 1. Null source value – should return null (no conversion attempted)
        // -----------------------------------------------------------------
        Converter nullConverter = Mockito.mock(Converter.class);
        assertNull("Converting a null value should yield null",
                BigDecimalConversions.toString(null, nullConverter));
        // No interaction with the converter is expected
        Mockito.verifyNoInteractions(nullConverter);

        // -----------------------------------------------------------------
        // 2. Source is a BigDecimal – should return its plain string representation
        //    and must NOT invoke the supplied Converter.
        // -----------------------------------------------------------------
        java.math.BigDecimal bd = new java.math.BigDecimal("123.456");
        Converter bdConverter = Mockito.mock(Converter.class);
        String bdResult = BigDecimalConversions.toString(bd, bdConverter);
        assertEquals("BigDecimal should be converted using its own toString()",
                "123.456", bdResult);
        // The converter must remain untouched
        Mockito.verifyNoInteractions(bdConverter);

        // -----------------------------------------------------------------
        // 3. Source is NOT a BigDecimal – the method should delegate to the
        //    Converter's convert method and return whatever the converter supplies.
        // -----------------------------------------------------------------
        Object nonBd = new Object();
        Converter delegatingConverter = Mockito.mock(Converter.class);
        Mockito.when(delegatingConverter.convert(nonBd, String.class))
                .thenReturn("delegated-result");

        String delegatedResult = BigDecimalConversions.toString(nonBd, delegatingConverter);
        assertEquals("When source is not a BigDecimal the converter should be used",
                "delegated-result", delegatedResult);

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(delegatingConverter).convert(nonBd, String.class);
        Mockito.verifyNoMoreInteractions(delegatingConverter);
    }
}
