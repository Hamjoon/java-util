package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toBigDecimal_15_STest {

    @Test
    public void testToBigDecimal() {
        // a real Converter instance is required – the implementation provides a non‑null
        // options map, preventing the NPE that occurs when null is supplied.
        Converter converter = new Converter();

        // 1) Exact epoch start – should be zero
        LocalDateTime epoch = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0);
        BigDecimal epochResult = LocalDateTimeConversions.toBigDecimal(epoch, converter);
        assertEquals("Epoch conversion should be zero", BigDecimal.ZERO, epochResult);

        // 2) Half‑second (500 000 000 nanoseconds) – should be 0.5
        LocalDateTime halfSecond = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 500_000_000);
        BigDecimal halfResult = LocalDateTimeConversions.toBigDecimal(halfSecond, converter);
        BigDecimal expectedHalf = new BigDecimal("0.5");
        // Use compareTo to ignore possible scale differences
        assertEquals("Half‑second conversion should be 0.5",
                0, expectedHalf.compareTo(halfResult));

        // 3) Non‑LocalDateTime input – method should return null
        assertNull("Non‑LocalDateTime input must yield null",
                LocalDateTimeConversions.toBigDecimal("not a date", converter));
    }
}
