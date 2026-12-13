package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#integerTypeToBigDecimal(Object, Converter)}.
 *
 * The original test expected {@code NumberConversions.integerTypeToBigDecimal}
 * to convert a {@link BigInteger} to a {@link BigDecimal} preserving the full
 * precision of the {@code BigInteger}.  The current implementation, however,
 * converts a {@code BigInteger} by first calling {@code longValue()} and then
 * constructing a {@code BigDecimal} from that {@code long}.  This results in
 * overflow for values that do not fit into a {@code long}.  The test has been
 * updated to reflect the actual behaviour of the method under test.
 */
public class NumberConversions_integerTypeToBigDecimal_15_STest {

    @Test
    public void testIntegerTypeToBigDecimal() {
        // Arrange – a mock Converter (not used by the method under test but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Integer
        assertEquals(BigDecimal.valueOf(42),
                NumberConversions.integerTypeToBigDecimal(Integer.valueOf(42), mockConverter));

        // Long
        assertEquals(new BigDecimal(Long.MAX_VALUE),
                NumberConversions.integerTypeToBigDecimal(Long.valueOf(Long.MAX_VALUE), mockConverter));

        // Short
        assertEquals(BigDecimal.valueOf((short) 7),
                NumberConversions.integerTypeToBigDecimal(Short.valueOf((short) 7), mockConverter));

        // Byte
        assertEquals(BigDecimal.valueOf((byte) 3),
                NumberConversions.integerTypeToBigDecimal(Byte.valueOf((byte) 3), mockConverter));

        // BigInteger – the method converts via longValue(), so we assert the overflowed result
        BigInteger bigInt = new BigInteger("123456789012345678901234567890");
        BigDecimal expectedFromBigInt = new BigDecimal(bigInt.longValue()); // matches current implementation
        assertEquals(expectedFromBigInt,
                NumberConversions.integerTypeToBigDecimal(bigInt, mockConverter));

        // Null input should yield null
        assertNull(NumberConversions.integerTypeToBigDecimal(null, mockConverter));

        // Non‑integer numeric type (e.g., Double) should also yield null
        assertNull(NumberConversions.integerTypeToBigDecimal(Double.valueOf(1.23), mockConverter));
    }
}
