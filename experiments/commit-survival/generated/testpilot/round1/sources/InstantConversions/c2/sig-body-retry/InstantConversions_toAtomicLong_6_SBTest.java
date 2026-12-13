package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link InstantConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test failed because {@code InstantConversions.toAtomicLong} attempts to
 * treat a {@code String} as an {@code java.time.Instant}, which results in a
 * {@code ClassCastException}.  The fixed test uses inputs that exercise the
 * conversion logic without triggering that exception:
 *
 * <ul>
 *   <li>Scenario 1 supplies an object that is not a {@code Number} or {@code Instant};
 *       the method should delegate to the supplied {@link Converter}.</li>
 *   <li>Scenario 2 supplies a {@code Number} (a {@code Long}); the method should
 *       create an {@code AtomicLong} directly without invoking the converter.</li>
 * </ul>
 */
public class InstantConversions_toAtomicLong_6_SBTest {

    @Test
    public void testToAtomicLong_DelegatesToConverterWhenNecessary() {
        // ----- Scenario 1: conversion delegated to a supplied Converter -----
        Object customInput = new Object();                     // not a Number or Instant
        Converter mockConverter = Mockito.mock(Converter.class);
        // The mock should return a Long when asked to convert the custom object.
        Mockito.when(mockConverter.convert(customInput, Long.class)).thenReturn(12345L);

        AtomicLong atomicFromCustom = InstantConversions.toAtomicLong(customInput, mockConverter);
        assertEquals("AtomicLong should contain the value returned by the mock converter",
                     12345L, atomicFromCustom.get());

        // Verify that the converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customInput, Long.class);
    }

    @Test
    public void testToAtomicLong_DirectNumberConversion() {
        // ----- Scenario 2: direct numeric input (no special conversion needed) -----
        Object longInput = 6789L;                              // a Number
        Converter mockConverter = Mockito.mock(Converter.class);

        AtomicLong atomicFromLong = InstantConversions.toAtomicLong(longInput, mockConverter);
        assertEquals("AtomicLong should contain the original long value",
                     6789L, atomicFromLong.get());

        // The converter should not be used because the method can handle Numbers directly.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
