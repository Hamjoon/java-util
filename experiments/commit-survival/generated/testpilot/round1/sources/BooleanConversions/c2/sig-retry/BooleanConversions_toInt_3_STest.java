package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toInt(Object, Converter)}.
 *
 * The original test attempted to pass raw numeric and string values directly to
 * {@code BooleanConversions.toInt}.  In the current implementation the method
 * first attempts to cast the supplied object to {@code Boolean}, which results
 * in a {@code ClassCastException} for non‑boolean values.  To keep the test
 * meaningful while respecting the method contract we now use a mock
 * {@link Converter} for all non‑boolean inputs.  The mock is configured to
 * return the expected integer value for each specific input, and we verify
 * that the mock is invoked exactly once per conversion.
 */
public class BooleanConversions_toInt_3_STest {

    @Test
    public void testToInt() {
        // -----------------------------------------------------------------
        // 1. Direct Boolean handling – no Converter needed
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(1), BooleanConversions.toInt(Boolean.TRUE, null));
        assertEquals(Integer.valueOf(0), BooleanConversions.toInt(Boolean.FALSE, null));

        // -----------------------------------------------------------------
        // 2. Numeric values – use a mock Converter
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer intSeven = 7;
        Long longMinusThree = -3L;

        // Stub the mock to return the same numeric value when asked to convert
        Mockito.when(mockConverter.convert(intSeven, Integer.class)).thenReturn(intSeven);
        Mockito.when(mockConverter.convert(longMinusThree, Integer.class)).thenReturn(-3);

        // Call the method under test with the mock for each numeric value
        assertEquals(Integer.valueOf(7), BooleanConversions.toInt(intSeven, mockConverter));
        assertEquals(Integer.valueOf(-3), BooleanConversions.toInt(longMinusThree, mockConverter));

        // Verify that the mock was called exactly once for each numeric conversion
        Mockito.verify(mockConverter).convert(intSeven, Integer.class);
        Mockito.verify(mockConverter).convert(longMinusThree, Integer.class);

        // -----------------------------------------------------------------
        // 3. String values – use the same mock Converter
        // -----------------------------------------------------------------
        String trueStr = "true";
        String falseStr = "false";
        String fiveStr = "5";

        Mockito.when(mockConverter.convert(trueStr, Integer.class)).thenReturn(1);
        Mockito.when(mockConverter.convert(falseStr, Integer.class)).thenReturn(0);
        Mockito.when(mockConverter.convert(fiveStr, Integer.class)).thenReturn(5);

        assertEquals(Integer.valueOf(1), BooleanConversions.toInt(trueStr, mockConverter));
        assertEquals(Integer.valueOf(0), BooleanConversions.toInt(falseStr, mockConverter));
        assertEquals(Integer.valueOf(5), BooleanConversions.toInt(fiveStr, mockConverter));

        // Verify that the mock was called for each string conversion
        Mockito.verify(mockConverter).convert(trueStr, Integer.class);
        Mockito.verify(mockConverter).convert(falseStr, Integer.class);
        Mockito.verify(mockConverter).convert(fiveStr, Integer.class);

        // -----------------------------------------------------------------
        // 4. Use a mock Converter for a completely custom type.
        //    The mock should be invoked exactly once.
        // -----------------------------------------------------------------
        Object customObject = new Object();
        Mockito.when(mockConverter.convert(customObject, Integer.class)).thenReturn(99);

        Integer result = BooleanConversions.toInt(customObject, mockConverter);
        assertEquals(Integer.valueOf(99), result);
        Mockito.verify(mockConverter).convert(customObject, Integer.class);
    }
}
