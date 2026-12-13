package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import java.util.Date;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toDate(Object, Converter)}.
 */
public class BigDecimalConversions_toDate_9_SBTest {

    @Test
    public void testToDate() {
        // Arrange: a known epoch‑millisecond value (2021‑01‑01T00:00:00Z)
        BigDecimal epochMillis = new BigDecimal("1609459200000");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the BigDecimal to a java.util.Date
        Date result = BigDecimalConversions.toDate(epochMillis, mockConverter);

        // Assert: the conversion yields the expected instant in milliseconds
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should represent the supplied epoch milliseconds",
                     1609459200000L, result.getTime());
    }
}
