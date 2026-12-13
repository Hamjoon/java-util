package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class NumberConversions_toDouble_12_SBTest {

    @Test
    public void testToDouble() {
        // Normal Number instances
        assertEquals(42.0, NumberConversions.toDouble(Integer.valueOf(42), null), 0.0);
        assertEquals(3.14, NumberConversions.toDouble(Double.valueOf(3.14), null), 0.0);
        assertEquals(2.5, NumberConversions.toDouble(Float.valueOf(2.5f), null), 0.0);
        assertEquals(1234567890123L, NumberConversions.toDouble(Long.valueOf(1234567890123L), null), 0.0);
        assertEquals(9.99, NumberConversions.toDouble(new java.math.BigDecimal("9.99"), null), 0.0);

        // Converter argument is ignored – use a mock to prove it does not affect the result
        Converter mockConverter = Mockito.mock(Converter.class);
        assertEquals(7.0, NumberConversions.toDouble(Integer.valueOf(7), mockConverter), 0.0);

        // Passing a non‑Number should result in a ClassCastException
        try {
            NumberConversions.toDouble("not a number", null);
            fail("Expected ClassCastException when converting a non‑Number");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
