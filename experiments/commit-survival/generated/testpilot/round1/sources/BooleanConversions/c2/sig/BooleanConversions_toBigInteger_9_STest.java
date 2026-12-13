package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigInteger;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BooleanConversions_toBigInteger_9_STest {

    @Test
    public void testToBigInteger() {
        // Arrange
        Converter mockConverter = mock(Converter.class);

        // Act & Assert for Boolean.TRUE
        BigInteger resultTrue = BooleanConversions.toBigInteger(Boolean.TRUE, mockConverter);
        assertEquals("Boolean.TRUE should convert to BigInteger.ONE", BigInteger.ONE, resultTrue);
        // Verify that the converter was not used for a direct Boolean conversion
        verifyZeroInteractions(mockConverter);

        // Act & Assert for Boolean.FALSE
        BigInteger resultFalse = BooleanConversions.toBigInteger(Boolean.FALSE, mockConverter);
        assertEquals("Boolean.FALSE should convert to BigInteger.ZERO", BigInteger.ZERO, resultFalse);
        // Still no interaction with the converter
        verifyZeroInteractions(mockConverter);

        // Act & Assert for null input
        BigInteger resultNull = BooleanConversions.toBigInteger(null, mockConverter);
        assertNull("null input should return null", resultNull);
        // No interaction with the converter for null handling either
        verifyZeroInteractions(mockConverter);
    }
}
