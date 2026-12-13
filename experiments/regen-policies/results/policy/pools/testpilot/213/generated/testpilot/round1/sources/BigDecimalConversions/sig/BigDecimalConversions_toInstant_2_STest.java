package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.Assert.*;

public class BigDecimalConversions_toInstant_2_STest {

    @Test
    public void testToInstant() {
        // Arrange – a mock Converter that should never be used for the cases we test
        Converter converter = Mockito.mock(Converter.class);

        // 1️⃣ Convert a BigDecimal that represents seconds with a fractional part
        BigDecimal bdSeconds = new BigDecimal("123.456789");
        Instant expectedFromBigDecimal = Instant.ofEpochSecond(123, 456_789_000);
        Instant actualFromBigDecimal = BigDecimalConversions.toInstant(bdSeconds, converter);
        assertEquals("BigDecimal seconds conversion failed", expectedFromBigDecimal, actualFromBigDecimal);

        // 2️⃣ Convert an existing Instant – the method should return the same instance
        Instant now = Instant.now();
        Instant resultInstant = BigDecimalConversions.toInstant(now, converter);
        assertSame("Instant should be returned unchanged", now, resultInstant);

        // Verify that the mock Converter was never invoked – the conversion logic should be self‑contained
        Mockito.verifyNoInteractions(converter);
    }
}
