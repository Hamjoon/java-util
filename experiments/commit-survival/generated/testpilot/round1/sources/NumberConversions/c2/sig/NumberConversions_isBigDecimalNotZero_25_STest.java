package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

/**
 * Tests for {@link NumberConversions#isBigDecimalNotZero(Object, Converter)}.
 * The method should return {@code true} only when the supplied object is a {@link BigDecimal}
 * whose value is not zero. All other inputs – {@code null}, non‑BigDecimal objects,
 * or a zero {@code BigDecimal} – must result in {@code false}.
 */
public class NumberConversions_isBigDecimalNotZero_25_STest {

    @Test
    public void testIsBigDecimalNotZero() {
        // Arrange – a mock Converter (the method under test should not invoke it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input → false
        assertFalse(NumberConversions.isBigDecimalNotZero(null, mockConverter));

        // 2. Zero BigDecimal (exact zero) → false
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, mockConverter));

        // 3. Zero BigDecimal created from a string with scale → false
        assertFalse(NumberConversions.isBigDecimalNotZero(new BigDecimal("0.00"), mockConverter));

        // 4. Positive non‑zero BigDecimal → true
        assertTrue(NumberConversions.isBigDecimalNotZero(new BigDecimal("123.45"), mockConverter));

        // 5. Negative non‑zero BigDecimal → true
        assertTrue(NumberConversions.isBigDecimalNotZero(new BigDecimal("-0.001"), mockConverter));

        // 6. Non‑BigDecimal object (e.g., Integer) → false
        assertFalse(NumberConversions.isBigDecimalNotZero(Integer.valueOf(5), mockConverter));

        // 7. Non‑BigDecimal object (e.g., String) → false
        assertFalse(NumberConversions.isBigDecimalNotZero("123.45", mockConverter));

        // Verify that the mock Converter was never used – the method should rely solely on instanceof checks.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
