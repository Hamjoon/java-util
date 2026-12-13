package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

public class BooleanConversions_toBigDecimal_8_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true Boolean should yield BigDecimal.ONE
        BigDecimal trueResult = BooleanConversions.toBigDecimal(Boolean.TRUE, mockConverter);
        assertEquals(BigDecimal.ONE, trueResult);

        // Act & Assert – false Boolean should yield BigDecimal.ZERO
        BigDecimal falseResult = BooleanConversions.toBigDecimal(Boolean.FALSE, mockConverter);
        assertEquals(BigDecimal.ZERO, falseResult);

        // Verify that the converter is never used (method ignores it)
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert – non‑Boolean input should throw ClassCastException
        try {
            BooleanConversions.toBigDecimal("not a boolean", mockConverter);
            fail("Expected ClassCastException for non‑Boolean input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
