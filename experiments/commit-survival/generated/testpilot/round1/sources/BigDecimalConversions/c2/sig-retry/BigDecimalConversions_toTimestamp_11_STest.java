package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.sql.Timestamp;

import static org.junit.Assert.*;

public class BigDecimalConversions_toTimestamp_11_STest {

    @Test
    public void testToTimestamp() {
        // Arrange: a BigDecimal representing epoch milliseconds
        BigDecimal bd = new BigDecimal("1622548800123");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        Timestamp result = BigDecimalConversions.toTimestamp(bd, mockConverter);

        // Assert: the Timestamp reflects the same instant and the converter is never used
        assertNotNull("Resulting Timestamp should not be null", result);
        assertEquals("Timestamp should represent the same epoch milliseconds as the BigDecimal",
                1622548800123L, result.getTime());

        // Verify that the Converter was not consulted for a Number input
        // Using verifyNoInteractions which is available in recent Mockito versions
        Mockito.verifyNoInteractions(mockConverter);
    }
}
