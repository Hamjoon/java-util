package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.ZoneOffset;

public class OffsetDateTimeConversions_toOffsetTime_14_SBTest {

    @Test
    public void testToOffsetTime() {
        // Arrange: create a known OffsetDateTime instance
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 15,               // year, month, day
                13, 45, 30, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 30) // +02:30 offset
        );

        // Expected result is simply the OffsetTime part of the OffsetDateTime
        OffsetTime expected = offsetDateTime.toOffsetTime();

        // Act & Assert: conversion with a null converter (converter is unused)
        OffsetTime actualNullConverter = OffsetDateTimeConversions.toOffsetTime(offsetDateTime, null);
        assertEquals("Conversion with null converter should match expected OffsetTime", expected, actualNullConverter);

        // Act & Assert: conversion with a mocked Converter (still unused by the method)
        Converter mockConverter = Mockito.mock(Converter.class);
        OffsetTime actualMockConverter = OffsetDateTimeConversions.toOffsetTime(offsetDateTime, mockConverter);
        assertEquals("Conversion with mock converter should match expected OffsetTime", expected, actualMockConverter);
    }
}
