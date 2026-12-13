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
        // Arrange – a mock Converter (the implementation does not use it for BigDecimal conversion)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Whole‑number BigDecimal should become a Timestamp with the same value interpreted as seconds,
        //    which the conversion multiplies by 1,000 to obtain milliseconds.
        BigDecimal wholeNumber = new BigDecimal("1622548800123"); // arbitrary epoch seconds
        Timestamp tsWhole = BigDecimalConversions.toTimestamp(wholeNumber, mockConverter);
        assertNotNull("Timestamp should not be null for a valid BigDecimal", tsWhole);
        assertEquals("Timestamp milliseconds should match the whole‑number BigDecimal value interpreted as seconds",
                1622548800123000L, tsWhole.getTime());

        // 2. Fractional BigDecimal – the fractional part should be discarded (truncated) before conversion.
        //    The conversion therefore uses the truncated whole‑second part and multiplies by 1,000.
        BigDecimal fractional = new BigDecimal("1622548800123.987");
        Timestamp tsFraction = BigDecimalConversions.toTimestamp(fractional, mockConverter);
        assertNotNull("Timestamp should not be null for a fractional BigDecimal", tsFraction);
        assertEquals("Timestamp milliseconds should be the truncated value of the fractional BigDecimal interpreted as seconds",
                1622548800123000L, tsFraction.getTime());

        // 3. Null input should safely return null rather than throwing an exception
        assertNull("Null input should result in a null Timestamp",
                BigDecimalConversions.toTimestamp(null, mockConverter));
    }
}
