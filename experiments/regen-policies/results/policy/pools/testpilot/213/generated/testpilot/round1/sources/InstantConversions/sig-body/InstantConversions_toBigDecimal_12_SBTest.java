package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.Assert.*;

public class InstantConversions_toBigDecimal_12_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a known instant
        Instant instant = Instant.ofEpochSecond(1_600_000_000L, 123_456_789);
        // Expected BigDecimal = seconds + nanos/1_000_000_000
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9));

        // A dummy Converter – the method does not use it, but we must supply one
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act – normal conversion
        BigDecimal result = InstantConversions.toBigDecimal(instant, dummyConverter);

        // Assert – value matches expected
        assertEquals("BigDecimal conversion of Instant is incorrect", expected, result);

        // Act & Assert – passing a non‑Instant should throw ClassCastException
        Object notAnInstant = "I am not an instant";
        try {
            InstantConversions.toBigDecimal(notAnInstant, dummyConverter);
            fail("Expected ClassCastException when converting a non‑Instant");
        } catch (ClassCastException e) {
            // expected path
            assertTrue(e.getMessage().contains("java.time.Instant"));
        }
    }
}
