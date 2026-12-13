package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

public class BigDecimalConversions_toBigInteger_12_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method

        // 1. Normal conversion – positive value with fractional part (truncates toward zero)
        BigDecimal bdPos = new BigDecimal("123.987");
        BigInteger expectedPos = new BigInteger("123");
        assertEquals("Positive BigDecimal should truncate fractional part",
                expectedPos, BigDecimalConversions.toBigInteger(bdPos, mockConverter));

        // 2. Normal conversion – negative value with fractional part (truncates toward zero)
        BigDecimal bdNeg = new BigDecimal("-45.67");
        BigInteger expectedNeg = new BigInteger("-45");
        assertEquals("Negative BigDecimal should truncate fractional part",
                expectedNeg, BigDecimalConversions.toBigInteger(bdNeg, mockConverter));

        // 3. Whole number conversion – no fractional part
        BigDecimal bdWhole = new BigDecimal("1000");
        BigInteger expectedWhole = new BigInteger("1000");
        assertEquals("Whole number BigDecimal should convert unchanged",
                expectedWhole, BigDecimalConversions.toBigInteger(bdWhole, mockConverter));

        // 4. Null input should throw NullPointerException
        try {
            BigDecimalConversions.toBigInteger(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException e) {
            // expected
        }

        // 5. Non‑BigDecimal input should throw ClassCastException
        try {
            BigDecimalConversions.toBigInteger(Integer.valueOf(5), mockConverter);
            fail("Expected ClassCastException for non‑BigDecimal input");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
