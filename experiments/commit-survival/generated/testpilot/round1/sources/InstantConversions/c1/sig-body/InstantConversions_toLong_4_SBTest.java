package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;

public class InstantConversions_toLong_4_SBTest {

    @Test
    public void testToLong() {
        // Arrange: a known Instant and a mock Converter (which should be ignored)
        Instant instant = Instant.ofEpochMilli(1_600_000_000_000L); // fixed point in time
        long expected = instant.toEpochMilli();

        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: conversion works and returns the correct epoch milli
        long result = InstantConversions.toLong(instant, mockConverter);
        assertEquals("Epoch milli should match the Instant's value", expected, result);

        // Verify that the converter was never used
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert: passing a non‑Instant should throw ClassCastException
        try {
            InstantConversions.toLong("not an instant", mockConverter);
            fail("Expected ClassCastException when converting a non‑Instant object");
        } catch (ClassCastException e) {
            // expected exception
        }
    }
}
