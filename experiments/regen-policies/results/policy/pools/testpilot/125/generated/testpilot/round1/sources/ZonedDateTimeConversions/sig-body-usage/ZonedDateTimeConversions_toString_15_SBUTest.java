package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZonedDateTime;
import java.time.ZoneOffset;

public class ZonedDateTimeConversions_toString_15_SBUTest {

    @Test
    public void testToString() {
        // Arrange: a known ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.of("-05:00"));
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method

        // Act & Assert: normal conversion with a non‑null converter
        String result = ZonedDateTimeConversions.toString(zdt, mockConverter);
        assertEquals("2021-12-31T23:59:59-05:00", result);

        // Act & Assert: conversion with a null converter (parameter is ignored)
        String resultWithNull = ZonedDateTimeConversions.toString(zdt, null);
        assertEquals("2021-12-31T23:59:59-05:00", resultWithNull);

        // Act & Assert: passing an incompatible type should throw ClassCastException
        try {
            ZonedDateTimeConversions.toString("not a ZonedDateTime", mockConverter);
            fail("Expected ClassCastException when passing a non‑ZonedDateTime object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
