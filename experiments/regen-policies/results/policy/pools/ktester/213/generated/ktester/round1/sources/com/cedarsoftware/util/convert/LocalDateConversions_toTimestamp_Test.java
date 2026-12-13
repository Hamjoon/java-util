package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toTimestamp_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract; create an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Provides a stream of valid conversion cases.
     * Each argument consists of:
     *   - the source object (always a {@link LocalDate}),
     *   - a {@link Converter} instance (may be {@code null} or a mock),
     *   - the expected milliseconds since the epoch.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// epoch start
        Arguments.of(LocalDate.of(1970, 1, 1), null, 0L), // typical modern date
        Arguments.of(LocalDate.of(2023, 3, 15), null, LocalDate.of(2023, 3, 15).toEpochDay() * 86_400_000L), // pre‑epoch date
        Arguments.of(LocalDate.of(1960, 1, 1), null, LocalDate.of(1960, 1, 1).toEpochDay() * 86_400_000L), // day after epoch
        Arguments.of(LocalDate.of(1970, 1, 2), null, LocalDate.of(1970, 1, 2).toEpochDay() * 86_400_000L), // day before epoch
        Arguments.of(LocalDate.of(1969, 12, 31), null, LocalDate.of(1969, 12, 31).toEpochDay() * 86_400_000L), // leap day
        Arguments.of(LocalDate.of(2020, 2, 29), null, LocalDate.of(2020, 2, 29).toEpochDay() * 86_400_000L), // far‑future date
        Arguments.of(LocalDate.of(9999, 12, 31), null, LocalDate.of(9999, 12, 31).toEpochDay() * 86_400_000L), // non‑null mock converter (should be ignored)
        Arguments.of(LocalDate.of(1970, 1, 1), Mockito.mock(Converter.class), 0L));
    }

    /**
     * Provides a stream of cases that are expected to throw an exception.
     * Each argument consists of:
     *   - the source object,
     *   - a {@link Converter} (always {@code null} for these cases),
     *   - the expected exception class.
     */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// null source
        Arguments.of(null, null, NullPointerException.class), // incompatible type (String)
        Arguments.of("2023-03-15", null, ClassCastException.class));
    }

    @Test
    void toTimestamp_EpochStartDate_ReturnsZeroTimestamp() {
        // given
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        // when
        Timestamp ts = LocalDateConversions.toTimestamp(epoch, converter);
        // then
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(0L, ts.getTime(), "Timestamp for 1970‑01‑01 should be 0 milliseconds");
    }

    @Test
    void toTimestamp_NonEpochDate_ReturnsCorrectTimestamp() {
        // given
        LocalDate date = LocalDate.of(2023, 3, 15);
        long expectedMillis = date.toEpochDay() * 86_400_000L;
        // when
        Timestamp ts = LocalDateConversions.toTimestamp(date, converter);
        // then
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(expectedMillis, ts.getTime(), "Timestamp should represent midnight of the supplied LocalDate");
    }

    @Test
    void toTimestamp_NullInput_ThrowsNullPointerException() {
        // given
        LocalDate nullDate = null;
        // when / then
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toTimestamp(nullDate, converter), "Calling toTimestamp with a null LocalDate should throw NPE");
    }

    @Test
    void toTimestamp_WrongTypeInput_ThrowsClassCastException() {
        // given
        String notALocalDate = "2023-03-15";
        // when / then
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toTimestamp(notALocalDate, converter), "Calling toTimestamp with a non‑LocalDate argument should throw ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] toTimestamp({0}, converter={1}) → expectedMillis={2}")
    @MethodSource("validConversionProvider")
    void toTimestamp_ValidInputs_ReturnsExpectedTimestamp(Object from, Converter conv, long expectedMillis) {
        // when
        Timestamp ts = LocalDateConversions.toTimestamp(from, conv);
        // then
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(expectedMillis, ts.getTime(), () -> "Timestamp for " + from + " should have " + expectedMillis + " ms since epoch");
        // If a mock converter was supplied, verify that the method did not interact with it.
        if (conv != null && Mockito.mockingDetails(conv).isMock()) {
            Mockito.verifyNoInteractions(conv);
        }
    }

    @ParameterizedTest(name = "[{index}] toTimestamp({0}) throws {2}")
    @MethodSource("exceptionProvider")
    void toTimestamp_InvalidInputs_ThrowsExpectedException(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalDateConversions.toTimestamp(from, conv), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}
