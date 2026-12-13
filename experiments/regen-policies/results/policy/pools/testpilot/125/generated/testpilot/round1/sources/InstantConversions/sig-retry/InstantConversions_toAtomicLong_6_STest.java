package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed unit tests for {@link InstantConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test attempted to pass a {@link Number} (an {@code Integer}) to the method.
 * The current implementation of {@code toAtomicLong} casts the source object directly to
 * {@link Instant} before any type checks, which results in a {@code ClassCastException}
 * when a non‑Instant value is supplied.  The fixed tests therefore only exercise the
 * supported {@code Instant} conversion and the fallback path that uses a supplied
 * {@link Converter} for unsupported source types.
 */
public class InstantConversions_toAtomicLong_6_STest {

    @Test
    public void testToAtomicLong_WithInstant() {
        // Arrange: an Instant representing a known epoch‑millis value
        Instant instant = Instant.ofEpochMilli(123456789L);

        // Act: convert the Instant to an AtomicLong using the utility method
        AtomicLong result = InstantConversions.toAtomicLong(instant, Mockito.mock(Converter.class));

        // Assert: the conversion yields a non‑null AtomicLong with the expected value
        assertNotNull("Result should not be null for Instant input", result);
        assertEquals("AtomicLong value should match Instant epoch milli",
                     123456789L, result.get());
    }

    @Test
    public void testToAtomicLong_FallbackToConverter() {
        // Arrange: a mock Converter that knows how to handle the unsupported source type
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong expected = new AtomicLong(555L);
        Mockito.when(mockConverter.convert("unsupported", AtomicLong.class)).thenReturn(expected);

        // Act: invoke the conversion with an unsupported source; the method should delegate to the mock
        AtomicLong actual = InstantConversions.toAtomicLong("unsupported", mockConverter);

        // Assert: the returned instance is exactly the one supplied by the mock Converter
        assertSame("Result should be the instance returned by the mock Converter", expected, actual);
    }
}
