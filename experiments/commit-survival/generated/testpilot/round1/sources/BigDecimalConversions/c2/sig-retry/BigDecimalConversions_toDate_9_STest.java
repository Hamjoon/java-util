package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.util.Date;
import org.mockito.Mockito;

public class BigDecimalConversions_toDate_9_STest {

    @Test
    public void testToDate() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        // A known epoch **seconds** value (2021‑06‑01T00:00:00Z)
        // BigDecimalConversions treats the number as seconds and multiplies by 1000 internally.
        BigDecimal epochSeconds = new BigDecimal("1622505600");

        // Act
        Date converted = BigDecimalConversions.toDate(epochSeconds, mockConverter);

        // Assert – normal conversion
        assertNotNull("Converted date should not be null", converted);
        assertEquals("Date should represent the supplied epoch seconds converted to milliseconds",
                     1622505600000L, converted.getTime());

        // Assert – null handling
        assertNull("Null input should yield null output",
                   BigDecimalConversions.toDate(null, mockConverter));
    }
}
