package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Duration;

import static org.junit.Assert.*;

public class DurationConversions_toBigDecimal_6_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter (not used by the current implementation but required by the signature)
        Converter converter = Mockito.mock(Converter.class);

        // 1️⃣ Null input – the current implementation throws NPE, so we assert that.
        try {
            DurationConversions.toBigDecimal(null, converter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected path
        }

        // 2️⃣ java.time.Duration – whole seconds
        BigDecimal result = DurationConversions.toBigDecimal(Duration.ofSeconds(5), converter);
        assertEquals(BigDecimal.valueOf(5), result);

        // 3️⃣ java.time.Duration – fractional seconds (1500 ms = 1.5 s)
        result = DurationConversions.toBigDecimal(Duration.ofMillis(1500), converter);
        assertEquals(new BigDecimal("1.5"), result);

        // 4️⃣ String representation with a trailing 's' (seconds)
        result = DurationConversions.toBigDecimal("2.75s", converter);
        assertEquals(new BigDecimal("2.75"), result);

        // 5️⃣ Numeric input (Long) – interpreted as seconds
        result = DurationConversions.toBigDecimal(Long.valueOf(7), converter);
        assertEquals(BigDecimal.valueOf(7), result);
    }
}
