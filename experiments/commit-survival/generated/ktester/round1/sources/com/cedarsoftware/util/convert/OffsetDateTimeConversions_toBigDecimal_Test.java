package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toBigDecimal_Test {

    /**
     * Mocked static holder for {@link InstantConversions}.
     */
    private MockedStatic<InstantConversions> instantConversionsMock;

    /**
     * Mocked {@link Converter} – its behaviour is not exercised in this test.
     */
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh static mock and converter mock for every test.
        instantConversionsMock = Mockito.mockStatic(InstantConversions.class);
        mockConverter = mock(Converter.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid interference with other tests.
        instantConversionsMock.close();
    }

    /**
     * Supplies the valid test data described in the JSON specification.
     */
    private static Stream<Arguments> validOffsetDateTimeProvider() {
        return Stream.of(// 2023‑01‑01T00:00:00Z → epoch milli = 1672531200000
        Arguments.of("UTC midnight 2023‑01‑01", OffsetDateTime.parse("2023-01-01T00:00:00Z"), BigDecimal.valueOf(1672531200000L)), // 2023‑01‑01T12:34:56+02:00 → instant 2023‑01‑01T10:34:56Z → epoch milli = 1672570496000
        Arguments.of("Offset +02:00 example", OffsetDateTime.parse("2023-01-01T12:34:56+02:00"), BigDecimal.valueOf(1672570496000L)), // Epoch start
        Arguments.of("Epoch start", OffsetDateTime.parse("1970-01-01T00:00:00Z"), BigDecimal.valueOf(0L)));
    }

    @Test
    @DisplayName("toBigDecimal delegates to InstantConversions.toBigDecimal with the correct Instant")
    void testToBigDecimalDelegatesCorrectly() {
        // GIVEN
        OffsetDateTime offsetDateTime = OffsetDateTime.of(2023, 5, 1, 12, 34, 56, 123_456_789, // 2023‑05‑01T12:34:56.123456789+02:00
        ZoneOffset.ofHours(2));
        Instant expectedInstant = offsetDateTime.toInstant();
        BigDecimal expectedResult = new BigDecimal("12345.6789");
        // Configure the static mock to return the expected result when called with the exact arguments.
        instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(expectedInstant), eq(mockConverter))).thenReturn(expectedResult);
        // WHEN
        BigDecimal actualResult = OffsetDateTimeConversions.toBigDecimal(offsetDateTime, mockConverter);
        // THEN
        assertSame(expectedResult, actualResult, "The method should return the value supplied by InstantConversions.toBigDecimal");
        instantConversionsMock.verify(() -> InstantConversions.toBigDecimal(eq(expectedInstant), eq(mockConverter)), times(1));
    }

    @Test
    @DisplayName("toBigDecimal throws NullPointerException when source OffsetDateTime is null")
    void testToBigDecimalWithNullSource() {
        // GIVEN
        OffsetDateTime nullOffsetDateTime = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toBigDecimal(nullOffsetDateTime, mockConverter), "Passing a null OffsetDateTime should result in a NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validOffsetDateTimeProvider")
    @DisplayName("toBigDecimal converts valid OffsetDateTime values using the supplied Converter")
    void testToBigDecimalValidOffsets(String description, OffsetDateTime input, BigDecimal expectedBigDecimal) {
        // GIVEN
        Instant expectedInstant = input.toInstant();
        // The static method is expected to be called with the exact Instant and the mock converter.
        instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(expectedInstant), eq(mockConverter))).thenReturn(expectedBigDecimal);
        // WHEN
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(input, mockConverter);
        // THEN
        assertEquals(expectedBigDecimal, actual, "The returned BigDecimal must match the value supplied by the mocked InstantConversions");
        instantConversionsMock.verify(() -> InstantConversions.toBigDecimal(eq(expectedInstant), eq(mockConverter)), times(1));
    }

    @Test
    @DisplayName("toBigDecimal throws ClassCastException when 'from' is not an OffsetDateTime")
    void testToBigDecimalInvalidFromType() {
        // GIVEN
        Object notAnOffset = "2023-01-01T00:00:00Z";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toBigDecimal(notAnOffset, mockConverter), "A non‑OffsetDateTime source must cause a ClassCastException");
        // No interaction with InstantConversions should happen.
        instantConversionsMock.verifyNoInteractions();
    }

    @Test
    @DisplayName("toBigDecimal throws NullPointerException when Converter is null")
    void testToBigDecimalNullConverter() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-01T00:00:00Z");
        Instant instant = odt.toInstant();
        // Configure the static mock to throw NPE when a null converter is supplied.
        instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(instant), isNull())).thenThrow(new NullPointerException("Converter is null"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toBigDecimal(odt, null), "A null Converter should result in a NullPointerException from the delegated method");
        instantConversionsMock.verify(() -> InstantConversions.toBigDecimal(eq(instant), isNull()), times(1));
    }

    @Test
    @DisplayName("toBigDecimal propagates exceptions thrown by the Converter")
    void testToBigDecimalConverterThrows() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-01T00:00:00Z");
        Instant instant = odt.toInstant();
        // Create a dummy converter that we will pass to the static mock.
        Converter throwingConverter = mock(Converter.class);
        // The static delegation is set up to throw the same exception.
        instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(instant), eq(throwingConverter))).thenThrow(new IllegalArgumentException("Converter failure"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toBigDecimal(odt, throwingConverter), "The IllegalArgumentException from the Converter must propagate");
        assertEquals("Converter failure", ex.getMessage());
        instantConversionsMock.verify(() -> InstantConversions.toBigDecimal(eq(instant), eq(throwingConverter)), times(1));
    }
}
