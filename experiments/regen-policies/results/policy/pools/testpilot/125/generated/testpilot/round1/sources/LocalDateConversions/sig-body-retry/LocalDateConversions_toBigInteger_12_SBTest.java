package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.math.BigInteger;
import java.time.LocalDate;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class LocalDateConversions_toBigInteger_12_SBTest {

    @Test
    public void testToBigInteger() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // a Converter instance is required – the library provides a no‑arg constructor
            Converter converter = new Converter();

            // 1970‑01‑01 should map to epoch 0
            LocalDate epochDay = LocalDate.of(1970, 1, 1);
            BigInteger epochResult = LocalDateConversions.toBigInteger(epochDay, converter);
            assertEquals(BigInteger.ZERO, epochResult);

            // 1970‑01‑02 should be exactly one day (86 400 seconds) after the epoch
            LocalDate nextDay = LocalDate.of(1970, 1, 2);
            BigInteger nextDayResult = LocalDateConversions.toBigInteger(nextDay, converter);
            assertEquals(BigInteger.valueOf(86_400L), nextDayResult);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
