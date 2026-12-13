package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import java.math.BigInteger;
import static org.junit.Assert.*;

public class LocalDateTimeConversions_toBigInteger_14_STest {

    @Test
    public void testToBigInteger() {
        // Arrange: a Converter mock (not used by the implementation for LocalDateTime)
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act & Assert: epoch start (1970‑01‑01T00:00:00) should convert to 0
        LocalDateTime epochStart = LocalDateTime.of(1970, 1, 1, 0, 0, 0);
        BigInteger resultZero = LocalDateTimeConversions.toBigInteger(epochStart, mockConverter);
        assertEquals(BigInteger.ZERO, resultZero);

        // Act & Assert: one second after epoch should convert to 1
        LocalDateTime oneSecondLater = LocalDateTime.of(1970, 1, 1, 0, 0, 1);
        BigInteger resultOne = LocalDateTimeConversions.toBigInteger(oneSecondLater, mockConverter);
        assertEquals(BigInteger.ONE, resultOne);
    }
}
