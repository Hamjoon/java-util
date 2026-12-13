package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.DateTimeException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toInstant_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter is not used by the method under test, but we provide a real instance
        // to avoid any NullPointerException in future changes.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release shared resources if any (none here).
        converter = null;
    }

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(Arguments.of("Zero seconds, no fractional part should produce the epoch instant.", new BigDecimal("0"), "1970-01-01T00:00:00Z"), Arguments.of("Positive whole seconds with .5 fraction results in 500,000,000 nanoseconds.", new BigDecimal("1.5"), "1970-01-01T00:00:01.5Z"), Arguments.of("Large whole seconds with a nine‑digit fractional part verifies correct nanosecond conversion.", new BigDecimal("123456789.123456789"), "1973-11-29T21:33:09.123456789Z"), Arguments.of("Minimum positive fractional part (1 nanosecond) should be represented exactly.", new BigDecimal("0.000000001"), "1970-01-01T00:00:00.000000001Z"), Arguments.of("Maximum 32‑bit signed int seconds with maximum nanosecond fraction tests upper boundary handling.", new BigDecimal("2147483647.999999999"), "2038-01-19T03:14:07.999999999Z"));
    }

    private static Stream<Arguments> boundaryCasesProvider() {
        return Stream.of(Arguments.of("Negative whole seconds with .5 fraction; Instant normalizes negative nanoseconds correctly.", new BigDecimal("-1.5"), "1969-12-31T23:59:58.5Z"), Arguments.of("Negative sub‑nanosecond fraction results in the previous second with 999,999,999 nanoseconds.", new BigDecimal("-0.000000001"), "1969-12-31T23:59:59.999999999Z"), Arguments.of("Value close to Long.MAX_VALUE seconds (9 223 372 036) with a half‑second fraction checks handling near the long limit.", new BigDecimal("9223372036.5"), "2262-04-11T23:47:16.5Z"));
    }

    private static Stream<Arguments> errorCasesProvider() {
        return Stream.of(Arguments.of("Passing a non‑BigDecimal (Integer) should raise a ClassCastException.", Integer.valueOf(123), ClassCastException.class), Arguments.of("Null input for the source object must result in a NullPointerException.", null, NullPointerException.class));
    }

    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(Arguments.of("Positive seconds value exceeds Instant.MAX (year 1000000000) causing DateTimeException.", new BigDecimal("31556889864403200"), DateTimeException.class), Arguments.of("Negative seconds value is lower than Instant.MIN (year -1000000000) leading to DateTimeException.", new BigDecimal("-31557014167219201"), DateTimeException.class));
    }

    @Test
    void toInstant_wholeSeconds() {
        // given
        // 12345 seconds, no fraction
        BigDecimal source = new BigDecimal("12345");
        // when
        Instant result = BigDecimalConversions.toInstant(source, converter);
        // then
        Instant expected = Instant.ofEpochSecond(12345L, 0L);
        assertEquals(expected, result, "Instant should represent whole seconds correctly");
    }

    @Test
    void toInstant_fractionalSeconds() {
        // given
        // 12345 seconds + 0.6789 fraction
        BigDecimal source = new BigDecimal("12345.6789");
        // when
        Instant result = BigDecimalConversions.toInstant(source, converter);
        // then
        // 0.6789 * 1_000_000_000
        long nanos = 678_900_000L;
        Instant expected = Instant.ofEpochSecond(12345L, nanos);
        assertEquals(expected, result, "Instant should correctly convert fractional seconds to nanos");
    }

    @Test
    void toInstant_negativeFractionalSeconds() {
        // given
        // -1.5 seconds
        BigDecimal source = new BigDecimal("-1.5");
        // when
        Instant result = BigDecimalConversions.toInstant(source, converter);
        // then
        // Instant normalises negative nanos: -0.5 sec => -2 sec + 0.5_000_000_000 nanos
        Instant expected = Instant.ofEpochSecond(-2L, 500_000_000L);
        assertEquals(expected, result, "Instant should correctly handle negative fractional seconds");
    }

    @Test
    void toInstant_nullConverterIsAllowed() {
        // given
        BigDecimal source = new BigDecimal("0.123456789");
        // when
        Instant result = BigDecimalConversions.toInstant(source, null);
        // then
        Instant expected = Instant.ofEpochSecond(0L, 123_456_789L);
        assertEquals(expected, result, "Converter argument is not used; null should be acceptable");
    }

    // ---------- Normal cases ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalCasesProvider")
    void toInstant_normal_cases(String description, BigDecimal from, String expectedIso) {
        // when
        Instant result = BigDecimalConversions.toInstant(from, converter);
        // then
        Instant expected = Instant.parse(expectedIso);
        assertEquals(expected, result, description);
    }

    // ---------- Boundary cases ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryCasesProvider")
    void toInstant_boundary_cases(String description, BigDecimal from, String expectedIso) {
        // when
        Instant result = BigDecimalConversions.toInstant(from, converter);
        // then
        Instant expected = Instant.parse(expectedIso);
        assertEquals(expected, result, description);
    }

    // ---------- Error cases (invalid input type / null) ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("errorCasesProvider")
    void toInstant_error_cases(String description, Object from, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> BigDecimalConversions.toInstant(from, converter), description);
    }

    // ---------- Exception cases (values outside Instant range) ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionCasesProvider")
    void toInstant_exception_cases(String description, BigDecimal from, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> BigDecimalConversions.toInstant(from, converter), description);
    }
}
