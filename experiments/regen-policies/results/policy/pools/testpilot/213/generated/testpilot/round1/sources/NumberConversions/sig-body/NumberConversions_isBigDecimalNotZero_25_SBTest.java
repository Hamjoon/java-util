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
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – non‑zero positive value
        assertTrue(NumberConversions.isBigDecimalNotZero(new BigDecimal("123.45"), mockConverter));

        // Act & Assert – non‑zero negative value
        assertTrue(NumberConversions.isBigDecimalNotZero(new BigDecimal("-0.001"), mockConverter));

        // Act & Assert – zero value should return false
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, mockConverter));

        // Act & Assert – passing a non‑BigDecimal should throw ClassCastException
        try {
            NumberConversions.isBigDecimalNotZero("not a BigDecimal", mockConverter);
            fail("Expected ClassCastException when argument is not a BigDecimal");
        } catch (ClassCastException expected) {
            // expected exception – test passes
        }
    }
}
