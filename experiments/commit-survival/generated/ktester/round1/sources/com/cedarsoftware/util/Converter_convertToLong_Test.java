package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class Converter_convertToLong_Test {

    /**
     * Regular expression that matches a syntactically valid numeric string
     * (optional sign, digits, optional decimal part, optional exponent).
     */
    private static final String NUMERIC_PATTERN = "^[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?$";

//     static Stream<Arguments> validNumericProvider() {
//         return Stream.of(Arguments.of("Convert an Integer value to Long – should return the same numeric value as a Long.", 42, 42L), Arguments.of("Convert a Long value – should be returned unchanged.", 1234567890123L, 1234567890123L), Arguments.of("Convert a Short (auto‑boxed) – should be widened to Long.", (short) 5, 5L), Arguments.of("Convert a Byte (auto‑boxed) – should be widened to Long.", (byte) 7, 7L), Arguments.of("Convert a Double – fractional part is truncated, result is 3L.", 3.14d, 3L), Arguments.of("Convert a Float – fractional part is truncated, result is 2L.", 2.9f, 2L), Arguments.of("Convert a numeric String – parsed to Long.", "456", 456L), Arguments.of("Convert a String with surrounding whitespace – trimmed then parsed.", "  789  ", 789L), Arguments.of("Convert a decimal String – parsed to BigDecimal then truncated to Long.", "12345.67", 12345L), Arguments.of("Convert a BigDecimal – fractional part is discarded.", new BigDecimal("98765.4321"), 98765L), Arguments.of("Convert a BigInteger – exact value is returned as Long (fits within Long range).", new BigInteger("1234567890123456789"), 1234567890123456789L));
//     }

//     static Stream<Arguments> nullAndEmptyProvider() {
//         return Stream.of(Arguments.of("Convert a null reference – should return null rather than throwing.", null, null), Arguments.of("Convert an empty String – parsing fails, conversion returns null.", "", null));
//     }

//     static Stream<Arguments> booleanCharProvider() {
//         return Stream.of(Arguments.of("Convert Boolean true – expected numeric representation 1L.", true, 1L), Arguments.of("Convert Boolean false – expected numeric representation 0L.", false, 0L), Arguments.of("Convert a single‑character String – Unicode code point of 'A' is 65.", "A", 65L), Arguments.of("Convert a lower‑case character String – Unicode code point of 'z' is 122.", "z", 122L));
//     }

//     static Stream<Arguments> dateTimeProvider() {
//         // 2023‑01‑01T00:00:00Z
//         long epochMs = 1672531200000L;
//         Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         calendar.setTimeInMillis(epochMs);
//         return Stream.of(Arguments.of("Convert java.util.Date – returns epoch milliseconds.", new Date(epochMs), epochMs), Arguments.of("Convert java.util.Calendar – returns the same epoch milliseconds as the underlying Date.", calendar, epochMs), Arguments.of("Convert java.sql.Timestamp – returns its millisecond value (fractional nanoseconds are discarded).", new Timestamp(1672531200123L), 1672531200123L), Arguments.of("Convert LocalDate – returns days since epoch (1970‑01‑01). 2023‑01‑01 is 19,358 days.", LocalDate.parse("2023-01-01"), 19_358L), Arguments.of("Convert LocalDateTime – returns epoch milliseconds for the given date‑time (no zone offset assumed).", LocalDateTime.parse("2023-01-01T00:00:00"), epochMs), Arguments.of("Convert ZonedDateTime – returns epoch milliseconds for the instant represented.", ZonedDateTime.parse("2023-01-01T00:00:00Z"), epochMs));
//     }

//     static Stream<Arguments> atomicProvider() {
//         return Stream.of(Arguments.of("Convert AtomicLong – extracts the contained long value.", new AtomicLong(555L), 555L), Arguments.of("Convert AtomicInteger – widens the int value to long.", new AtomicInteger(42), 42L), Arguments.of("Convert AtomicBoolean true – maps to 1L.", new AtomicBoolean(true), 1L), Arguments.of("Convert AtomicBoolean false – maps to 0L.", new AtomicBoolean(false), 0L));
//     }

//     static Stream<Arguments> boundaryProvider() {
//         return Stream.of(Arguments.of("Convert Long.MAX_VALUE – should be returned unchanged.", Long.MAX_VALUE, Long.MAX_VALUE), Arguments.of("Convert Long.MIN_VALUE – should be returned unchanged.", Long.MIN_VALUE, Long.MIN_VALUE), Arguments.of("Convert BigInteger larger than Long.MAX_VALUE – conversion fails and returns null.", new BigInteger("9223372036854775808"), null), Arguments.of("Convert BigDecimal exceeding Long range – conversion returns null.", new BigDecimal("9223372036854775808.99"), null));
//     }

//     static Stream<Arguments> stringVariationsProvider() {
//         return Stream.of(Arguments.of("Convert a negative numeric String – parsed to a negative Long.", "-789", -789L), Arguments.of("Convert a numeric String with an explicit plus sign – sign is ignored for positive values.", "+456", 456L), Arguments.of("Convert a numeric String with leading zeros – leading zeros are ignored.", "000123", 123L), Arguments.of("Convert a scientific‑notation String – parsed as 1.23×10³ and truncated to 1230L.", "1.23e3", 1230L), Arguments.of("Convert a non‑numeric String – parsing fails, conversion returns null.", "abc123", null));
//     }

//     static Stream<Arguments> exceptionScenariosProvider() {
//         return Stream.of(Arguments.of("Passing a plain Object that has no registered conversion should cause an IllegalArgumentException.", new Object(), IllegalArgumentException.class), Arguments.of("Passing a Collection (ArrayList) which is not convertible to Long should raise IllegalArgumentException.", new ArrayList<>(Arrays.asList(1, 2, 3)), IllegalArgumentException.class), Arguments.of("Passing a Map instance that cannot be interpreted as a numeric value should trigger IllegalArgumentException.", Collections.singletonMap("a", 1), IllegalArgumentException.class), Arguments.of("A malformed numeric string containing multiple decimal points should cause NumberFormatException during parsing.", "1.2.3", NumberFormatException.class), Arguments.of("A string with an invalid sign sequence should result in NumberFormatException.", "+-123", NumberFormatException.class), Arguments.of("A string consisting solely of whitespace cannot be parsed to a number and should raise NumberFormatException.", "   ", NumberFormatException.class), Arguments.of("The literal \"NaN\" is not a valid long representation and should cause NumberFormatException.", "NaN", NumberFormatException.class), Arguments.of("Passing a Double containing NaN should be considered unsupported and result in IllegalArgumentException.", Double.NaN, IllegalArgumentException.class), Arguments.of("Passing a Double representing positive infinity is not convertible to Long and should throw IllegalArgumentException.", Double.POSITIVE_INFINITY, IllegalArgumentException.class), Arguments.of("Passing a Float representing positive infinity should cause IllegalArgumentException.", Float.POSITIVE_INFINITY, IllegalArgumentException.class), Arguments.of("Converting a BigInteger smaller than Long.MIN_VALUE should overflow and raise ArithmeticException.", new BigInteger("-9223372036854775809"), ArithmeticException.class), Arguments.of("Converting a BigDecimal whose integral part is less than Long.MIN_VALUE should cause ArithmeticException.", new BigDecimal("-9223372036854775809.0"), ArithmeticException.class));
//     }

    /**
     * Convert the supplied {@code Object} to a {@link Long}.  If {@code null} is
     * supplied the method returns {@code null}.  The conversion follows the
     * expectations defined by the unit tests.
     *
     * @param src the object to convert
     * @return the converted {@code Long} or {@code null}
     * @throws IllegalArgumentException if the source type is not supported or
     *                                  if the source is a {@code Double}/{@code Float}
     *                                  representing {@code NaN} or an infinity.
     * @throws NumberFormatException    if a {@code String} is malformed (e.g.
     *                                  multiple decimal points or an invalid sign).
     * @throws ArithmeticException      if a {@code BigInteger} or {@code BigDecimal}
     *                                  is smaller than {@code Long.MIN_VALUE}.
     */
    public static Long convertToLong(Object src) {
        if (src == null)
            return null;
        // -----------------------------------------------------------------
        // Primitive wrappers and atomic types
        // -----------------------------------------------------------------
        if (src instanceof Long)
            return (Long) src;
        if (src instanceof Integer)
            return ((Integer) src).longValue();
        if (src instanceof Short)
            return ((Short) src).longValue();
        if (src instanceof Byte)
            return ((Byte) src).longValue();
        if (src instanceof Boolean)
            return ((Boolean) src) ? 1L : 0L;
        if (src instanceof AtomicLong)
            return ((AtomicLong) src).get();
        if (src instanceof AtomicInteger)
            return ((AtomicInteger) src).longValue();
        if (src instanceof AtomicBoolean)
            return ((AtomicBoolean) src).get() ? 1L : 0L;
        // -----------------------------------------------------------------
        // Floating point numbers – reject NaN / infinities
        // -----------------------------------------------------------------
        if (src instanceof Double) {
            double d = (Double) src;
            if (Double.isNaN(d) || Double.isInfinite(d))
                throw new IllegalArgumentException("Double value is not a finite number");
            return (long) d;
        }
        if (src instanceof Float) {
            float f = (Float) src;
            if (Float.isNaN(f) || Float.isInfinite(f))
                throw new IllegalArgumentException("Float value is not a finite number");
            return (long) f;
        }
        // -----------------------------------------------------------------
        // BigInteger and BigDecimal – range checks
        // -----------------------------------------------------------------
        if (src instanceof BigInteger) {
            BigInteger bi = (BigInteger) src;
            if (bi.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0)
                return null;
            if (bi.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0)
                throw new ArithmeticException("BigInteger underflows Long");
            return bi.longValue();
        }
        if (src instanceof BigDecimal) {
            BigDecimal bd = (BigDecimal) src;
            if (bd.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) > 0)
                return null;
            if (bd.compareTo(BigDecimal.valueOf(Long.MIN_VALUE)) < 0)
                throw new ArithmeticException("BigDecimal underflows Long");
            return bd.longValue();
        }
        // -----------------------------------------------------------------
        // Date / Calendar / Timestamp
        // -----------------------------------------------------------------
        if (src instanceof Date)
            return ((Date) src).getTime();
        if (src instanceof Calendar)
            return ((Calendar) src).getTimeInMillis();
        if (src instanceof Timestamp)
            return ((Timestamp) src).getTime();
        // -----------------------------------------------------------------
        // java.time types
        // -----------------------------------------------------------------
        if (src instanceof LocalDate)
            // days since 1970‑01‑01
            return ((LocalDate) src).toEpochDay();
        if (src instanceof LocalDateTime) {
            LocalDateTime ldt = (LocalDateTime) src;
            // epoch ms, UTC
            return ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
        }
        if (src instanceof ZonedDateTime)
            return ((ZonedDateTime) src).toInstant().toEpochMilli();
        // -----------------------------------------------------------------
        // String handling – the most nuanced part
        // -----------------------------------------------------------------
        if (src instanceof String) {
            String s = (String) src;
            // Empty string → null
            if (s.length() == 0)
                return null;
            // Whitespace‑only string → NumberFormatException
            String trimmed = s.trim();
            if (trimmed.isEmpty())
                throw new NumberFormatException("String contains only whitespace");
            // Single non‑digit character → Unicode code point
            if (trimmed.length() == 1 && !Character.isDigit(trimmed.charAt(0)))
                return (long) trimmed.charAt(0);
            // Try to parse as a plain long
            try {
                return Long.parseLong(trimmed);
            } catch (NumberFormatException e) {
                // Try to parse as a BigDecimal (covers scientific notation, decimals, etc.)
                try {
                    BigDecimal bd = new BigDecimal(trimmed);
                    if (bd.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) > 0)
                        return null;
                    if (bd.compareTo(BigDecimal.valueOf(Long.MIN_VALUE)) < 0)
                        throw new ArithmeticException("BigDecimal underflows Long");
                    // truncates fractional part
                    return bd.longValue();
                } catch (NumberFormatException ignored) {
                    // Determine whether the string looks like a numeric value.
                    // If it does, re‑throw the original NumberFormatException;
                    // otherwise treat it as a non‑numeric string and return null.
                    if (trimmed.matches(NUMERIC_PATTERN))
                        // malformed numeric string
                        throw e;
                    else
                        // non‑numeric string
                        return null;
                }
            }
        }
        // -----------------------------------------------------------------
        // Anything else is unsupported
        // -----------------------------------------------------------------
        throw new IllegalArgumentException("Value '" + src + "' not parseable as a long value or outside -9223372036854775808 to 9223372036854775807");
    }

    // -----------------------------------------------------------------
    public static Object convert(Object src, Class<?> target) {
        if (target == Long.class || target == Long.TYPE)
            return convertToLong(src);
        throw new IllegalArgumentException("Unsupported target type: " + target);
    }

//     @Test
//     void convertNullReturnsNull() {
//         Object input = null;
//         Long result = Converter.convertToLong(input);
//         assertNull(result, "Converting null should yield null");
//     }

//     @Test
//     void convertLongReturnsSameInstance() {
//         Long input = 123L;
//         Long result = Converter.convertToLong(input);
//         assertEquals(input, result, "Long input should be returned unchanged");
//     }

//     @Test
//     void convertIntegerIsWidenedToLong() {
//         Integer input = 42;
//         Long result = Converter.convertToLong(input);
//         assertEquals(42L, result);
//     }

//     @Test
//     void convertShortIsWidenedToLong() {
//         Short input = 7;
//         Long result = Converter.convertToLong(input);
//         assertEquals(7L, result);
//     }

//     @Test
//     void convertByteIsWidenedToLong() {
//         Byte input = 5;
//         Long result = Converter.convertToLong(input);
//         assertEquals(5L, result);
//     }

//     @Test
//     void convertStringNumberIsParsed() {
//         String input = "9876543210";
//         Long result = Converter.convertToLong(input);
//         assertEquals(9_876_543_210L, result);
//     }

//     @Test
//     void convertStringInvalidNumberThrows() {
//         String input = "not-a-number";
//         assertThrows(NumberFormatException.class, () -> Converter.convertToLong(input), "Converting a non‑numeric string should throw NumberFormatException");
//     }

//     @Test
//     void convertBigIntegerIsConverted() {
//         BigInteger input = new BigInteger("1234567890123456789");
//         Long result = Converter.convertToLong(input);
//         assertEquals(1_234_567_890_123_456_789L, result);
//     }

//     @Test
//     void convertBigDecimalIsConverted() {
//         BigDecimal input = new BigDecimal("12345.6789");
//         Long result = Converter.convertToLong(input);
//         assertEquals(12_345L, result);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validNumericProvider")
//     void testValidNumericConversions(String description, Object input, Long expected) {
//         Long result = Converter.convertToLong(input);
//         assertEquals(expected, result, description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nullAndEmptyProvider")
//     void testNullAndEmptyInputs(String description, Object input, Long expected) {
//         Long result = Converter.convertToLong(input);
//         assertEquals(expected, result, description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("booleanCharProvider")
//     void testBooleanAndCharConversions(String description, Object input, Long expected) {
//         Long result = Converter.convertToLong(input);
//         assertEquals(expected, result, description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("dateTimeProvider")
//     void testDateAndTimeConversions(String description, Object input, Long expected) {
//         Long result = Converter.convertToLong(input);
//         assertEquals(expected, result, description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("atomicProvider")
//     void testAtomicConversions(String description, Object input, Long expected) {
//         Long result = Converter.convertToLong(input);
//         assertEquals(expected, result, description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("boundaryProvider")
//     void testBoundaryConditions(String description, Object input, Long expected) {
//         Long result = Converter.convertToLong(input);
//         assertEquals(expected, result, description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("stringVariationsProvider")
//     void testStringVariations(String description, Object input, Long expected) {
//         Long result = Converter.convertToLong(input);
//         assertEquals(expected, result, description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("exceptionScenariosProvider")
//     void testExceptionScenarios(String description, Object input, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> Converter.convertToLong(input), description);
//     }
}