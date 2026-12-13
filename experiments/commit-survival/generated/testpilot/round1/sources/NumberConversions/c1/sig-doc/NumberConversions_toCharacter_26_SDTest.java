package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toCharacter_26_SDTest {

    @Test
    public void testToCharacter() {
        // Arrange – a mock Converter (NumberConversions does not use it for numeric inputs)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – valid numeric conversions
        assertEquals('A', NumberConversions.toCharacter(Integer.valueOf(65), converter));
        assertEquals('a', NumberConversions.toCharacter(Long.valueOf(97L), converter));
        assertEquals('0', NumberConversions.toCharacter(Double.valueOf(48.0), converter));
        assertEquals('\uFFFF', NumberConversions.toCharacter(Integer.valueOf(65535), converter));

        // Act & Assert – value outside the char range should throw IllegalArgumentException
        try {
            NumberConversions.toCharacter(Integer.valueOf(70000), converter);
            fail("Expected IllegalArgumentException for value exceeding Character.MAX_VALUE");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(converter);
    }
}
