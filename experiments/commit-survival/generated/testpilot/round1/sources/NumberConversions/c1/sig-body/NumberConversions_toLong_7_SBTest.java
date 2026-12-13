package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigDecimal;

public class NumberConversions_toLong_7_SBTest {

    @Test
    public void testToLong() {
        // Arrange: create a mock Converter – it should never be used.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: various Number subclasses are correctly converted to long.
        assertEquals(42L, NumberConversions.toLong(Integer.valueOf(42), mockConverter));
        assertEquals(1234567890123L, NumberConversions.toLong(Long.valueOf(1234567890123L), mockConverter));
        assertEquals(3L, NumberConversions.toLong(Double.valueOf(3.9), mockConverter)); // truncates fraction
        assertEquals(-5L, NumberConversions.toLong(new BigDecimal("-5.7"), mockConverter)); // truncates fraction

        // Verify that the Converter mock was never interacted with.
        Mockito.verifyZeroInteractions(mockConverter);

        // Verify that a non‑Number argument results in a ClassCastException.
        try {
            NumberConversions.toLong("not a number", mockConverter);
            fail("Expected ClassCastException when converting a non‑Number object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
