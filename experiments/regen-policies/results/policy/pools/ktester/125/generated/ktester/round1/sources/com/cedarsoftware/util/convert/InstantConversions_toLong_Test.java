package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.DateTimeException;
import java.util.Date;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toLong_Test {

    /**
     * Shared {@link Converter} instance – the implementation is not used by {@code toLong}.
     */
    private static Converter sharedConverter;

    /**
     * Simple dummy converter – behaves exactly like a regular {@link Converter}.
     */
//     private static class DummyConverter extends Converter {

        DummyConverter() {
//             super(new ConverterOptions());
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The method under test does not use the Converter, so a mock is sufficient.
        sharedConverter = mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        sharedConverter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// epoch instant, converter null
        Arguments.of("Convert the epoch Instant (1970‑01‑01T00:00:00Z) to long; should return 0 milliseconds.", Instant.ofEpochMilli(0), null, 0L), // non‑null Instant with a mock converter (ignored)
        Arguments.of("Convert a non‑null Instant representing 2021‑01‑01T00:00:00Z using a non‑null Converter; the Converter is ignored.", Instant.ofEpochMilli(1_609_459_200_000L), mock(Converter.class), 1_609_459_200_000L), // precise instant with milliseconds
        Arguments.of("Convert a precise Instant with milliseconds; verifies correct epoch millisecond calculation.", Instant.parse("2022-12-31T23:59:59.999Z"), null, 1_672_531_199_999L));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// null 'from' argument
        Arguments.of("Passing a null 'from' argument should result in a NullPointerException because the method casts the value to Instant before any null‑check.", null, null, NullPointerException.class), // wrong type (java.util.Date)
        Arguments.of("Providing an object that is not an Instant (e.g., java.util.Date) must cause a ClassCastException when the cast to Instant is attempted.", new Date(), null, ClassCastException.class));
    }

    private static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(Arguments.of("Passing an Instant that exceeds the positive range representable by a long (Instant.MAX) should cause a DateTimeException when toEpochMilli() is invoked.", Instant.MAX, DateTimeException.class), Arguments.of("Passing an Instant that exceeds the negative range representable by a long (Instant.MIN) should cause a DateTimeException when toEpochMilli() is invoked.", Instant.MIN, DateTimeException.class));
    }

    @Test
    void toLong_returnsEpochMilli_ofInstant() {
        // GIVEN
        long expectedMillis = 1_640_995_200_123L;
        Instant instant = Instant.ofEpochMilli(expectedMillis);
        // WHEN
        long actual = InstantConversions.toLong(instant, sharedConverter);
        // THEN
        assertEquals(expectedMillis, actual, "InstantConversions.toLong should return the Instant's epoch milli value");
    }

    @Test
    void toLong_ignoresConverterArgument() {
        // GIVEN
        long epoch = System.currentTimeMillis();
        Instant instant = Instant.ofEpochMilli(epoch);
        // Use a mock Converter to ensure no interaction occurs.
        Converter mockConverter = mock(Converter.class);
        // WHEN
        long result = InstantConversions.toLong(instant, mockConverter);
        // THEN
        assertEquals(epoch, result);
        // Verify that the mock was never called – the method does not use the Converter.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toLong_nullInstant_throwsNullPointerException() {
        // GIVEN
        Object nullInstant = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toLong(nullInstant, sharedConverter), "Passing null should result in NullPointerException because of the cast to Instant");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toLong_validConversions(String description, Object from, Converter converter, long expected) {
        // WHEN
        long actual = InstantConversions.toLong(from, converter);
        // THEN
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionProvider")
    void toLong_exceptionScenarios(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> InstantConversions.toLong(from, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("outOfRangeProvider")
    void toLong_outOfRangeInstants(String description, Instant from, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> InstantConversions.toLong(from, null), description);
    }
}