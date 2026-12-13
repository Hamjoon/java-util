package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link DurationConversions#toTimestamp(Object, Converter)}.
 */
public class DurationConversions_toTimestamp_7_STest {

    /**
     * Verify that passing an object that is not a {@code java.time.Duration},
     * {@code java.util.Date}, or {@code java.sql.Timestamp} results in a
     * {@code ClassCastException}.  The current implementation attempts to cast
     * the source object to {@code java.time.Duration} before delegating to the
     * {@link Converter}, which throws the exception.
     */
    @Test
    public void testToTimestamp_throwsOnUnknownObject() {
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();

        try {
            DurationConversions.toTimestamp(unknown, mockConverter);
            fail("Expected ClassCastException to be thrown for an unknown source object");
        } catch (ClassCastException e) {
            // expected – verify that the mock converter was never consulted
            Mockito.verifyZeroInteractions(mockConverter);
        }
    }

    /**
     * Verify that a {@link java.util.Date} is converted directly to a
     * {@link java.sql.Timestamp} without invoking the {@link Converter}.
     */
    @Test
    public void testToTimestamp_convertsDateDirectly() {
        Converter mockConverter = Mockito.mock(Converter.class);
        Date date = new Date(1_609_459_200_000L); // 2021‑01‑01 00:00:00 UTC
        Timestamp expected = new Timestamp(date.getTime());

        Timestamp result = DurationConversions.toTimestamp(date, mockConverter);
        assertEquals("Timestamp created from Date should match the Date's epoch millis",
                expected, result);

        // Ensure the Converter was not consulted for a Date instance.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
