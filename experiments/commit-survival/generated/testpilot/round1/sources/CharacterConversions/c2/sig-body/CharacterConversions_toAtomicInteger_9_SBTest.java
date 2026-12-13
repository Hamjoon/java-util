package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toAtomicInteger(Object, Converter)}.
 */
public class CharacterConversions_toAtomicInteger_9_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange: a Character value and a mock Converter (the method does not use the converter)
        Character input = 'A'; // Unicode code point 65
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        AtomicInteger result = CharacterConversions.toAtomicInteger(input, mockConverter);

        // Assert: result is non‑null and contains the expected int value
        assertNotNull("Resulting AtomicInteger should not be null", result);
        assertEquals("AtomicInteger should contain the char's numeric value",
                     (int) input.charValue(), result.get());

        // Verify that the converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
