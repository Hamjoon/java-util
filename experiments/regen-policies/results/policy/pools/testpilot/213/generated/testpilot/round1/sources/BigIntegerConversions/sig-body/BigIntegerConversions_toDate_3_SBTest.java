package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Date;

import static org.junit.Assert.assertEquals;

public class BigIntegerConversions_toDate_3_SBTest {

    @Test
    public void testToDate() {
        // Arrange – a mock Converter (the implementation does not use it for this conversion)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Test 1 – a typical epoch‑millisecond value
        BigInteger epochMillis = new BigInteger("1622548800000"); // 2021‑06‑01T12:00:00Z
        Date expectedDate = new Date(epochMillis.longValue());

        // Act
        Date actualDate = BigIntegerConversions.toDate(epochMillis, mockConverter);

        // Assert
        assertEquals("Date should be created from the epoch milliseconds represented by the BigInteger",
                     expectedDate, actualDate);

        // Test 2 – zero epoch (the Unix epoch)
        BigInteger zero = BigInteger.ZERO;
        Date expectedZero = new Date(0L);
        Date actualZero = BigIntegerConversions.toDate(zero, mockConverter);
        assertEquals("Zero BigInteger should convert to the Unix epoch Date", expectedZero, actualZero);
    }
}
