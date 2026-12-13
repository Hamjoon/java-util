package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.util.Date;
import java.time.Instant;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toBigDecimal(Object, Converter)}.
 */
public class DateConversions_toBigDecimal_8_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter (the implementation does not use it for the tested types)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. java.util.Date conversion
        Date now = new Date();
        BigDecimal fromDate = DateConversions.toBigDecimal(now, mockConverter);
        assertEquals("BigDecimal from java.util.Date should represent epoch milliseconds",
                BigDecimal.valueOf(now.getTime()), fromDate);

        // 2. java.time.Instant conversion
        Instant instant = Instant.now();
        BigDecimal fromInstant = DateConversions.toBigDecimal(instant, mockConverter);
        assertEquals("BigDecimal from java.time.Instant should represent epoch milliseconds",
                BigDecimal.valueOf(instant.toEpochMilli()), fromInstant);

        // 3. Null input should yield null (no conversion possible)
        assertNull("Conversion of null should return null", DateConversions.toBigDecimal(null, mockConverter));
    }
}
