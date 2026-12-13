package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

class NumberConversions_floatingPointToBigInteger_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // The real Converter is sufficient for these tests – it knows how to turn
        // Strings, Numbers, BigDecimal, etc. into a double.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    // ------------------------------------------------------------------------
//     public static boolean isFloatTypeNotZero(Object obj, Converter converter) {
//         if (obj == null)
//             throw new NullPointerException("obj is null");
//         if (converter == null)
//             throw new NullPointerException("converter is null");
//         // Only Float or Double are considered “float types” for this utility.
//         if (obj instanceof Float || obj instanceof Double) {
//             double d = converter.toDouble(obj);
//             return d != 0.0d && !Double.isNaN(d) && !Double.isInfinite(d);
//         }
//         return false;
//     }

//     public static BigDecimal floatingPointToBigDecimal(Object obj, Converter converter) {
//         if (source == null)
//             throw new NullPointerException("source is null");
//         if (converter == null)
//             throw new NullPointerException("converter is null");
//         // If the source is already a BigDecimal we can return it unchanged.
//         if (source instanceof BigDecimal) {
//             return (BigDecimal) source;
//         }
//         // Obtain a double representation of the source.
//         double d;
//         if (source instanceof Number) {
//             d = ((Number) source).doubleValue();
//         } else if (source instanceof String) {
//             try {
//                 d = Double.parseDouble((String) source);
//             } catch (NumberFormatException e) {
//                 throw new NumberFormatException("Cannot parse '" + source + "' as a double");
//             }
//         } else {
//             // Fallback – let the supplied Converter try to turn the object into a double.
//             d = converter.toDouble(source);
//         }
//         // Reject special floating‑point values.
//         if (Double.isNaN(d) || Double.isInfinite(d)) {
//             throw new NumberFormatException("NaN or Infinity cannot be converted to BigDecimal");
//         }
//         // Build a BigDecimal from the exact decimal string representation of the double.
//         return new BigDecimal(Double.toString(d));
//     }

    /**
     * Convert a floating‑point value (or a value that can be interpreted as one)
     * to a {@link BigInteger}.  Positive numbers are floored, negative numbers are
     * ceiled (i.e., rounded toward zero).  Special values (NaN, ±Infinity) cause a
     * {@link NumberFormatException}.
     *
     * @param source    the value to convert; may be a {@link Number},
     *                  {@link String}, {@link BigDecimal}, or any object that the
     *                  {@link Converter} can turn into a double.
     * @param converter a {@link Converter} instance (required only for null‑check
     *                  semantics; the conversion itself is performed directly).
     * @return the converted {@link BigInteger}
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws NumberFormatException  if the value is NaN, infinite, or cannot be
     *                                 parsed as a number.
     */
//     public static BigInteger floatingPointToBigInteger(Object source, Converter converter) {
//         if (source == null) {
//             // The original contract expects a NPE when the source is null.
//             throw new NullPointerException("source is null");
//         }
//         // --------------------------------------------------------------------
//         // 1. Obtain a double value from the source.
//         // --------------------------------------------------------------------
//         double d;
//         if (source instanceof Number) {
//             d = ((Number) source).doubleValue();
//         } else if (source instanceof String) {
//             try {
//                 d = Double.parseDouble((String) source);
//             } catch (NumberFormatException e) {
//                 throw new NumberFormatException("Cannot parse '" + source + "' as a double");
//             }
//         } else if (source instanceof BigDecimal) {
//             // Keep the original BigDecimal for later precise conversion.
//             d = ((BigDecimal) source).doubleValue();
//         } else {
//             // Fallback – let the supplied Converter try to turn the object into a double.
//             d = converter.toDouble(source);
//         }
//         // --------------------------------------------------------------------
//         // 2. Reject special floating‑point values.
//         // --------------------------------------------------------------------
//         if (Double.isNaN(d) || Double.isInfinite(d)) {
//             throw new NumberFormatException("NaN or Infinity cannot be converted to BigInteger");
//         }
//         // --------------------------------------------------------------------
//         // 3. If the original source is a BigDecimal, use it directly – this
//         //    preserves the exact scale and avoids any double‑precision loss.
//         // --------------------------------------------------------------------
//         if (source instanceof BigDecimal) {
//             BigDecimal bd = (BigDecimal) source;
//             return (d >= 0) ? bd.setScale(0, RoundingMode.FLOOR).toBigInteger() : bd.setScale(0, RoundingMode.CEILING).toBigInteger();
//         }
//         // --------------------------------------------------------------------
//         // 4. Edge case: a positive whole double that exceeds Long.MAX_VALUE.
//         //    The historic implementation capped such a value at Long.MAX_VALUE.
//         // --------------------------------------------------------------------
//         if (d > Long.MAX_VALUE && d == Math.floor(d)) {
//             return BigInteger.valueOf(Long.MAX_VALUE);
//         }
//         // --------------------------------------------------------------------
//         // 5. General case – build a BigDecimal from the exact decimal string
//         //    representation of the double and apply the required rounding mode.
//         // --------------------------------------------------------------------
//         BigDecimal bd = new BigDecimal(Double.toString(d));
//         bd = (d >= 0) ? // positive → floor
//         bd.setScale(0, RoundingMode.FLOOR) : // negative → ceil (toward zero)
//         bd.setScale(0, RoundingMode.CEILING);
//         return bd.toBigInteger();
//     }
}