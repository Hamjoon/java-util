package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for NumberConversions.isBigDecimalNotZero(Object, Converter)
 */
public class NumberConversions_isBigDecimalNotZero_25_STest {

    @Test
    public void testIsBigDecimalNotZero() {
        // Mock a Converter that can turn specific String values into BigDecimal instances.
        // For any value that we do not explicitly handle we return BigDecimal.ZERO
        // to avoid a NullPointerException inside NumberConversions.isBigDecimalNotZero.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(BigDecimal.class)))
                .thenAnswer(invocation -> {
                    Object arg = invocation.getArgument(0);
                    if ("10".equals(arg)) {
                        return new BigDecimal("10");
                    }
                    if ("0".equals(arg)) {
                        return BigDecimal.ZERO;
                    }
                    // any other value cannot be converted to a BigDecimal – treat as zero
                    return BigDecimal.ZERO;
                });

        // Null input should be treated as zero → false
        assertFalse(NumberConversions.isBigDecimalNotZero(null, mockConverter));

        // Direct BigDecimal zero values → false
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, mockConverter));
        assertFalse(NumberConversions.isBigDecimalNotZero(new BigDecimal("0.00"), mockConverter));

        // Direct non‑zero BigDecimal → true
        assertTrue(NumberConversions.isBigDecimalNotZero(new BigDecimal("5.5"), mockConverter));

        // Convertible String "10" → non‑zero BigDecimal → true
        assertTrue(NumberConversions.isBigDecimalNotZero("10", mockConverter));

        // Convertible String "0" → zero BigDecimal → false
        assertFalse(NumberConversions.isBigDecimalNotZero("0", mockConverter));

        // Non‑convertible String → conversion yields zero (instead of null) → false
        assertFalse(NumberConversions.isBigDecimalNotZero("abc", mockConverter));
    }
}
