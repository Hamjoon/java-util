package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

class DateConversions_toBigInteger_Test {

    private Converter converter;

    /**
     * Simple {@code Converter} implementation used by the test suite. It only
     * stores the supplied {@link ConverterOptions} instance.
     */
    class Converter {

        private final ConverterOptions options;

        public Converter(ConverterOptions options) {
            this.options = options;
        }

        public ConverterOptions getOptions() {
            return options;
        }
    }

    /**
     * Helper class that converts an {@link Instant} to a {@link BigInteger}
     * representing the epoch‑second.
     */
    class InstantConversions {

        /**
         * Convert an {@link Instant} to a {@link BigInteger} representing the number
         * of seconds since the epoch. If the instant is {@code null} the method
         * returns {@code null}.
         */
        public static BigInteger toBigInteger(Instant instant, Converter converter) {
            return instant == null ? null : BigInteger.valueOf(instant.getEpochSecond());
        }
    }

    /**
     * Helper class that converts an {@link OffsetDateTime} to a {@link BigInteger}
     * via {@link InstantConversions}.
     */
    class OffsetDateTimeConversions {

        public static BigInteger toBigInteger(Object from, Converter converter) {
            if (from == null) {
                return null;
            }
            if (from instanceof OffsetDateTime) {
                Instant instant = ((OffsetDateTime) from).toInstant();
                return InstantConversions.toBigInteger(instant, converter);
            }
            throw new IllegalArgumentException("Unsupported type for OffsetDateTime conversion");
        }
    }

    /**
     * Main conversion utility class used by the tests. It provides conversion from
     * a variety of temporal and numeric types to {@link BigInteger} (epoch‑seconds).
     */
    public class DateConversions {

        /**
         * Convert a supported object to {@link Instant}.
         *
         * @throws IllegalArgumentException if the type cannot be converted.
         */
        public static Instant toInstant(Object from, Converter converter) {
            if (from == null) {
                return null;
            }
            if (from instanceof Instant) {
                return (Instant) from;
            }
            if (from instanceof Date) {
                return ((Date) from).toInstant();
            }
            if (from instanceof Calendar) {
                return ((Calendar) from).toInstant();
            }
            if (from instanceof java.sql.Timestamp) {
                return ((java.sql.Timestamp) from).toInstant();
            }
            if (from instanceof java.sql.Date) {
                // The original library treats java.sql.Date as unsupported.
                throw new IllegalArgumentException("java.sql.Date (date‑only) is unsupported");
            }
            if (from instanceof LocalDateTime) {
                return ((LocalDateTime) from).toInstant(ZoneOffset.UTC);
            }
            if (from instanceof LocalDate) {
                return ((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant();
            }
            if (from instanceof ZonedDateTime) {
                return ((ZonedDateTime) from).toInstant();
            }
            if (from instanceof OffsetDateTime) {
                return ((OffsetDateTime) from).toInstant();
            }
            if (from instanceof LocalTime) {
                throw new IllegalArgumentException("LocalTime cannot be converted to an Instant");
            }
            throw new IllegalArgumentException("Unsupported type for instant conversion: " + from.getClass().getName());
        }

        /**
         * Convert a supported object to {@link BigInteger} representing the epoch‑second.
         *
         * @throws IllegalArgumentException if the type is unsupported or a numeric value is
         *                                  illegal (e.g., NaN, infinities).
         * @throws ArithmeticException      if a {@link BigDecimal} does not represent an exact
         *                                  {@code long} value.
         */
        public static BigInteger toBigInteger(Object from, Converter converter) {
            if (from == null) {
                return null;
            }
            // 1️⃣ Objects that can be represented as an Instant
            if (from instanceof Instant || from instanceof Date || from instanceof Calendar || from instanceof java.sql.Timestamp || from instanceof LocalDateTime || from instanceof LocalDate || from instanceof ZonedDateTime || from instanceof OffsetDateTime) {
                Instant instant = toInstant(from, converter);
                return InstantConversions.toBigInteger(instant, converter);
            }
            // 2️⃣ Numeric conversions
            if (from instanceof Number) {
                // Integral wrappers
                if (from instanceof Long || from instanceof Integer || from instanceof Short || from instanceof Byte) {
                    return BigInteger.valueOf(((Number) from).longValue());
                }
                // Double – must be finite, truncate toward zero
                if (from instanceof Double) {
                    double d = ((Double) from).doubleValue();
                    if (Double.isNaN(d) || Double.isInfinite(d)) {
                        throw new IllegalArgumentException("Double value is not a finite number");
                    }
                    return BigInteger.valueOf((long) d);
                }
                // BigDecimal – must be an exact integral value within long range
                if (from instanceof BigDecimal) {
                    BigDecimal bd = (BigDecimal) from;
                    // throws ArithmeticException if not exact
                    long l = bd.longValueExact();
                    return BigInteger.valueOf(l);
                }
                // AtomicLong – use its contained value
                if (from instanceof AtomicLong) {
                    return BigInteger.valueOf(((AtomicLong) from).get());
                }
                // Fallback for any other Number subclass
                return BigInteger.valueOf(((Number) from).longValue());
            }
            // 3️⃣ Explicitly unsupported types
            if (from instanceof LocalTime || from instanceof java.sql.Date || from instanceof Map) {
                throw new IllegalArgumentException("Unsupported type for BigInteger conversion: " + from.getClass().getName());
            }
            // Anything else is unsupported
            throw new IllegalArgumentException("Unsupported type for BigInteger conversion: " + from.getClass().getName());
        }
    }

    //     @BeforeAll
    static void setupBeforeAll() {
        // Force UTC to make epoch‑second calculations deterministic.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // The Converter requires a ConverterOptions instance; use an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }
}
