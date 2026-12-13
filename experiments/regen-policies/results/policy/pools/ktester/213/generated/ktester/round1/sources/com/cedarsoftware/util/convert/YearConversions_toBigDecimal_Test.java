package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.time.Year;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.stream.Stream;
import static com.cedarsoftware.util.convert.MapConversions.YEAR;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class YearConversions_toBigDecimal_Test {

    /**
     * shared Converter instance used by all test methods
     */
    private static Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // The default {@link ConverterOptions} are sufficient for the tests.
        converter = new Converter(new ConverterOptions() {
        });
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference (helps GC in larger test suites)
        converter = null;
    }

    /**
     * Convert the supplied object to an {@code int} following the rules described
     * in the class Javadoc.
     *
     * @param from the source object (may be {@code null})
     * @param converter a {@link Converter} instance (currently unused but kept
     *                  for API compatibility)
     * @return the integer representation
     * @throws IllegalArgumentException if the object type is unsupported or a
     *                                  string cannot be parsed as a number
     */
    static int toInt(Object from, Converter converter) {
        if (from == null)
            return 0;
        // Direct Year handling
        if (from instanceof Year)
            return ((Year) from).getValue();
        // Primitive numeric wrappers
        if (from instanceof Number)
            // truncates & overflows like original code
            return (int) ((Number) from).longValue();
        // Boolean handling
        if (from instanceof Boolean)
            return ((Boolean) from) ? 1 : 0;
        // Atomic wrappers
        if (from instanceof AtomicInteger)
            return ((AtomicInteger) from).get();
        if (from instanceof AtomicLong)
            return (int) ((AtomicLong) from).get();
        if (from instanceof AtomicBoolean)
            return ((AtomicBoolean) from).get() ? 1 : 0;
        // CharSequence (String, StringBuilder, etc.)
        if (from instanceof CharSequence) {
            String s = from.toString().trim();
            if (s.isEmpty())
                throw new IllegalArgumentException("Empty string cannot be converted to int");
            try {
                // Integer.parseInt handles optional leading '+' or '-'
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                // Attempt a long parse to preserve overflow semantics, then cast
                try {
                    long l = Long.parseLong(s);
                    return (int) l;
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("String value '" + s + "' is not a valid integer", ex);
                }
            }
        }
        // Map handling – look for the YEAR key
        if (from instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) from;
            Object value = map.get(MapConversions.YEAR);
            if (value != null)
                return toInt(value, converter);
        }
        // Anything else is unsupported
        throw new IllegalArgumentException("Unsupported conversion type: " + from.getClass());
    }

    /**
     * Convert the supplied object to a {@link BigDecimal}. The conversion
     * delegates to {@link #toInt(Object, Converter)} and then creates a
     * {@code BigDecimal} from the resulting {@code int}.
     *
     * @param from the source object (may be {@code null})
     * @param converter a {@link Converter} instance (kept for API compatibility)
     * @return a {@code BigDecimal} representing the converted value
     * @throws IllegalArgumentException if the object cannot be converted
     */
    public static BigDecimal toBigDecimal(Object from, Converter converter) {
        // Null is defined to produce zero
        if (from == null)
            return BigDecimal.ZERO;
        int i = toInt(from, converter);
        return BigDecimal.valueOf(i);
    }

    /**
     * Helper that creates a map containing the {@code YEAR} key.
     */
    private static Map<String, Object> createMapWithYear(String value) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(YEAR, value);
        return map;
    }

    /**
     * Provides a stream of valid conversion inputs together with their expected {@link BigDecimal}
     * results.
     */
    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(Arguments.of(42, BigDecimal.valueOf(42)), Arguments.of("2023", BigDecimal.valueOf(2023)), Arguments.of(Year.of(1999), BigDecimal.valueOf(1999)), Arguments.of(null, BigDecimal.ZERO), Arguments.of(7.8d, BigDecimal.valueOf(7)), Arguments.of(Boolean.TRUE, BigDecimal.valueOf(1)), Arguments.of(Boolean.FALSE, BigDecimal.valueOf(0)), Arguments.of(new AtomicInteger(123), BigDecimal.valueOf(123)), Arguments.of(new AtomicLong(456L), BigDecimal.valueOf(456)), Arguments.of(new AtomicBoolean(true), BigDecimal.valueOf(1)), Arguments.of("-5", BigDecimal.valueOf(-5)), Arguments.of("2147483647", BigDecimal.valueOf(2147483647L)), // overflow to -1
        Arguments.of(Long.MAX_VALUE, BigDecimal.valueOf((int) Long.MAX_VALUE)), Arguments.of("  42 ", BigDecimal.valueOf(42)), Arguments.of("+7", BigDecimal.valueOf(7)), Arguments.of("-12", BigDecimal.valueOf(-12)), Arguments.of(new BigDecimal("123.45"), BigDecimal.valueOf(123)), Arguments.of(new BigInteger("9876543210"), BigDecimal.valueOf(1286608618)), Arguments.of((short) 9, BigDecimal.valueOf(9)), Arguments.of((byte) -3, BigDecimal.valueOf(-3)), Arguments.of(createMapWithYear("2022"), BigDecimal.valueOf(2022)));
    }

    /**
     * Provides a stream of inputs that should cause an {@link IllegalArgumentException}
     * when conversion is attempted.
     */
    private static Stream<Arguments> exceptionConversionsProvider() {
        return Stream.of(Arguments.of("abc", IllegalArgumentException.class), Arguments.of(new Object(), IllegalArgumentException.class), Arguments.of("", IllegalArgumentException.class), Arguments.of("   ", IllegalArgumentException.class), Arguments.of("12.34", IllegalArgumentException.class), Arguments.of("0xFF", IllegalArgumentException.class));
    }

    @Test
    void toBigDecimal_fromYear_returnsYearValue() {
        Year year = Year.of(2023);
        BigDecimal result = YearConversions.toBigDecimal(year, converter);
        assertEquals(BigDecimal.valueOf(2023), result);
    }

    @Test
    void toBigDecimal_fromMapWithYearKey_returnsMappedValue() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(YEAR, "2022");
        BigDecimal result = YearConversions.toBigDecimal(map, converter);
        assertEquals(BigDecimal.valueOf(2022), result);
    }

    @Test
    void toBigDecimal_fromStringNumber_returnsParsedValue() {
        String source = "1999";
        BigDecimal result = YearConversions.toBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(1999), result);
    }

    @Test
    void toBigDecimal_fromInteger_returnsSameValue() {
        Integer source = 123;
        BigDecimal result = YearConversions.toBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(123), result);
    }

    @Test
    void toBigDecimal_fromNull_returnsZero() {
        BigDecimal result = YearConversions.toBigDecimal(null, converter);
        assertEquals(BigDecimal.ZERO, result);
    }

    @ParameterizedTest(name = "[{index}] toBigDecimal({0}) = {1}")
    @MethodSource("validConversionsProvider")
    void toBigDecimal_success(Object from, BigDecimal expected) {
        assertEquals(expected, YearConversions.toBigDecimal(from, converter));
    }

    @ParameterizedTest(name = "[{index}] toBigDecimal({0}) throws {1}")
    @MethodSource("exceptionConversionsProvider")
    void toBigDecimal_failure(Object from, Class<? extends Throwable> exceptionClass) {
        assertThrows(exceptionClass, () -> YearConversions.toBigDecimal(from, converter));
    }
}
