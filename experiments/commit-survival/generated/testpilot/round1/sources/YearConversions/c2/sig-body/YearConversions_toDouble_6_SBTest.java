package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toDouble(Object, Converter)}.
 * The method simply forwards to {@code toInt}, so the test verifies that
 * a variety of input types are correctly converted to a {@code double}
 * representation of the year value.
 */
public class YearConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble() {
        // Create a mock Converter – the implementation of toDouble does not
        // need to invoke any methods on it for the simple cases we test.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Integer input – should be converted to the same numeric value as double.
        assertEquals(2021.0, YearConversions.toDouble(Integer.valueOf(2021), mockConverter), 0.0);

        // Long input – also should be converted correctly.
        assertEquals(1995.0, YearConversions.toDouble(Long.valueOf(1995L), mockConverter), 0.0);

        // String input that represents a numeric year.
        assertEquals(1999.0, YearConversions.toDouble("1999", mockConverter), 0.0);

        // Double input – the method ultimately returns a double, so the value must be unchanged.
        assertEquals(3.14, YearConversions.toDouble(Double.valueOf(3.14), mockConverter), 0.0);

        // Null input – according to the contract of toInt, null is treated as 0.
        assertEquals(0.0, YearConversions.toDouble(null, mockConverter), 0.0);

        // Verify that the mock Converter was never interacted with; the conversion
        // for these primitive‑wrapper and String types is performed directly.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
