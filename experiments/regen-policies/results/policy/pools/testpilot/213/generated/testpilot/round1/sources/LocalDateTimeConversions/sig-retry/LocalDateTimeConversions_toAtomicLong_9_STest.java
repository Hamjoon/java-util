package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toAtomicLong_9_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange: a specific LocalDateTime instance
        LocalDateTime ldt = LocalDateTime.of(2020, 1, 2, 3, 4, 5);

        // Use a real Converter instance (no mocking required)
        Converter converter = new Converter();

        // Act: invoke the method under test
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(ldt, converter);

        // Assert: the result is not null
        assertNotNull("Resulting AtomicLong should not be null", result);

        // Compute the expected Long value using the same Converter
        Long expectedLong = converter.convertIfNecessary(ldt, Long.class);

        // Verify that the AtomicLong contains the expected value
        assertEquals("AtomicLong should contain the value returned by the converter",
                     expectedLong.longValue(), result.get());
    }
}
