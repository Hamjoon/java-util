package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.time.Instant;
import org.mockito.Mockito;

public class BigIntegerConversions_toInstant_12_STest {

    @Test
    public void testToInstant() {
        // Normal conversion: BigInteger representing epoch seconds
        BigInteger bi = BigInteger.valueOf(1_600_000_000L);
        Instant expected = Instant.ofEpochSecond(1_600_000_000L);

        // Converter argument is not used for this conversion, but we test both null and a mock
        Instant actualWithNullConverter = BigIntegerConversions.toInstant(bi, null);
        assertEquals("Conversion with null converter should match expected Instant", expected, actualWithNullConverter);

        Converter mockConverter = Mockito.mock(Converter.class);
        Instant actualWithMockConverter = BigIntegerConversions.toInstant(bi, mockConverter);
        assertEquals("Conversion with mock converter should match expected Instant", expected, actualWithMockConverter);

        // Null source should result in null output
        assertNull("Null source should return null", BigIntegerConversions.toInstant(null, null));
    }
}
