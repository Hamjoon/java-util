package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DateTimeException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toBigDecimal_Test {

    private Converter converterMock;

    private MockedStatic<InstantConversions> instantConversionsMock;

    @BeforeEach
    void setupBeforeEach() {
        // The converter itself is not used by TimestampConversions, but we keep a mock
        // to pass to the delegate.
        converterMock = mock(Converter.class);
        // Mock the static method in InstantConversions that TimestampConversions delegates to.
        instantConversionsMock = mockStatic(InstantConversions.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests.
        instantConversionsMock.close();
    }

    /**
     * Data provider for the valid conversion test.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Normal timestamp with millisecond precision.
        Arguments.of("Normal timestamp", Timestamp.valueOf("2023-01-15 12:34:56.123"), new BigDecimal("12345.6789")), // Epoch start (1970‑01‑01T00:00:00Z).
        Arguments.of("Epoch start timestamp", new Timestamp(0L), BigDecimal.ZERO));
    }

    @Test
    void toBigDecimal_delegatesToInstantConversions_andReturnsResult() {
        // GIVEN
        // arbitrary epoch milliseconds
        long epochMillis = 1_617_283_945_123L;
        Timestamp timestamp = new Timestamp(epochMillis);
        Instant expectedInstant = timestamp.toInstant();
        BigDecimal expectedResult = new BigDecimal("12345.6789");
        // Stub the static call: when InstantConversions.toBigDecimal is invoked with the
        // expected Instant and any Converter, return the predetermined BigDecimal.
        instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(expectedInstant), any(Converter.class))).thenReturn(expectedResult);
        // WHEN
        BigDecimal actualResult = TimestampConversions.toBigDecimal(timestamp, converterMock);
        // THEN
        assertSame(expectedResult, actualResult, "TimestampConversions.toBigDecimal should return the value produced by InstantConversions.toBigDecimal");
        // Verify that the static method was called exactly once with the correct arguments.
        instantConversionsMock.verify(() -> InstantConversions.toBigDecimal(eq(expectedInstant), eq(converterMock)), times(1));
    }

    @Test
    void toBigDecimal_nullInputReturnsNull() {
        // GIVEN
        // Stub the static method to return null when a null Timestamp is passed.
        instantConversionsMock.when(() -> InstantConversions.toBigDecimal(isNull(), any(Converter.class))).thenReturn(null);
        // WHEN
        BigDecimal result = TimestampConversions.toBigDecimal(null, converterMock);
        // THEN
        assertNull(result, "When the source object is null, the conversion should yield null.");
        instantConversionsMock.verify(() -> InstantConversions.toBigDecimal(isNull(), eq(converterMock)), times(1));
    }

    /* --------------------------------------------------------------
     *  Valid conversion cases – parameterised
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toBigDecimal_validConversion_delegatesAndReturnsResult(String description, Timestamp timestamp, BigDecimal expectedResult) {
        // GIVEN
        Instant expectedInstant = timestamp.toInstant();
        // Stub the static delegate to return the expected BigDecimal.
        instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(expectedInstant), any(Converter.class))).thenReturn(expectedResult);
        // WHEN
        BigDecimal actual = TimestampConversions.toBigDecimal(timestamp, converterMock);
        // THEN
        assertSame(expectedResult, actual, "The method should return exactly the value produced by InstantConversions.toBigDecimal");
        instantConversionsMock.verify(() -> InstantConversions.toBigDecimal(eq(expectedInstant), eq(converterMock)), times(1));
    }

    /* --------------------------------------------------------------
     *  Null `from` argument – should throw NPE
     * -------------------------------------------------------------- */
    @Test
    void toBigDecimal_nullFrom_throwsNullPointerException() {
        // GIVEN – nothing to set up; the static mock will not be invoked.
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toBigDecimal(null, converterMock), "Casting a null source to Timestamp should result in a NullPointerException");
        // Verify that the delegate was never called because the failure occurs earlier.
        instantConversionsMock.verifyNoInteractions();
    }

    /* --------------------------------------------------------------
     *  Invalid `from` type – ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void toBigDecimal_invalidFromString_throwsClassCastException() {
        // GIVEN
        String notATimestamp = "2023-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> TimestampConversions.toBigDecimal(notATimestamp, converterMock), "A non‑Timestamp source should cause a ClassCastException");
        instantConversionsMock.verifyNoInteractions();
    }

    @Test
    void toBigDecimal_invalidFromDate_throwsClassCastException() {
        // GIVEN
        java.util.Date date = java.util.Date.from(Instant.EPOCH);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> TimestampConversions.toBigDecimal(date, converterMock), "A java.util.Date source (not a java.sql.Timestamp) should cause a ClassCastException");
        instantConversionsMock.verifyNoInteractions();
    }

    /* --------------------------------------------------------------
     *  Null `converter` argument – delegate throws NPE
     * -------------------------------------------------------------- */
    @Test
    void toBigDecimal_nullConverter_throwsNullPointerExceptionFromDelegate() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-01-15 12:34:56.123");
        Instant instant = ts.toInstant();
        // Stub the static delegate to throw NPE when the converter argument is null.
        instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(instant), isNull())).thenThrow(new NullPointerException("Converter is null"));
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> TimestampConversions.toBigDecimal(ts, null), "Passing a null Converter should propagate the NPE from InstantConversions");
        assertEquals("Converter is null", ex.getMessage());
        instantConversionsMock.verify(() -> InstantConversions.toBigDecimal(eq(instant), isNull()), times(1));
    }

    /* --------------------------------------------------------------
     *  Timestamp out of Instant range – DateTimeException
     * -------------------------------------------------------------- */
    @Test
    void toBigDecimal_timestampBeyondInstantRange_throwsDateTimeException() {
        // GIVEN – a Timestamp whose millisecond value exceeds Instant.MAX.
        Timestamp outOfRange = new Timestamp(Long.MAX_VALUE);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> TimestampConversions.toBigDecimal(outOfRange, converterMock), "Converting a Timestamp outside the Instant range should throw DateTimeException");
        // No static delegate call should have been made because the exception occurs earlier.
        instantConversionsMock.verifyNoInteractions();
    }

    @Test
    void toBigDecimal_timestampNearInstantMax_throwsDateTimeException() {
        // GIVEN – a timestamp close to the maximum supported value.
        Timestamp nearMax = Timestamp.valueOf("292278994-08-17 07:12:55.807");
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> TimestampConversions.toBigDecimal(nearMax, converterMock), "Converting a Timestamp near Instant.MAX should throw DateTimeException");
        instantConversionsMock.verifyNoInteractions();
    }
}
