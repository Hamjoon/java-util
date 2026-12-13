package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

public class BigIntegerConversions_toOffsetDateTime_11_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should return null
        assertNull("Null source should produce null OffsetDateTime",
                BigIntegerConversions.toOffsetDateTime(null, mockConverter));

        // 2. Valid BigInteger representing epoch milliseconds
        // 1609459200000L = 2021-01-01T00:00:00Z
        BigInteger epochMilli = BigInteger.valueOf(1609459200000L);
        OffsetDateTime expected = Instant.ofEpochMilli(epochMilli.longValueExact())
                                          .atOffset(ZoneOffset.UTC);

        OffsetDateTime actual = BigIntegerConversions.toOffsetDateTime(epochMilli, mockConverter);

        assertNotNull("Conversion should not return null for a valid BigInteger", actual);
        assertEquals("OffsetDateTime conversion from epoch milliseconds is incorrect",
                     expected, actual);
    }
}
