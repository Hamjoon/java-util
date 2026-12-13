package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Duration;

import static org.junit.Assert.*;

public class DurationConversions_toBigDecimal_6_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Positive duration with nanos
        Duration pos = Duration.ofSeconds(2, 250_000_000); // 2.250 seconds
        BigDecimal posResult = DurationConversions.toBigDecimal(pos, mockConverter);
        BigDecimal posExpected = new BigDecimal("2.25");
        assertEquals("Positive duration conversion failed", 0, posExpected.compareTo(posResult));

        // 2️⃣ Zero duration
        Duration zero = Duration.ZERO;
        BigDecimal zeroResult = DurationConversions.toBigDecimal(zero, mockConverter);
        // Use compareTo to ignore possible scale differences (e.g., 0E-9 vs 0)
        assertEquals("Zero duration conversion failed", 0, BigDecimal.ZERO.compareTo(zeroResult));

        // 3️⃣ Negative duration with nanos
        Duration neg = Duration.ofSeconds(-3).minusNanos(500_000_000); // -3.5 seconds
        BigDecimal negResult = DurationConversions.toBigDecimal(neg, mockConverter);
        BigDecimal negExpected = new BigDecimal("-3.5");
        assertEquals("Negative duration conversion failed", 0, negExpected.compareTo(negResult));
    }
}
