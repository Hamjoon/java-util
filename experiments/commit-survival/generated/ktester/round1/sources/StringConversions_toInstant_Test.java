package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toInstant_Test {

    /**
     * Shared {@link Converter} used by all test methods.
     */
    private static Converter converter;

    /**
     * Preserve the original default zone to restore after all tests.
     */
    private static ZoneId originalDefaultZone;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using a freshly‑created options object gives the default behaviour.
//         converter = new Converter(new ConverterOptions());
        // Force the system default zone to UTC – this makes the LocalDateTime
        // test deterministic regardless of the environment where the tests run.
        originalDefaultZone = ZoneId.systemDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone.
        TimeZone.setDefault(TimeZone.getTimeZone(originalDefaultZone));
        converter = null;
    }

    /**
     * Parses a description string like {@code "java.util.Date:2023-03-25T10:15:30Z"}
     */
    private static Object buildFromObject(Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof String) {
            String s = (String) raw;
            // Prefix‑based factories
            if (s.startsWith("java.util.Date:")) {
                Instant i = Instant.parse(s.substring("java.util.Date:".length()));
                return Date.from(i);
            }
            if (s.startsWith("java.time.ZonedDateTime:")) {
                return ZonedDateTime.parse(s.substring("java.time.ZonedDateTime:".length()));
            }
            if (s.startsWith("java.time.OffsetDateTime:")) {
                return OffsetDateTime.parse(s.substring("java.time.OffsetDateTime:".length()));
            }
            if (s.startsWith("java.time.LocalDateTime:")) {
                return LocalDateTime.parse(s.substring("java.time.LocalDateTime:".length()));
            }
            if (s.startsWith("java.util.Calendar:")) {
                // Example: "2023-03-25T10:15:30Z[UTC]"
                String inner = s.substring("java.util.Calendar:".length());
                ZonedDateTime zdt = ZonedDateTime.parse(inner);
                Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zdt.getZone()));
                cal.setTime(Date.from(zdt.toInstant()));
                return cal;
            }
            // Plain string – let the conversion logic handle it.
            return s;
        }
        // Numbers (Long, Integer, etc.) are passed through unchanged.
        return raw;
    }

    /**
     * Creates a mock {@link Converter} that throws the given exception on any method call.
     */
    private static Converter mockThrowingConverter(Class<? extends RuntimeException> exClass) {
        Converter mock = mock(Converter.class, invocation -> {
            throw exClass.getDeclaredConstructor(String.class).newInstance("Injected for test");
        });
        return mock;
    }

    private static Stream<Arguments> provideSuccessfulCases() {
        return Stream.of(// null handling – null source
        Arguments.of(null, null, "null source should yield null"), // unsupported plain Object – toZonedDateTime returns null
        Arguments.of(new Object(), null, "unsupported object should yield null"), // ISO instant string (UTC)
        Arguments.of("2023-03-25T10:15:30Z", "2023-03-25T10:15:30Z", "ISO‑8601 instant string with trailing Z"), // ISO string with offset
        Arguments.of("2023-03-25T12:15:30+02:00", "2023-03-25T10:15:30Z", "ISO‑8601 string with +02:00 offset"), // java.util.Date
        Arguments.of("java.util.Date:2023-03-25T10:15:30Z", "2023-03-25T10:15:30Z", "Date instance representing the given instant"), // ZonedDateTime with America/New_York (UTC‑5)
        Arguments.of("java.time.ZonedDateTime:2023-03-25T10:15:30-05:00[America/New_York]", "2023-03-25T15:15:30Z", "ZonedDateTime in New York converted to UTC"), // OffsetDateTime +02:00
        Arguments.of("java.time.OffsetDateTime:2023-03-25T12:15:30+02:00", "2023-03-25T10:15:30Z", "OffsetDateTime with +02:00 offset"), // LocalDateTime – system default zone is UTC (set in @BeforeAll)
        Arguments.of("java.time.LocalDateTime:2023-03-25T10:15:30", "2023-03-25T10:15:30Z", "LocalDateTime interpreted in UTC system default zone"), // Calendar set to UTC
        Arguments.of("java.util.Calendar:2023-03-25T10:15:30Z[UTC]", "2023-03-25T10:15:30Z", "Calendar instance in UTC"), // Epoch milliseconds (Long)
        Arguments.of(1679748930000L, "2023-03-25T10:15:30Z", "Long epoch milliseconds converted to Instant"), // Unsupported string format – should result in null
        Arguments.of("not-a-date", null, "unparseable string yields null"));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(Arguments.of("2023-03-25T10:15:30Z", IllegalArgumentException.class, "converter throws IllegalArgumentException"), Arguments.of("2023-03-25T10:15:30Z", NullPointerException.class, "converter throws NullPointerException"), Arguments.of("2023-03-25T10:15:30Z", RuntimeException.class, "converter throws generic RuntimeException"));
    }

    /**
     * {@code null} input must result in {@code null}.
     */
    @Test
    void toInstant_NullInput_ReturnsNull() {
        // given
        Object from = null;
        // when
        Instant result = StringConversions.toInstant(from, converter);
        // then
        assertNull(result, "Converting a null value should produce null");
    }

    /**
     * Converting an existing {@link ZonedDateTime} should yield its {@link Instant}.
     */
    @Test
    void toInstant_ZonedDateTimeInput_ReturnsSameInstant() {
        // given
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 12, 30, 45, 123_456_789, ZoneId.of("UTC"));
        Instant expected = zdt.toInstant();
        // when
        Instant actual = StringConversions.toInstant(zdt, converter);
        // then
        assertEquals(expected, actual, "Instant derived from ZonedDateTime should be unchanged");
    }

    /**
     * {@link Date} should be converted to an {@link Instant} representing the same epoch millisecond.
     */
    @Test
    void toInstant_DateInput_ReturnsEquivalentInstant() {
        // given
        Date date = new Date();
        Instant expected = date.toInstant();
        // when
        Instant actual = StringConversions.toInstant(date, converter);
        // then
        assertEquals(expected, actual, "Instant derived from java.util.Date must match date's instant");
    }

    /**
     * {@link LocalDateTime} is interpreted in the JVM's default time‑zone.
     * The test normalises both sides to the same zone to avoid flaky results.
     */
    @Test
    void toInstant_LocalDateTimeInput_ReturnsInstantInSystemDefaultZone() {
        // given
        LocalDateTime ldt = LocalDateTime.of(2022, Month.DECEMBER, 31, 23, 59, 59, 0);
        ZoneId systemZone = ZoneId.systemDefault();
        ZonedDateTime expectedZdt = ldt.atZone(systemZone);
        Instant expected = expectedZdt.toInstant();
        // when
        Instant actual = StringConversions.toInstant(ldt, converter);
        // then
        assertEquals(expected, actual, "Instant derived from LocalDateTime should be interpreted using the system default zone");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideSuccessfulCases")
    void toInstant_SuccessfulConversions(Object rawFrom, String expectedIso, String description) {
        // given
        Object from = buildFromObject(rawFrom);
        Instant expected = expectedIso == null ? null : Instant.parse(expectedIso);
        // when
        Instant actual = StringConversions.toInstant(from, converter);
        // then
        assertEquals(expected, actual, () -> "Conversion failed for case: " + description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideExceptionCases")
    void toInstant_ConverterExceptionPropagation(Object rawFrom, Class<? extends RuntimeException> exClass, String description) {
        // given
        Object from = buildFromObject(rawFrom);
        Converter throwingConverter = mockThrowingConverter(exClass);
        // when / then
        assertThrows(exClass, () -> StringConversions.toInstant(from, throwingConverter), () -> "Expected exception " + exClass.getSimpleName() + " to propagate for case: " + description);
    }
}