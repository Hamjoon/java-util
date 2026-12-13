package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Duration;

import static org.junit.Assert.*;

public class BigIntegerConversions_toDuration_13_STest {

    @Test
    public void testToDuration() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger bigInt = new BigInteger("42");

        // Act
        Duration result = BigIntegerConversions.toDuration(bigInt, mockConverter);

        // Assert – the BigInteger should be interpreted as seconds.
        assertEquals(Duration.ofSeconds(42), result);

        // The supplied Converter should not be invoked for a direct BigInteger conversion.
        Mockito.verifyZeroInteractions(mockConverter);

        // Additional sanity check: null input should yield null.
        assertNull(BigIntegerConversions.toDuration(null, mockConverter));
    }
}
