package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateConversions_toLong_Test {

    /**
     * The Converter is not used by {@code DateConversions.toLong}, but the method signature requires it.
     */
    @Mock
    Converter // injected by Mockito
    mockConverter;

    /**
     * Supplies valid {@link Date} and {@link Timestamp} instances together with their expected epoch millisecond values.
     */
    private static Stream<Arguments> provideValidDateObjects() {
        return Stream.of(// Epoch (0 ms)
        Arguments.of(new Date(0L), 0L), // Typical date: 2021-06-01T12:00:00Z (epoch millis 1622548800000)
        Arguments.of(new Date(1_622_548_800_000L), 1_622_548_800_000L), // java.sql.Timestamp is a subclass of java.util.Date – should behave identically
        Arguments.of(new Timestamp(1_622_548_800_000L), 1_622_548_800_000L));
    }

    /**
     * Supplies invalid inputs that should trigger exceptions.
     */
    private static Stream<Arguments> provideInvalidDateObjects() {
        return Stream.of(// Null reference – casting to Date triggers NPE
        Arguments.of(null, NullPointerException.class), // Incompatible type (String) – casting to Date triggers ClassCastException
        Arguments.of("2021-06-01", ClassCastException.class));
    }

    @Test
    void toLong_WithValidDate_ReturnsCorrectEpochMillis() {
        // GIVEN
        // a fixed epoch milli value
        long expected = 1_638_000_000_000L;
        Date date = new Date(expected);
        // WHEN
        long actual = DateConversions.toLong(date, mockConverter);
        // THEN
        assertEquals(expected, actual, "toLong should return the same epoch milliseconds as Date#getTime()");
    }

    @Test
    void toLong_WithNullArgument_ThrowsNullPointerException() {
        // GIVEN
        Date nullDate = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toLong(nullDate, mockConverter), "toLong should throw NPE when the supplied object is null");
    }

    @Test
    void toLong_WithNonDateObject_ThrowsClassCastException() {
        // GIVEN
        Object notADate = "2021-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DateConversions.toLong(notADate, mockConverter), "toLong should throw ClassCastException when the supplied object is not a Date");
    }

    /**
     * Parameterized test covering exceptional scenarios: {@code null} input and incompatible type.
     *
     * @param from               the source object to be converted (may be {@code null} or of wrong type)
     * @param expectedException the type of exception that should be thrown
     */
    @ParameterizedTest(name = "[{index}] toLong({0}) throws {1}")
    @MethodSource("provideInvalidDateObjects")
    void toLong_WithInvalidInput_ThrowsExpectedException(Object from, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> DateConversions.toLong(from, mockConverter), () -> "Expected " + expectedException.getSimpleName() + " when converting " + from);
    }

    @Test
    void toLong_WithValidDate_Explicit() {
        // GIVEN
        // a fixed epoch milli value
        long expected = 1_638_000_000_000L;
        Date date = new Date(expected);
        // WHEN
        long actual = DateConversions.toLong(date, mockConverter);
        // THEN
        assertEquals(expected, actual, "toLong should return the same epoch milliseconds as Date#getTime()");
    }

    @Test
    void toLong_WithNullArgument_Explicit() {
        // GIVEN
        Date nullDate = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toLong(nullDate, mockConverter), "toLong should throw NPE when the supplied object is null");
    }

    @Test
    void toLong_WithNonDateObject_Explicit() {
        // GIVEN
        Object notADate = "2021-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DateConversions.toLong(notADate, mockConverter), "toLong should throw ClassCastException when the supplied object is not a Date");
    }
}
