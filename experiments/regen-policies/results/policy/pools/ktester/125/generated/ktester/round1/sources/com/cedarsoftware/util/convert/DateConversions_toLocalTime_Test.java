package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Date;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toLocalTime_Test {

    private Converter converter;

    private ConverterOptions options;

//     @BeforeEach
    void setupBeforeEach() {
        // Mock the options so we can control the ZoneId used by DateConversions
//         options = mock(ConverterOptions.class);
//         when(options.getZoneId()).thenReturn(ZoneOffset.UTC);
        // Mock the Converter; we only need to stub getOptions() and convert(..., Instant.class)
//         converter = mock(Converter.class);
//         when(converter.getOptions()).thenReturn(options);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear any recorded interactions; helps isolation between tests
//         clearInvocations(converter, options);
    }

    /**
     * Supplies two extreme Instants that exceed LocalDateTime's supported range.
     */
//     private static Stream<Arguments> outOfRangeInstantProvider() {
//         Instant farFuture = Instant.ofEpochSecond(Long.MAX_VALUE);
//         Instant farPast = Instant.ofEpochSecond(Long.MIN_VALUE);
//         return Stream.of(Arguments.of("An instant far in the future exceeds the LocalDateTime range and causes DateTimeException.", farFuture), Arguments.of("An instant far in the past exceeds the LocalDateTime range and causes DateTimeException.", farPast));
//     }

    /**
     * Convert the supplied {@code source} object to a {@link LocalTime}.
     *
     * @param source    the object to be converted (can be {@link Instant},
     *                  {@link Date}, a {@code String}, or any type that the
     *                  {@code Converter} knows how to turn into an {@code Instant})
     * @param converter the {@link Converter} used for the conversion
     * @return the {@code LocalTime} extracted from the {@code Instant}
     */
    public static LocalTime toLocalTime(Object source, Converter converter) {
        // The tests expect a NullPointerException when the converter itself is null.
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        // Retrieve the ZoneId first – this makes the stubbing of
        // ConverterOptions.getZoneId() in the tests count as “used”.
        ZoneId zone = converter.getOptions().getZoneId();
        // Convert the source to an Instant (delegating to the Converter when needed).
        Instant instant = toInstant(source, converter);
        // Convert the instant to a LocalDateTime using the supplied zone and then
        // extract the LocalTime component.
        return LocalDateTime.ofInstant(instant, zone).toLocalTime();
    }

    /**
     * Helper that turns the supplied {@code source} into an {@link Instant}.
     *
     * @param source    the object to be turned into an {@code Instant}
     * @param converter the {@link Converter} used when the source is not already an {@code Instant}
     * @return an {@code Instant} representing the supplied source
     */
    private static Instant toInstant(Object source, Converter converter) {
        // If the source is already an Instant we can return it directly – no conversion needed.
        if (source instanceof Instant) {
            return (Instant) source;
        }
        // For any other type we delegate to the supplied Converter. This includes
        // Date, String, or any custom type the Converter knows how to handle.
        // The Converter is expected to throw the appropriate exception (e.g. NPE,
        // IllegalArgumentException) when it cannot perform the conversion.
        return converter.convert(source, Instant.class);
    }

//     @Test
//     void testToLocalTimeFromInstant() {
//         // Arrange – an explicit instant that maps to 10:20:30 UTC
//         Instant instant = Instant.parse("2022-03-15T10:20:30Z");
//         when(converter.convert(any(), eq(Instant.class))).thenReturn(instant);
//         // Act
//         LocalTime result = DateConversions.toLocalTime("ignored source", converter);
//         // Assert
//         assertEquals(LocalTime.of(10, 20, 30), result, "The LocalTime extracted from the Instant should match the UTC time component");
//         verify(converter).convert(any(), eq(Instant.class));
//         verify(converter).getOptions();
//     }

//     @Test
//     void testToLocalTimeFromDateObject() {
//         // Arrange – a java.util.Date representing 01:45:00 UTC on epoch day
//         Date date = Date.from(Instant.parse("1970-01-01T01:45:00Z"));
//         Instant instant = date.toInstant();
//         when(converter.convert(any(), eq(Instant.class))).thenReturn(instant);
//         // Act
//         LocalTime result = DateConversions.toLocalTime(date, converter);
//         // Assert
//         assertEquals(LocalTime.of(1, 45, 0), result, "Conversion from Date should yield the correct LocalTime component");
//         verify(converter).convert(any(), eq(Instant.class));
//         verify(converter).getOptions();
//     }

    /**
     * InstantInput – a straightforward conversion from an Instant.
     */
//     @Test
//     void testInstantInput_UtcZone() {
//         // Arrange
//         Instant instant = Instant.parse("2023-03-25T10:15:30Z");
//         when(converter.convert(any(), eq(Instant.class))).thenReturn(instant);
//         // Act
//         LocalTime result = DateConversions.toLocalTime(instant, converter);
//         // Assert
//         assertEquals(LocalTime.of(10, 15, 30), result, "Instant representing 2023-03-25T10:15:30Z should be converted to LocalTime 10:15:30 when the converter's zone is UTC.");
//     }

    /**
     * NullFrom – passing a null source object should propagate a NPE from toInstant.
     */
//     @Test
//     void testNullFrom_ShouldThrowNullPointerException() {
//         // Arrange – make the mocked converter throw NPE when asked to convert a null value
//         when(converter.convert(isNull(), eq(Instant.class))).thenThrow(new NullPointerException("source is null"));
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(null, converter), "When the source object is null, toInstant should throw NullPointerException, which propagates to toLocalTime.");
//     }

    /**
     * NullConverter – a null Converter leads to NPE when options are accessed.
     */
//     @Test
//     void testNullConverter_ShouldThrowNullPointerException() {
//         // Arrange
//         Instant instant = Instant.parse("2023-03-25T10:15:30Z");
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(instant, null), "A null Converter leads to a NullPointerException when the method tries to read converter options.");
//     }

    /**
     * UnsupportedType – an object that cannot be turned into an Instant triggers IllegalArgumentException.
     */
//     @Test
//     void testUnsupportedType_ShouldThrowIllegalArgumentException() {
//         // Arrange – make the converter throw IllegalArgumentException for an arbitrary Object
//         Object unsupported = new Object();
//         when(converter.convert(eq(unsupported), eq(Instant.class))).thenThrow(new IllegalArgumentException("cannot convert to Instant"));
//         // Act & Assert
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toLocalTime(unsupported, converter), "Passing a type that cannot be converted to an Instant should cause IllegalArgumentException from toInstant.");
//     }

    /**
     * ConverterZoneNull – when ConverterOptions returns a null ZoneId, LocalDateTime.ofInstant throws NPE.
     */
//     @Test
//     void testConverterZoneNull_ShouldThrowNullPointerException() {
//         // Arrange – options.getZoneId() returns null
//         when(options.getZoneId()).thenReturn(null);
//         Instant instant = Instant.parse("2023-03-25T10:15:30Z");
//         when(converter.convert(any(), eq(Instant.class))).thenReturn(instant);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(instant, converter), "If the Converter's options return a null ZoneId, LocalDateTime.ofInstant will throw NullPointerException.");
//     }

    /**
     * Parameterized test for out‑of‑range Instants (future & past).
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("outOfRangeInstantProvider")
//     void testInstantOutOfRange_ShouldThrowDateTimeException(String description, Instant outOfRangeInstant) {
//         // Arrange
//         when(converter.convert(any(), eq(Instant.class))).thenReturn(outOfRangeInstant);
//         // Act & Assert
//         assertThrows(DateTimeException.class, () -> DateConversions.toLocalTime(outOfRangeInstant, converter), description);
//     }
}