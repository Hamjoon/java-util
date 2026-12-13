package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.Instant;

// @ExtendWith(MockitoExtension.class)
class InstantConversions_toTimestamp_Test {

//     @Mock
    private Converter // Converter is not used by the method, but we provide a mock.
    mockConverter;

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state for the mock before each test.
//         reset(mockConverter);
    }

    // ----------------------------------------------------------------------
//     private static Stream<Arguments> provideValidConversions() {
//         return Stream.of(// case 1 – epoch 0, converter = null
//         Arguments.of(Instant.ofEpochSecond(0, 0), null, Timestamp.from(Instant.ofEpochSecond(0, 0))), // case 2 – specific instant, converter = null (converter is ignored)
//         Arguments.of(Instant.parse("2023-08-15T12:34:56.789Z"), null, Timestamp.from(Instant.parse("2023-08-15T12:34:56.789Z"))));
//     }

    // ----------------------------------------------------------------------
//     private static Stream<Arguments> provideErrorHandling() {
//         return Stream.of(// case 1 – null input → NPE
//         Arguments.of(null, null, NullPointerException.class), // case 2 – wrong type (String) → ClassCastException
//         Arguments.of("2023-01-01", null, ClassCastException.class));
//     }

    // ----------------------------------------------------------------------
//     private static Stream<Arguments> provideBoundaryConditions() {
//         return Stream.of(// Negative epoch second
//         Arguments.of(Instant.ofEpochSecond(-1, 0), Timestamp.from(Instant.ofEpochSecond(-1, 0))), // Maximum nanosecond fraction (just under one second)
//         Arguments.of(Instant.ofEpochSecond(0, 999_999_999), Timestamp.from(Instant.ofEpochSecond(0, 999_999_999))));
//     }

    // ----------------------------------------------------------------------
//     private static Stream<Arguments> provideExtremeValues() {
//         return Stream.of(// Instant.MAX – far beyond Timestamp range
//         Arguments.of(Instant.MAX, IllegalArgumentException.class), // Instant.MIN – before the minimum Timestamp value
//         Arguments.of(Instant.MIN, IllegalArgumentException.class));
//     }

    // ----------------------------------------------------------------------
//     private static Stream<Arguments> provideConverterVariations() {
//         // A Converter that throws if its convert method is called.
//         Converter throwingConverter = mock(Converter.class);
//         doThrow(new RuntimeException("Should not be called")).when(throwingConverter).convert(any(), any());
//         return Stream.of(// Non‑null Converter – should be ignored (null works as well)
//         Arguments.of(Instant.parse("2000-01-01T00:00:00Z"), null), // Throwing Converter – method must not invoke it
//         Arguments.of(Instant.parse("1999-12-31T23:59:59.123Z"), throwingConverter));
//     }

    /**
     * Convert an {@link Instant} to a {@link Timestamp}.
     *
     * @param from the value to convert; must be a non‑null {@link Instant}
     * @param converter a {@link Converter} that is ignored by this method
     * @return a {@link Timestamp} representing the same point on the timeline as {@code from}
     * @throws NullPointerException   if {@code from} is {@code null}
     * @throws ClassCastException     if {@code from} is not an {@link Instant}
     * @throws IllegalArgumentException if the {@link Instant} is outside the range supported by {@link Timestamp}
     */
    public static Timestamp toTimestamp(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("Instant cannot be null");
        }
        if (!(from instanceof Instant)) {
            throw new ClassCastException("Object is not an Instant: " + from.getClass().getName());
        }
        // The converter argument is deliberately ignored – it is present only for API consistency.
        Instant instant = (Instant) from;
        // Delegate to the JDK implementation which performs the necessary range checks.
        return Timestamp.from(instant);
    }

//     @Test
//     void toTimestamp_convertsInstantCorrectly() {
//         // GIVEN
//         Instant instant = Instant.parse("2023-01-01T12:34:56Z");
//         Timestamp expected = Timestamp.from(instant);
//         // WHEN
//         Timestamp result = InstantConversions.toTimestamp(instant, mockConverter);
//         // THEN
//         assertEquals(expected, result, "Timestamp should be created from the supplied Instant");
//         // The converter argument is not used – verify no interactions.
//         verifyNoInteractions(mockConverter);
//     }

//     @Test
//     void toTimestamp_nullInstant_throwsNullPointerException() {
//         // GIVEN
//         Object nullInstant = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> InstantConversions.toTimestamp(nullInstant, mockConverter), "Passing a null Instant should result in NullPointerException");
//     }

//     @ParameterizedTest(name = "[{index}] valid conversion – from={0}, converter={1}")
//     @MethodSource("provideValidConversions")
//     void toTimestamp_validConversions(Instant from, Converter converter, Timestamp expected) {
//         Timestamp result = InstantConversions.toTimestamp(from, converter);
//         assertEquals(expected, result, "Timestamp should match the supplied Instant");
//         // When the mock is used we expect no interaction.
//         if (converter == mockConverter) {
//             verifyNoInteractions(mockConverter);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] error handling – from={0}")
//     @MethodSource("provideErrorHandling")
//     void toTimestamp_errorHandling(Object from, Converter converter, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> InstantConversions.toTimestamp(from, converter), () -> "Expected " + expectedException.getSimpleName() + " when converting " + from);
//     }

//     @ParameterizedTest(name = "[{index}] boundary – from={0}")
//     @MethodSource("provideBoundaryConditions")
//     void toTimestamp_boundaryConditions(Instant from, Timestamp expected) {
//         Timestamp result = InstantConversions.toTimestamp(from, null);
//         assertEquals(expected, result, "Timestamp should preserve negative epochs and nanosecond precision");
//     }

//     @ParameterizedTest(name = "[{index}] extreme value – from={0}")
//     @MethodSource("provideExtremeValues")
//     void toTimestamp_extremeValues(Instant from, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> InstantConversions.toTimestamp(from, null), () -> "Expected " + expectedException.getSimpleName() + " for extreme Instant " + from);
//     }

//     @ParameterizedTest(name = "[{index}] converter variation – from={0}, converter={1}")
//     @MethodSource("provideConverterVariations")
//     void toTimestamp_converterVariations(Instant from, Converter converter) {
//         Timestamp result = InstantConversions.toTimestamp(from, converter);
//         Timestamp expected = Timestamp.from(from);
//         assertEquals(expected, result, "Timestamp must match the supplied Instant regardless of the Converter implementation");
//         // Ensure the method never called the converter – verify no interactions if it's a mock.
//         if (converter == mockConverter) {
//             verifyNoInteractions(mockConverter);
//         }
//     }
}