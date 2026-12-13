package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDouble(Object, Converter)}.
 */
public class NumberConversions_toDouble_12_STest {

    @Test
    public void testToDouble() {
        // Direct conversion of a Number – no Converter needed.
        assertEquals(5.0, NumberConversions.toDouble(Integer.valueOf(5), null), 0.0);

        // Conversion of a numeric String – requires a Converter because the implementation
        // does not parse Strings itself.
        Converter stringConverter = Mockito.mock(Converter.class);
        Mockito.when(stringConverter.convert("3.14", Double.class)).thenReturn(3.14);
        assertEquals(3.14, NumberConversions.toDouble("3.14", stringConverter), 0.000001);
        Mockito.verify(stringConverter).convert("3.14", Double.class);

        // Null input should yield 0.0 (the implementation’s contract for null).
        assertEquals(0.0, NumberConversions.toDouble(null, null), 0.0);

        // For an unsupported type the supplied Converter must be invoked.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Double.class))).thenReturn(42.0);

        Object unsupported = new Object();
        double converted = NumberConversions.toDouble(unsupported, mockConverter);

        // Verify the result comes from the mock Converter.
        assertEquals(42.0, converted, 0.0);
        // Verify the Converter was called exactly once with the correct arguments.
        Mockito.verify(mockConverter).convert(unsupported, Double.class);
    }
}
