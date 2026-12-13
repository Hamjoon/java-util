package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;
import org.cedarsoftware.util.convert.Converter; // adjust the import if the Converter interface is in a different package

public class NumberConversions_toCharacter_26_SBDTest {

    @Test
    public void testToCharacter() {
        // -----------------------------------------------------------------
        // Arrange – a mock Converter that simply returns the long value of any
        // Number it receives. This mimics the default conversion behaviour
        // used by NumberConversions.toLong(...).
        // -----------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(any(), eq(Long.class))).thenAnswer(invocation -> {
            Object from = invocation.getArgument(0);
            if (from instanceof Number) {
                return ((Number) from).longValue();
            }
            throw new IllegalArgumentException("Unsupported type");
        });

        // -----------------------------------------------------------------
        // Act & Assert – normal in‑range conversions
        // -----------------------------------------------------------------
        // 65 -> 'A'
        char resultA = NumberConversions.toCharacter(65, converter);
        assertEquals('A', resultA);

        // 66L (as a Long) -> 'B'
        char resultB = NumberConversions.toCharacter(66L, converter);
        assertEquals('B', resultB);

        // 65535 (Character.MAX_VALUE) -> the highest char value
        char resultMax = NumberConversions.toCharacter(Character.MAX_VALUE, converter);
        assertEquals((char) Character.MAX_VALUE, resultMax);

        // -----------------------------------------------------------------
        // Act & Assert – out‑of‑range conversion must throw IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            NumberConversions.toCharacter(70000, converter);
            fail("Expected IllegalArgumentException for value out of char range");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("out of range"));
        }

        // Also test a negative value – should also be rejected
        try {
            NumberConversions.toCharacter(-1, converter);
            fail("Expected IllegalArgumentException for negative value");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("out of range"));
        }
    }
}
