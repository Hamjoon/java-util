package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link OffsetDateTimeConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test attempted to pass a {@code String} as the source value,
 * which caused a {@code ClassCastException} because the implementation
 * casts the source directly to {@code OffsetDateTime} without a type‑check.
 * The fixed test now verifies the successful conversion of a real
 * {@code OffsetDateTime} and asserts that an inappropriate source type
 * results in the expected exception.
 */
public class OffsetDateTimeConversions_toAtomicLong_3_SBTest {

    @Test
    public void testToAtomicLong_directConversion() {
        // -----------------------------------------------------------------
        // 1) Direct conversion of an OffsetDateTime (no Converter needed)
        // -----------------------------------------------------------------
        OffsetDateTime odt = OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        long expectedMillis = odt.toInstant().toEpochMilli();

        AtomicLong atomicFromOdt = OffsetDateTimeConversions.toAtomicLong(odt, null);
        assertNotNull("Resulting AtomicLong must not be null", atomicFromOdt);
        assertEquals("AtomicLong should contain the epoch‑millis of the OffsetDateTime",
                expectedMillis, atomicFromOdt.get());
    }

    @Test
    public void testToAtomicLong_invalidSourceThrowsClassCastException() {
        // -----------------------------------------------------------------
        // 2) Passing a non‑OffsetDateTime source should result in a
        //    ClassCastException (the current library behaviour).
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String dummyObject = "dummy";

        try {
            OffsetDateTimeConversions.toAtomicLong(dummyObject, mockConverter);
            fail("Expected ClassCastException to be thrown for non‑OffsetDateTime source");
        } catch (ClassCastException e) {
            // Expected exception – verify that the mock was never used
            Mockito.verifyNoInteractions(mockConverter);
        }
    }
}
