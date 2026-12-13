package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link CalendarConversions#toAtomicLong(Object, Converter)}.
 */
public class CalendarConversions_toAtomicLong_2_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: a known instant (2023‑01‑01T12:34:56.789Z)
        Calendar calendar = new GregorianCalendar();
        calendar.setTimeInMillis(1672578896789L); // epoch millis

        // A mock Converter – the method under test does not use it, but we must supply one.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        AtomicLong result = CalendarConversions.toAtomicLong(calendar, mockConverter);

        // Assert: the AtomicLong holds the same epoch milliseconds as the Calendar.
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong value should match Calendar time in millis",
                calendar.getTimeInMillis(), result.get());

        // Verify that the converter was never interacted with.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
