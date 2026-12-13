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
    public void testToString() {
        // -----------------------------------------------------------------
        // 1. When the source object is a BigDecimal the method should return
        //    its plain string representation and must NOT invoke the Converter.
        // -----------------------------------------------------------------
        BigDecimal bd = new BigDecimal("12345.6789");
        Converter mockConverter = Mockito.mock(Converter.class);

        String fromBigDecimal = BigDecimalConversions.toString(bd, mockConverter);
        assertEquals("12345.6789", fromBigDecimal);
        // The converter must not be used for a true BigDecimal instance.
        Mockito.verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2. When the source object is NOT a BigDecimal the method should
        //    delegate to the supplied Converter.  We verify the delegation
        //    and the returned value.
        // -----------------------------------------------------------------
        Integer intValue = 42;
        Converter mockConverter2 = Mockito.mock(Converter.class);
        Mockito.when(mockConverter2.convert(intValue, String.class)).thenReturn("42");

        String fromInteger = BigDecimalConversions.toString(intValue, mockConverter2);
        assertEquals("42", fromInteger);
        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter2).convert(intValue, String.class);
        Mockito.verifyNoMoreInteractions(mockConverter2);
    }
}
