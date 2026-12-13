package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigInteger;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BigIntegerConversions_toDate_3_SBTest {

    @Test
    public void testToDateWithBigInteger() {
        // Arrange – a mock Converter that must not be used for a BigInteger value
        Converter mockConverter = mock(Converter.class);

        // A known epoch‑millisecond value represented as a BigInteger
        BigInteger epochMillis = BigInteger.valueOf(1_622_548_800_000L); // 2021‑06‑01T00:00:00Z
        Date expectedDate = new Date(epochMillis.longValue());

        // Act – convert the BigInteger to a Date
        Date actualDate = BigIntegerConversions.toDate(epochMillis, mockConverter);

        // Assert – the conversion result is correct and the Converter was never consulted
        assertEquals("Date returned from BigInteger input should represent the same epoch milliseconds",
                     expectedDate, actualDate);
        verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToDateWithNull() {
        // Arrange – a mock Converter that must not be used for a null value
        Converter mockConverter = mock(Converter.class);

        // Act – convert a null reference
        Date actualDate = BigIntegerConversions.toDate(null, mockConverter);

        // Assert – the result should be null and the Converter should not be called
        assertNull("Converting a null BigInteger should return null", actualDate);
        verifyNoInteractions(mockConverter);
    }
}
