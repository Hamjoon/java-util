package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toBigInteger_Test {

    // a real (but unused) Converter instance
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Use a Mockito mock for Converter; no real options are needed.
        converter = mock(Converter.class);
    }

    @Test
    void toBigInteger_delegatesToInstantConversions() {
        // GIVEN
        Object source = "any source object";
        Instant dummyInstant = Instant.ofEpochSecond(1_600_000_000L, 123_456_789L);
        BigInteger expected = new BigInteger("1234567890123456789");
        // Mock the static methods that toBigInteger relies on.
        try (MockedStatic<LocalDateTimeConversions> ldtMock = mockStatic(LocalDateTimeConversions.class);
            MockedStatic<InstantConversions> icMock = mockStatic(InstantConversions.class)) {
            // Stub LocalDateTimeConversions.toInstant to return our dummy instant.
            ldtMock.when(() -> LocalDateTimeConversions.toInstant(source, converter)).thenReturn(dummyInstant);
            // Stub InstantConversions.toBigInteger to return the expected BigInteger.
            icMock.when(() -> InstantConversions.toBigInteger(dummyInstant, converter)).thenReturn(expected);
            // WHEN
            BigInteger actual = LocalDateTimeConversions.toBigInteger(source, converter);
            // THEN
            assertEquals(expected, actual, "The result should be the value returned by InstantConversions.toBigInteger");
            // Verify that the static methods were called exactly once with the expected arguments.
            ldtMock.verify(() -> LocalDateTimeConversions.toInstant(source, converter), times(1));
            icMock.verify(() -> InstantConversions.toBigInteger(dummyInstant, converter), times(1));
        }
    }

    @Test
    void toBigInteger_nullSourceReturnsNull() {
        // GIVEN
        Object source = null;
        // When the source is null, we assume the internal toInstant will also return null.
        // The InstantConversions.toBigInteger method is expected to return null for a null instant.
        try (MockedStatic<LocalDateTimeConversions> ldtMock = mockStatic(LocalDateTimeConversions.class);
            MockedStatic<InstantConversions> icMock = mockStatic(InstantConversions.class)) {
            ldtMock.when(() -> LocalDateTimeConversions.toInstant(null, converter)).thenReturn(null);
            icMock.when(() -> InstantConversions.toBigInteger(null, converter)).thenReturn(null);
            // WHEN
            BigInteger actual = LocalDateTimeConversions.toBigInteger(null, converter);
            // THEN
            assertNull(actual, "A null source should ultimately produce a null BigInteger");
            ldtMock.verify(() -> LocalDateTimeConversions.toInstant(null, converter), times(1));
            icMock.verify(() -> InstantConversions.toBigInteger(null, converter), times(1));
        }
    }

    @Test
    void toBigInteger_nullFrom_throwsNullPointerException() {
        // GIVEN
        Object from = null;
        Converter mockConverter = mock(Converter.class);
        try (MockedStatic<LocalDateTimeConversions> ldtMock = mockStatic(LocalDateTimeConversions.class)) {
            // Simulate the behaviour of toInstant when 'from' is null – it throws NPE.
            ldtMock.when(() -> LocalDateTimeConversions.toInstant(null, mockConverter)).thenThrow(new NullPointerException("from is null"));
            // WHEN / THEN
            NullPointerException ex = assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toBigInteger(null, mockConverter), "Calling toBigInteger with a null 'from' should throw NullPointerException");
            assertEquals("from is null", ex.getMessage());
            ldtMock.verify(() -> LocalDateTimeConversions.toInstant(null, mockConverter), times(1));
        }
    }

    @Test
    void toBigInteger_nullConverter_throwsNullPointerException() {
        // GIVEN
        // any non‑null source
        Object from = new java.util.Date();
        Converter nullConverter = null;
        try (MockedStatic<LocalDateTimeConversions> ldtMock = mockStatic(LocalDateTimeConversions.class)) {
            // Simulate the behaviour of toInstant when the converter argument is null.
            ldtMock.when(() -> LocalDateTimeConversions.toInstant(from, null)).thenThrow(new NullPointerException("converter is null"));
            // WHEN / THEN
            NullPointerException ex = assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toBigInteger(from, null), "Passing a null Converter should cause NullPointerException");
            assertEquals("converter is null", ex.getMessage());
            ldtMock.verify(() -> LocalDateTimeConversions.toInstant(from, null), times(1));
        }
    }

    @Test
    void toBigInteger_unsupportedType_throwsIllegalArgumentException() {
        // GIVEN
        // type that toInstant cannot handle
        Object unsupported = new Object();
        Converter mockConverter = mock(Converter.class);
        try (MockedStatic<LocalDateTimeConversions> ldtMock = mockStatic(LocalDateTimeConversions.class)) {
            ldtMock.when(() -> LocalDateTimeConversions.toInstant(unsupported, mockConverter)).thenThrow(new IllegalArgumentException("Unsupported type"));
            // WHEN / THEN
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toBigInteger(unsupported, mockConverter), "Unsupported source type should result in IllegalArgumentException");
            assertEquals("Unsupported type", ex.getMessage());
            ldtMock.verify(() -> LocalDateTimeConversions.toInstant(unsupported, mockConverter), times(1));
        }
    }

    @Test
    void toBigInteger_invalidString_throwsDateTimeParseException() {
        // GIVEN
        String badString = "not-a-date";
        Converter mockConverter = mock(Converter.class);
        try (MockedStatic<LocalDateTimeConversions> ldtMock = mockStatic(LocalDateTimeConversions.class)) {
            ldtMock.when(() -> LocalDateTimeConversions.toInstant(badString, mockConverter)).thenThrow(DateTimeParseException.class);
            // WHEN / THEN
            assertThrows(DateTimeParseException.class, () -> LocalDateTimeConversions.toBigInteger(badString, mockConverter), "A non‑parseable date string should propagate DateTimeParseException");
            ldtMock.verify(() -> LocalDateTimeConversions.toInstant(badString, mockConverter), times(1));
        }
    }

    @Test
    void toBigInteger_toInstantReturnsNull_throwsNullPointerException() {
        // GIVEN
        // a value that toInstant might return null for
        Object from = new java.util.HashMap<>();
        Converter mockConverter = mock(Converter.class);
        Instant nullInstant = null;
        try (MockedStatic<LocalDateTimeConversions> ldtMock = mockStatic(LocalDateTimeConversions.class);
            MockedStatic<InstantConversions> icMock = mockStatic(InstantConversions.class)) {
            // toInstant returns null
            ldtMock.when(() -> LocalDateTimeConversions.toInstant(from, mockConverter)).thenReturn(nullInstant);
            // InstantConversions.toBigInteger throws NPE when given a null Instant
            icMock.when(() -> InstantConversions.toBigInteger(nullInstant, mockConverter)).thenThrow(new NullPointerException("instant is null"));
            // WHEN / THEN
            NullPointerException ex = assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toBigInteger(from, mockConverter), "If toInstant returns null, the subsequent call should throw NullPointerException");
            assertEquals("instant is null", ex.getMessage());
            ldtMock.verify(() -> LocalDateTimeConversions.toInstant(from, mockConverter), times(1));
            icMock.verify(() -> InstantConversions.toBigInteger(nullInstant, mockConverter), times(1));
        }
    }
}
