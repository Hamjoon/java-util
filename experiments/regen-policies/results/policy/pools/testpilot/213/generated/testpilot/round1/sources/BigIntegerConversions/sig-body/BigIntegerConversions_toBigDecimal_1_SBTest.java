package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.math.BigDecimal;

public class BigIntegerConversions_toBigDecimal_1_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known BigInteger value and a mock Converter (not used by the method)
        BigInteger bigInt = new BigInteger("123456789012345678901234567890");
        BigDecimal expected = new BigDecimal(bigInt);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        BigDecimal actual = BigIntegerConversions.toBigDecimal(bigInt, mockConverter);

        // Assert: the result should be exactly the expected BigDecimal
        assertEquals("Conversion from BigInteger to BigDecimal should produce the correct value",
                     expected, actual);
    }
}
