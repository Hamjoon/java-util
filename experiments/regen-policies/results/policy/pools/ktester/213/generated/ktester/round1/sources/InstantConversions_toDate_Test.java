package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toDate_Test {

    private Converter converter;

    // -----------------------------------------------------------------
    private static final class CustomType {

        private final String value;

        CustomType(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomType{" + value + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // Using a default (empty) options object is sufficient for these tests.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> validNumericProvider() {
        return Stream.of(Arguments.of("Zero long value should be converted to the epoch date.", 0L, 0L), Arguments.of("Integer value is promoted to long and converted to the corresponding date.", 123_456_789, 123_456_789L), Arguments.of("String containing a numeric epoch millisecond value should be parsed and converted.", "1609459200000", 1_609_459_200_000L));
    }

    private static Stream<Arguments> validDateTypesProvider() {
        return Stream.of(Arguments.of("java.util.Date instance should be converted to a new Date with the same instant.", new Date(1_622_505_600_000L), 1_622_505_600_000L), Arguments.of("java.sql.Timestamp should be converted using its underlying epoch milliseconds.", new java.sql.Timestamp(1_622_505_600_000L), 1_622_505_600_000L), Arguments.of("Instant is directly mapped to epoch milliseconds.", Instant.ofEpochMilli(1_622_505_600_000L), 1_622_505_600_000L));
    }

    private static Stream<Arguments> validJavaTimeProvider() {
        // The library treats LocalDateTime and LocalDate as UTC (per test description)
        return Stream.of(Arguments.of("LocalDateTime is interpreted as UTC and converted to the corresponding epoch milliseconds.", LocalDateTime.of(2021, 5, 1, 12, 30, 15), LocalDateTime.of(2021, 5, 1, 12, 30, 15).atZone(ZoneOffset.UTC).toInstant().toEpochMilli()), Arguments.of("LocalDate is treated as start‑of‑day UTC.", LocalDate.of(2021, 5, 1), LocalDate.of(2021, 5, 1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()));
    }

    private static Stream<Arguments> invalidConversionsProvider() {
        return Stream.of(Arguments.of("LocalTime does not contain a date component; conversion to Date is undefined and should raise an exception.", LocalTime.of(12, 30, 15), IllegalArgumentException.class), Arguments.of("Boolean values are not supported for date conversion.", true, IllegalArgumentException.class), Arguments.of("Null source object should cause a NullPointerException (or equivalent) because toLong cannot derive a value.", null, NullPointerException.class), Arguments.of("UUID type is not supported for date conversion and should raise IllegalArgumentException.", UUID.randomUUID(), IllegalArgumentException.class), Arguments.of("Array types are not convertible to a date; conversion should fail with IllegalArgumentException.", new int[] { 1, 2, 3 }, IllegalArgumentException.class), Arguments.of("String that cannot be parsed as a numeric epoch millisecond should cause NumberFormatException.", "not-a-number", NumberFormatException.class), Arguments.of("Numeric value exceeding Long.MAX_VALUE cannot be represented as epoch millis; conversion should fail with IllegalArgumentException.", "9223372036854775808", IllegalArgumentException.class), Arguments.of("Map without the required INSTANT key cannot be converted to a date and should raise IllegalArgumentException.", Collections.singletonMap("someKey", 12_345L), IllegalArgumentException.class), Arguments.of("java.sql.Time represents a time‑of‑day without a date; conversion to Date is undefined and must throw IllegalArgumentException.", new java.sql.Time(123_456_789L), IllegalArgumentException.class));
    }

    @Test
    void toDateFromDateReturnsSameInstant() {
        Date now = new Date();
        Date result = InstantConversions.toDate(now, converter);
        assertEquals(now.getTime(), result.getTime(), "Converting a Date should preserve the epoch milliseconds");
    }

    @Test
    void toDateFromInstantReturnsEquivalentDate() {
        Instant instant = Instant.now();
        Date expected = Date.from(instant);
        Date result = InstantConversions.toDate(instant, converter);
        assertEquals(expected.getTime(), result.getTime(), "Converting an Instant should produce a Date with the same epoch millis");
    }

    @Test
    void toDateFromLongMillisReturnsCorrectDate() {
        long millis = System.currentTimeMillis();
        Date expected = new Date(millis);
        Date result = InstantConversions.toDate(millis, converter);
        assertEquals(expected.getTime(), result.getTime(), "Converting a Long (epoch millis) should produce the correct Date");
    }

    @Test
    void toDateFromCalendarReturnsCorrectDate() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.JANUARY, 15, 12, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        long expectedMillis = cal.getTimeInMillis();
        Date result = InstantConversions.toDate(cal, converter);
        assertEquals(expectedMillis, result.getTime(), "Converting a Calendar should use its time-in-millis value");
    }

    @Test
    void toDateFromLocalDateTimeUsesSystemDefaultZone() {
        // The Converter falls back to the system default zone when converting
        // a LocalDateTime to a long. We compute the expected epoch millis
        // using the same zone to keep the test deterministic.
        LocalDateTime ldt = LocalDateTime.of(2022, Month.DECEMBER, 31, 23, 59, 59, 0);
        ZoneId zone = ZoneId.systemDefault();
        long expectedMillis = ldt.atZone(zone).toInstant().toEpochMilli();
        Date result = InstantConversions.toDate(ldt, converter);
        assertEquals(expectedMillis, result.getTime(), "Converting a LocalDateTime should respect the system default time‑zone");
    }

    @Test
    void toDateFromNullReturnsEpochZeroDate() {
        Date result = InstantConversions.toDate(null, converter);
        assertEquals(0L, result.getTime(), "Converting null should result in a Date representing epoch start (0 ms)");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validNumericProvider")
    void validNumericConversions(String description, Object input, long expectedMillis) {
        Date result = InstantConversions.toDate(input, converter);
        assertEquals(expectedMillis, result.getTime(), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validDateTypesProvider")
    void validDateTypesConversions(String description, Object input, long expectedMillis) {
        Date result = InstantConversions.toDate(input, converter);
        assertEquals(expectedMillis, result.getTime(), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validJavaTimeProvider")
    void validJavaTimeConversions(String description, Object input, long expectedMillis) {
        Date result = InstantConversions.toDate(input, converter);
        assertEquals(expectedMillis, result.getTime(), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidConversionsProvider")
    void invalidConversions(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> InstantConversions.toDate(input, converter), description);
    }

    // -----------------------------------------------------------------
    @Test
    void customConverterReturnsFixedLong() {
        // Arrange a dummy source object
        Object customSrc = new CustomType("abc");
        // Mock a Converter that returns 555L for this source
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(customSrc), eq(Long.class))).thenReturn(555L);
        Date result = InstantConversions.toDate(customSrc, mockConverter);
        assertEquals(555L, result.getTime(), "When a custom Converter returns 555L the resulting Date must represent that epoch.");
    }

    @Test
    void customConverterThrowsRuntimeException() {
        Object customSrc = new CustomType("xyz");
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(customSrc), eq(Long.class))).thenThrow(new RuntimeException("converter failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> InstantConversions.toDate(customSrc, mockConverter), "A RuntimeException thrown by the Converter must be propagated.");
        assertEquals("converter failure", ex.getMessage());
    }

    @Test
    void customConverterReturnsNullLeadsToNPE() {
        Object customSrc = new CustomType("abc");
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(customSrc), eq(Long.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> InstantConversions.toDate(customSrc, mockConverter), "If the Converter returns null, toLong receives null and a NullPointerException is expected.");
    }
}