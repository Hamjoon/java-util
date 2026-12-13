package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Instant;

/**
 * Tests the static {@code toBigInteger(Object, Converter)} method of {@link TimestampConversions}.
 */
public class TimestampConversions_toBigInteger_3_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: a known Timestamp and a mock Converter that returns a predetermined BigInteger.
        Timestamp ts = new Timestamp(12_345L);               // 12,345 milliseconds after epoch
        Instant expectedInstant = ts.toInstant();            // the Instant that should be passed on
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger expectedResult = new BigInteger("987654321");

        // Stub the mock to return the expectedResult when called with the exact Instant and target type.
        Mockito.when(mockConverter.convert(Mockito.eq(expectedInstant), Mockito.eq(BigInteger.class)))
               .thenReturn(expectedResult);

        // Act: invoke the method under test.
        BigInteger actualResult = TimestampConversions.toBigInteger(ts, mockConverter);

        // Assert: the result matches the stubbed value and the converter was invoked correctly.
        assertEquals("The returned BigInteger should be the one supplied by the mock Converter",
                     expectedResult, actualResult);
        Mockito.verify(mockConverter).convert(expectedInstant, BigInteger.class);
    }
}
