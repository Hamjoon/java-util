package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toDouble(Object, Converter)}.
 */
public class BooleanConversions_toDouble_11_STest {

    @Test
    public void testToDouble_WithBooleanValues() {
        // Boolean true should become 1.0
        Double dTrue = BooleanConversions.toDouble(Boolean.TRUE, null);
        assertEquals(Double.valueOf(1.0), dTrue);

        // Boolean false should become 0.0
        Double dFalse = BooleanConversions.toDouble(Boolean.FALSE, null);
        assertEquals(Double.valueOf(0.0), dFalse);
    }

    @Test
    public void testToDouble_WithNonBooleanThrowsException() {
        // Non‑boolean values are not supported by BooleanConversions.toDouble and should
        // result in a ClassCastException (or IllegalArgumentException depending on the
        // implementation). The test asserts that an exception is thrown.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.anyString(), Mockito.eq(Double.class)))
               .thenReturn(123.45);

        assertThrows(ClassCastException.class, () -> {
            BooleanConversions.toDouble("123.45", mockConverter);
        });

        // Verify that the mock converter was never invoked because the method fails
        // before delegating to it.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
