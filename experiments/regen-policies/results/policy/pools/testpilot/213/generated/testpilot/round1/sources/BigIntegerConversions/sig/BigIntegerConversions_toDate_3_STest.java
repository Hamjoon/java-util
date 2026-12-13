package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Date;

import static org.junit.Assert.*;

public class BigIntegerConversions_toDate_3_STest {

    @Test
    public void testToDate() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – null input should return null
        assertNull("Converting null should yield null", BigIntegerConversions.toDate(null, mockConverter));

        // Act – convert a known epoch millisecond value
        BigInteger epochMillis = BigInteger.valueOf(1622548800000L); // 2021‑06‑01T12:00:00Z
        Date result = BigIntegerConversions.toDate(epochMillis, mockConverter);

        // Assert – result should be a Date with the same millisecond value
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date milliseconds should match the BigInteger value",
                epochMillis.longValue(), result.getTime());

        // Verify that the supplied Converter was not used (conversion is direct)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
