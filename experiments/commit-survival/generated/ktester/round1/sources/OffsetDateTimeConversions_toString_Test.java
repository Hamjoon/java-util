package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toString_Test{

    /** Mocked Converter – the implementation of {@code toString} does not use it,
     *  but it must be supplied to match the method signature. */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already initialises @Mock fields, nothing else required.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    void toString_returnsIsoOffsetDateTimeString() {
        // GIVEN
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 30)); // +02:30

        String expected = offsetDateTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        // WHEN
        String actual = OffsetDateTimeConversions.toString(offsetDateTime, mockConverter);

        // THEN
        assertEquals(expected, actual,
                "The string representation should match ISO_OFFSET_DATE_TIME formatting.");
    }

    @Test
    void toString_throwsClassCastExceptionWhenInputIsNotOffsetDateTime() {
        // GIVEN
        Object notAnOffsetDateTime = "2023-05-10T15:30:45+02:30";

        // WHEN / THEN
        assertThrows(ClassCastException.class,
                () -> OffsetDateTimeConversions.toString(notAnOffsetDateTime, mockConverter),
                "Passing a non‑OffsetDateTime object should result in ClassCastException.");
    }

    @Test
    void toString_throwsNullPointerExceptionWhenInputIsNull() {
        // GIVEN
        Object nullInput = null;

        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toString(nullInput, mockConverter),
                "Passing null should result in NullPointerException because the method casts without a check.");
    }
}