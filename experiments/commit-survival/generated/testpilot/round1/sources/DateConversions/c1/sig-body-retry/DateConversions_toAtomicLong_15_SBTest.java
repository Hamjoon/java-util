package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toAtomicLong(Date, Converter)}.
 *
 * The original test attempted to pass values that are not {@code Date}
 * instances (e.g., {@code Long}, {@code String}) which caused a
 * {@code ClassCastException} because the method signature expects a
 * {@code Date}.  The fixed tests now exercise the method with the
 * correct argument types and also verify the behaviour when a
 * {@code Converter} is supplied (it should not be used for a {@code Date}
 * source).
 */
public class DateConversions_toAtomicLong_15_SBTest {

    @Test
    public void testToAtomicLongFromDate() {
        // Convert a java.util.Date (epoch milliseconds) to AtomicLong
        Date date = new Date(789L);
        AtomicLong result = DateConversions.toAtomicLong(date, null);
        assertNotNull("Result should not be null", result);
        assertEquals("AtomicLong value should match Date#getTime()", 789L, result.get());
    }

    @Test
    public void testToAtomicLongFromNull() {
        // Null source should result in null (no NPE)
        AtomicLong result = DateConversions.toAtomicLong(null, null);
        assertNull("Result should be null when source is null", result);
    }

    @Test
    public void testToAtomicLongWithConverterNotUsed() {
        // Provide a mock Converter – it should never be invoked because the source is already a Date
        Converter mockConverter = Mockito.mock(Converter.class);
        Date date = new Date(456L);

        AtomicLong result = DateConversions.toAtomicLong(date, mockConverter);
        assertNotNull("Result should not be null", result);
        assertEquals("AtomicLong value should match Date#getTime()", 456L, result.get());

        // Verify that the mock Converter was never called
        Mockito.verifyNoInteractions(mockConverter);
    }
}
