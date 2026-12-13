package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;

import static org.junit.Assert.*;

public class BooleanConversions_toBigDecimal_8_SBTest {

    @Test
    public void testToBigDecimal() {
        // true should map to BigDecimal.ONE
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal trueResult = BooleanConversions.toBigDecimal(Boolean.TRUE, mockConverter);
        assertEquals(BigDecimal.ONE, trueResult);

        // false should map to BigDecimal.ZERO
        BigDecimal falseResult = BooleanConversions.toBigDecimal(Boolean.FALSE, null);
        assertEquals(BigDecimal.ZERO, falseResult);

        // Passing a non‑Boolean should throw ClassCastException
        try {
            BooleanConversions.toBigDecimal("not a boolean", null);
            fail("Expected ClassCastException when converting a non‑Boolean");
        } catch (ClassCastException expected) {
            // expected exception
        }

        // Passing a null Boolean should throw NullPointerException
        try {
            BooleanConversions.toBigDecimal(null, null);
            fail("Expected NullPointerException when converting a null Boolean");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
