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

        // BigInteger
        BigInteger bigInt = new BigInteger("123456789012345678901234567890");
        assertEquals(new BigDecimal(bigInt),
                NumberConversions.integerTypeToBigDecimal(bigInt, mockConverter));

        // Null input should yield null
        assertNull(NumberConversions.integerTypeToBigDecimal(null, mockConverter));

        // Non‑integer numeric type (e.g., Double) should also yield null
        assertNull(NumberConversions.integerTypeToBigDecimal(Double.valueOf(1.23), mockConverter));
    }
}
