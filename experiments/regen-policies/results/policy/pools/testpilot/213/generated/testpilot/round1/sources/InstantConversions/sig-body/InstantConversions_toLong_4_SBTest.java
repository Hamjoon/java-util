package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import org.mockito.Mockito;

public class InstantConversions_toLong_4_SBTest {

    @Test
    public void testToLong() {
        // Arrange – a known Instant and a mock Converter (not used by the method)
        Instant instant = Instant.ofEpochMilli(1_234_567_890L);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Instant to a long
        long result = InstantConversions.toLong(instant, mockConverter);

        // Assert – the result must equal the epoch milli of the Instant
        assertEquals(1_234_567_890L, result);

        // Additional check – passing a non‑Instant should throw a ClassCastException
        try {
            InstantConversions.toLong("not an instant", mockConverter);
            fail("Expected ClassCastException when converting a non‑Instant object");
        } catch (ClassCastException expected) {
            // expected path – nothing to do
        }
    }
}
