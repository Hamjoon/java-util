package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

public class BigIntegerConversions_toLocalDateTime_10_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a known epoch‑millisecond value and a mock Converter (with options stubbed)
        long epochMilli = 1_609_459_200_123L; // 2021‑01‑01T00:00:00.123Z
        BigInteger bigInt = BigInteger.valueOf(epochMilli);
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        // Stub the options to return the system default ZoneId (the same zone used in the expected value)
        when(options.getZoneId()).thenReturn(ZoneId.systemDefault());
        when(converter.getOptions()).thenReturn(options);

        // Act
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(bigInt, converter);

        // Assert – compare with the value produced by the JDK conversion logic
        LocalDateTime expected = Instant.ofEpochMilli(epochMilli)
                                         .atZone(ZoneId.systemDefault())
                                         .toLocalDateTime();
        assertEquals(expected, actual);

        // Additional check for a negative epoch‑millisecond value
        long negativeEpochMilli = -123_456_789L;
        BigInteger negativeBigInt = BigInteger.valueOf(negativeEpochMilli);
        LocalDateTime actualNeg = BigIntegerConversions.toLocalDateTime(negativeBigInt, converter);
        LocalDateTime expectedNeg = Instant.ofEpochMilli(negativeEpochMilli)
                                           .atZone(ZoneId.systemDefault())
                                           .toLocalDateTime();
        assertEquals(expectedNeg, actualNeg);
    }
}
