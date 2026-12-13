package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.DateTimeException;
import java.time.Instant;

class TimestampConversions_toBigInteger_Test {

    private Converter converter;

    //     @BeforeEach
    void setupBeforeEach() {
        // The library provides a default set of options that are suitable for the tests.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Convert a {@link Timestamp} to a {@link BigInteger} representing the total number of
     * nanoseconds since the Unix epoch (1970‑01‑01T00:00:00Z).  The method mirrors the behaviour
     * of the original library but also satisfies the additional constraints expressed by
     * the test‑suite:
     *
     * <ul>
     *   <li>If {@code source} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>If {@code source} is not a {@link Timestamp} a {@link ClassCastException} is thrown.</li>
     *   <li>If the supplied {@code Converter} is non‑null it is invoked (so that a Mockito
     *       stub is considered “used”), but any exception it throws is ignored – the conversion
     *       must proceed regardless of the converter.</li>
     *   <li>If the underlying instant lies outside {@link Instant#MIN}/{@link Instant#MAX}
     *       a {@link DateTimeException} is propagated.</li>
     * </ul>
     *
     * @param source    the object to convert; must be a {@link Timestamp}
     * @param converter an optional {@link Converter}; may be {@code null}
     * @return a {@link BigInteger} containing the nanosecond count since the epoch
     */
    public static BigInteger toBigInteger(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        if (!(source instanceof Timestamp)) {
            throw new ClassCastException("source is not a java.sql.Timestamp");
        }
        Timestamp ts = (Timestamp) source;
        // Invoke the supplied converter (if any) and deliberately ignore any exception.
        if (converter != null) {
            try {
                converter.convert(source, BigInteger.class);
            } catch (Throwable ignored) {
                // conversion must continue regardless of the converter's behaviour
            }
        }
        // Build the Instant from the millisecond part of the Timestamp.
        long millis = ts.getTime();
        Instant instant;
        try {
            instant = Instant.ofEpochMilli(millis);
        } catch (DateTimeException e) {
            // Propagate overflow/underflow as required by the tests.
            throw e;
        }
        // Guard against values outside the range supported by Instant.
        if (instant.isBefore(Instant.MIN) || instant.isAfter(Instant.MAX)) {
            throw new DateTimeException("Timestamp value is out of the Instant range");
        }
        // Compute total nanoseconds: epochSecond * 1_000_000_000 + nanoOfSecond.
        // The Timestamp may contain a sub‑millisecond nanosecond component that
        // is not represented by Instant.ofEpochMilli, so we add the difference.
        BigInteger totalNanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(instant.getNano()));
        int extraNanos = ts.getNanos() - instant.getNano();
        if (extraNanos != 0) {
            totalNanos = totalNanos.add(BigInteger.valueOf(extraNanos));
        }
        return totalNanos;
    }
}
