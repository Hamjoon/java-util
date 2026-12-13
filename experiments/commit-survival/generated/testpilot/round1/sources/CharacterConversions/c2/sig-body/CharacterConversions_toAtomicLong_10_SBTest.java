package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

public class CharacterConversions_toAtomicLong_10_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: valid Character input should produce an AtomicLong with the char's numeric value
        Character ch = 'Z'; // Unicode value 90
        AtomicLong atomicResult = CharacterConversions.toAtomicLong(ch, mockConverter);
        assertNotNull("Resulting AtomicLong should not be null", atomicResult);
        assertEquals("AtomicLong should contain the numeric value of the character", (long) ch.charValue(), atomicResult.get());

        // Act & Assert: passing a non‑Character (e.g., Integer) should throw a ClassCastException
        try {
            Integer invalid = 123;
            CharacterConversions.toAtomicLong(invalid, mockConverter);
            fail("Expected ClassCastException when passing a non‑Character object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("java.lang.Integer"));
        }
    }
}
