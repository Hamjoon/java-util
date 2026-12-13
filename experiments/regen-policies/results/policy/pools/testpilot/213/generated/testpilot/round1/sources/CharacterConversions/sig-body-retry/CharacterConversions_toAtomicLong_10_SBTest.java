package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toAtomicLong(Object, Converter)}.
 */
public class CharacterConversions_toAtomicLong_10_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);
        Character input = 'Z'; // Unicode value 90

        // Act: invoke the method under test
        AtomicLong result = CharacterConversions.toAtomicLong(input, mockConverter);

        // Assert: result is not null and contains the expected numeric value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the char's numeric value",
                (long) input.charValue(), result.get());

        // Verify that the converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
