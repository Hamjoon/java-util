package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.time.Instant;
import java.sql.Date;

/**
 * Tests for {@link BigIntegerConversions#toSqlDate(Object, Converter)}.
 */
public class BigIntegerConversions_toSqlDate_4_SBTest {

    @Test
    public void testToSqlDate() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from a BigInteger (no Converter needed)
        // -----------------------------------------------------------------
        long epochMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z
        BigInteger bigInt = BigInteger.valueOf(epochMillis);
        Date sqlDateFromBigInt = BigIntegerConversions.toSqlDate(bigInt, null);
        assertEquals("SQL Date should match the epoch milliseconds from BigInteger",
                     new Date(epochMillis), sqlDateFromBigInt);

        // -----------------------------------------------------------------
        // 2) Conversion via a mocked Converter (e.g., from a String)
        // -----------------------------------------------------------------
        // Prepare a mock Converter that will be asked to convert the input
        // object to an Instant and will return a known Instant.
        Converter mockConverter = Mockito.mock(Converter.class);
        String input = "anyStringIsFine";
        Instant expectedInstant = Instant.ofEpochMilli(987654321L);
        Mockito.when(mockConverter.convert(Mockito.eq(input), Mockito.eq(Instant.class)))
               .thenReturn(expectedInstant);

        Date sqlDateFromMock = BigIntegerConversions.toSqlDate(input, mockConverter);
        assertEquals("SQL Date should be built from the Instant supplied by the mock Converter",
                     new Date(987654321L), sqlDateFromMock);

        // Verify that the mock Converter was actually invoked with the correct arguments.
        Mockito.verify(mockConverter).convert(input, Instant.class);
    }
}
