package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toInstant_Test {

    /**
     * The Converter instance used for the calls – it is not actually consulted by the method under test.
     */
    private Converter converter;

    /**
     * A Mockito mock of Converter to verify that the method does not interact with it.
     */
    @Mock
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real Converter (with default options) – the method ignores it,
        // but it is useful to have a concrete instance for the “happy‑path” test.
        // ConverterOptions is required by the Converter constructor.
//         converter = new Converter(new ConverterOptions());
        // The mock will be used for the interaction‑verification test.
        // MockitoExtension already injects the mock into the field annotated with @Mock.
    }

//     private static Stream<Arguments> validConversionProvider() {
//         // acts as a non‑null dummy
//         Converter dummy = new Converter(new ConverterOptions());
//         return Stream.of(Arguments.of("Standard offset +02:30", OffsetDateTime.of(2023, 5, 10, 12, 30, 45, 123_456_789, ZoneOffset.ofHoursMinutes(2, 30)), null, Instant.parse("2023-05-10T10:00:45.123456789Z")), Arguments.of("Zero offset (UTC)", OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), null, Instant.parse("2023-01-01T00:00:00Z")), Arguments.of("Negative offset -05:00", OffsetDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneOffset.ofHours(-5)), null, Instant.parse("2023-05-10T17:30:45Z")), Arguments.of("Maximum positive offset +14:00", OffsetDateTime.of(2023, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(14)), null, Instant.parse("2023-12-31T09:00:00Z")), Arguments.of("Maximum negative offset -12:00", OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-12)), null, Instant.parse("2023-01-01T12:00:00Z")), Arguments.of("Pre‑epoch conversion with +02:00", OffsetDateTime.of(1960, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(2)), null, Instant.parse("1959-12-31T22:00:00Z")), Arguments.of("Non‑null dummy converter (ignored)", OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), dummy, Instant.parse("2023-01-01T00:00:00Z")));
//     }

    private static Stream<Arguments> overflowProvider() {
        return Stream.of(Arguments.of("Overflow – year far beyond Instant.MAX", OffsetDateTime.of(1_000_000_001, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), DateTimeException.class), Arguments.of("Underflow – year far before Instant.MIN", OffsetDateTime.of(-1_000_000_001, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC), DateTimeException.class));
    }

    @Test
    void toInstant_withValidOffsetDateTime_returnsCorrectInstant() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 14, 30, 45, 123_000_000, ZoneOffset.ofHours(-4));
        Instant expected = odt.toInstant();
        // WHEN
        Instant actual = OffsetDateTimeConversions.toInstant(odt, converter);
        // THEN
        assertEquals(expected, actual, "The Instant returned should match the OffsetDateTime's instant");
    }

    @Test
    void toInstant_withNullSource_throwsNullPointerException() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toInstant(nullSource, converter), "Passing null should result in a NullPointerException because the method casts to OffsetDateTime");
    }

    @Test
    void toInstant_doesNotInteractWithConverter() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.now();
        // WHEN
        OffsetDateTimeConversions.toInstant(odt, mockConverter);
        // THEN
        // The method should never call any method on the Converter instance.
        verifyNoInteractions(mockConverter);
    }

    /* --------------------------------------------------------------
     *  Happy‑path conversions – various offsets, null or dummy converter
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionProvider")
    void toInstant_validConversions(String description, OffsetDateTime input, Converter conv, Instant expected) {
        // WHEN
        Instant actual = OffsetDateTimeConversions.toInstant(input, conv);
        // THEN
        assertEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------
     *  Error conditions – null source, wrong type, overflow/underflow
     * -------------------------------------------------------------- */
    @Test
    void toInstant_nullSource_throwsNullPointerException() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toInstant(nullSource, converter), "Casting null to OffsetDateTime should result in NPE when .toInstant() is invoked");
    }

    @Test
    void toInstant_wrongType_throwsClassCastException() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 12, 30, 45);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toInstant(ldt, converter), "Passing a non‑OffsetDateTime should cause a ClassCastException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("overflowProvider")
    void toInstant_overflowOrUnderflow(String description, OffsetDateTime input, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toInstant(input, converter), description);
    }
}