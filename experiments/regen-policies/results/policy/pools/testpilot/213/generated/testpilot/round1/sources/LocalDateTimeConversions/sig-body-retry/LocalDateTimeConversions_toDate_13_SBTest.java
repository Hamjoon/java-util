package com.cedarsoftware.util.convert;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link LocalDateTimeConversions#toDate(Object, Converter)}.
 *
 * The original test tried to mock the {@link Converter} to return a raw epoch‑millisecond value.
 * In the actual implementation {@code toDate} first converts the source object to a
 * {@code java.time.LocalDateTime} (using the supplied {@code Converter}) and then creates a
 * {@code java.util.Date} from that {@code LocalDateTime}.  Because the mock was not stubbed for the
 * {@code LocalDateTime} conversion, the method attempted to cast the original {@code String}
 * argument to {@code LocalDateTime}, resulting in a {@code ClassCastException}.
 *
 * This fixed test supplies a real {@code LocalDateTime} instance as the source value and forces the
 * JVM time‑zone to UTC so that the expected epoch‑millisecond value is deterministic regardless of the
 * environment in which the test runs.
 */
public class LocalDateTimeConversions_toDate_13_SBTest {

    private TimeZone originalTimeZone;

    @Before
    public void setUp() {
        // Preserve the original default time‑zone and force UTC for deterministic results.
        originalTimeZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @After
    public void tearDown() {
        // Restore the original default time‑zone after the test.
        TimeZone.setDefault(originalTimeZone);
    }

    @Test
    public void testToDate_WithLocalDateTime() {
        // Arrange: a known LocalDateTime and a dummy (unused) Converter mock.
        LocalDateTime ldt = LocalDateTime.of(2021, 7, 1, 0, 0, 0);
        Converter mockConverter = mock(Converter.class); // not used for this path

        // Expected epoch milliseconds for the above LocalDateTime in UTC.
        long expectedMillis = ldt.atZone(ZoneId.of("UTC")).toInstant().toEpochMilli();

        // Act: invoke the method under test.
        Date result = LocalDateTimeConversions.toDate(ldt, mockConverter);

        // Assert: the returned Date should represent the same instant.
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should be constructed from the supplied LocalDateTime",
                     new Date(expectedMillis), result);
    }
}
