package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class LocalDateConversions_toAtomicLong_7_STest {

    /**
     * A very small stub of {@link Converter} that only supplies the {@code getOptions()} method.
     * The real {@code LocalDateConversions.toAtomicLong(..)} implementation only needs a non‑null
     * {@code Converter} instance; it never calls any other behaviour for the scenarios covered
     * by this test.  Providing a minimal implementation avoids pulling in heavy mocking frameworks
     * while keeping the test self‑contained.
     */
    private static final class StubConverter extends Converter {
        @Override
        public Map<String, Object> getOptions() {
            // Return an immutable empty map – the conversion logic does not depend on any options.
            return Collections.emptyMap();
        }

        // All other methods of Converter are inherited unchanged; they will never be invoked
        // by the code under test, so we do not need to override them.
    }

    @Test
    public void testToAtomicLong() {
        // -----------------------------------------------------------------
        // 1. Convert the epoch date (1970‑01‑01) – its epoch day is 0.
        // -----------------------------------------------------------------
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        AtomicLong resultEpoch = LocalDateConversions.toAtomicLong(epoch, new StubConverter());
        assertNotNull("Result should not be null for epoch date", resultEpoch);
        assertEquals("AtomicLong value should be 0 for epoch date", 0L, resultEpoch.get());

        // -----------------------------------------------------------------
        // 2. Convert a regular date and verify the value matches the epoch day.
        // -----------------------------------------------------------------
        LocalDate date = LocalDate.of(2000, 1, 1);
        long expected = date.toEpochDay(); // days since 1970‑01‑01
        AtomicLong result = LocalDateConversions.toAtomicLong(date, new StubConverter());
        assertNotNull("Result should not be null for a valid LocalDate", result);
        assertEquals("AtomicLong value should match the epoch day of the date", expected, result.get());

        // -----------------------------------------------------------------
        // 3. Passing a non‑LocalDate should result in a null return value.
        // -----------------------------------------------------------------
        String notADate = "2023-01-01";
        AtomicLong resultInvalid = LocalDateConversions.toAtomicLong(notADate, new StubConverter());
        assertNull("Result should be null when the source object is not a LocalDate", resultInvalid);
    }
}
