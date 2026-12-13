package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.math.BigDecimal;

/**
 * Tests for {@link BigIntegerConversions#toBigDecimal(Object, Converter)}.
 */
public class BigIntegerConversions_toBigDecimal_1_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter (not used by the method but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Normal conversion from BigInteger to BigDecimal
        BigInteger bi = new BigInteger("12345678901234567890");
        BigDecimal expected = new BigDecimal(bi);
        BigDecimal actual = BigIntegerConversions.toBigDecimal(bi, mockConverter);
        assertEquals("BigDecimal value should match the BigInteger source", expected, actual);

        // 2. Null source should result in NullPointerException
        try {
            BigIntegerConversions.toBigDecimal(null, mockConverter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException e) {
            // expected – nothing to do
        }

        // 3. Invalid source type should result in ClassCastException
        try {
            BigIntegerConversions.toBigDecimal("not a BigInteger", mockConverter);
            fail("Expected ClassCastException when source is not a BigInteger");
        } catch (ClassCastException e) {
            // expected – nothing to do
        }
    }
}
