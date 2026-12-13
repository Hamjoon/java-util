package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.sql.Date;

import static org.junit.Assert.*;

public class BigIntegerConversions_toSqlDate_4_STest {

    @Test
    public void testToSqlDate() {
        // Arrange
        // A known epoch millisecond value (2021-06-01T00:00:00Z)
        long epochMillis = 1622505600000L;
        BigInteger bigInt = BigInteger.valueOf(epochMillis);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Date sqlDate = BigIntegerConversions.toSqlDate(bigInt, mockConverter);

        // Assert
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        assertEquals("java.sql.Date should represent the same instant as the BigInteger value",
                new Date(epochMillis), sqlDate);

        // Verify that the converter was not invoked for a direct conversion
        Mockito.verifyZeroInteractions(mockConverter);

        // Additional check: null input should yield null output
        Date nullResult = BigIntegerConversions.toSqlDate(null, mockConverter);
        assertNull("Null input should produce null output", nullResult);
    }
}
