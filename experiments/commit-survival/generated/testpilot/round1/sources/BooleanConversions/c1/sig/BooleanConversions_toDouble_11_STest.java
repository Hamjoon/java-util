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
    public void testToDouble() {
        // Boolean true should become 1.0
        Double dTrue = BooleanConversions.toDouble(Boolean.TRUE, null);
        assertEquals(Double.valueOf(1.0), dTrue);

        // Boolean false should become 0.0
        Double dFalse = BooleanConversions.toDouble(Boolean.FALSE, null);
        assertEquals(Double.valueOf(0.0), dFalse);

        // Non‑boolean values should be delegated to the supplied Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123.45", Double.class)).thenReturn(123.45);

        Double dString = BooleanConversions.toDouble("123.45", mockConverter);
        assertEquals(Double.valueOf(123.45), dString);

        // Verify that the mock converter was actually invoked.
        Mockito.verify(mockConverter).convert("123.45", Double.class);
    }
}
