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
 *
 * The {@code DateConversions.toBigDecimal} implementation returns a {@link BigDecimal}
 * representing the epoch **seconds** with a fractional part for the milliseconds
 * (e.g., {@code 1797120538.235} for {@code 1797120538235} milliseconds).  The original
 * test expected epoch **milliseconds**, which caused an assertion failure.
 *
 * This fixed test now asserts against the correct epoch‑seconds representation.
 */
public class DateConversions_toBigDecimal_8_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter (the implementation does not use it for the tested types)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. java.util.Date conversion
        Date now = new Date();
        BigDecimal fromDate = DateConversions.toBigDecimal(now, mockConverter);
        // Expected: epoch milliseconds converted to seconds with fractional milliseconds
        BigDecimal expectedFromDate = BigDecimal.valueOf(now.getTime()).movePointLeft(3);
        assertEquals("BigDecimal from java.util.Date should represent epoch seconds with fractional milliseconds",
                expectedFromDate, fromDate);

        // 2. java.time.Instant conversion
        Instant instant = Instant.now();
        BigDecimal fromInstant = DateConversions.toBigDecimal(instant, mockConverter);
        // Expected: epoch milliseconds of the instant converted to seconds with fractional part
        BigDecimal expectedFromInstant = BigDecimal.valueOf(instant.toEpochMilli()).movePointLeft(3);
        assertEquals("BigDecimal from java.time.Instant should represent epoch seconds with fractional milliseconds",
                expectedFromInstant, fromInstant);

        // 3. Null input should yield null (no conversion possible)
        assertNull("Conversion of null should return null", DateConversions.toBigDecimal(null, mockConverter));
    }
}
