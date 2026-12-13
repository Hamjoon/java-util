package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

public class NumberConversions_isBigDecimalNotZero_25_SBTest {

    @Test
    public void testIsBigDecimalNotZero() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert
        // Non‑zero positive value
        assertTrue(NumberConversions.isBigDecimalNotZero(BigDecimal.TEN, mockConverter));

        // Zero value
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, mockConverter));

        // Zero represented with scale
        assertFalse(NumberConversions.isBigDecimalNotZero(new BigDecimal("0.0000"), mockConverter));

        // Non‑zero negative value
        assertTrue(NumberConversions.isBigDecimalNotZero(new BigDecimal("-5.5"), mockConverter));

        // Verify that a non‑BigDecimal argument results in a ClassCastException
        try {
            NumberConversions.isBigDecimalNotZero("not a BigDecimal", mockConverter);
            fail("Expected ClassCastException when passing a non‑BigDecimal object");
        } catch (ClassCastException expected) {
            // Expected exception – test passes
        }
    }
}
