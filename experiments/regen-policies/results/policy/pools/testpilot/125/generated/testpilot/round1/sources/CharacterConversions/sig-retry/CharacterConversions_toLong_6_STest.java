package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class CharacterConversions_toLong_6_STest {

    @Test
    public void testToLong() {
        // Arrange: create a mock Converter – it should not be used for simple conversions
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: Character should be converted to its Unicode code point
        long fromChar = CharacterConversions.toLong('A', mockConverter);
        assertEquals(65L, fromChar);

        // Act & Assert: Numeric String should be parsed as a long value
        long fromString = CharacterConversions.toLong("123", mockConverter);
        assertEquals(123L, fromString);

        // Verify: the mock Converter was never invoked for these straightforward cases
        // Using verifyNoInteractions which is available in recent Mockito versions
        Mockito.verifyNoInteractions(mockConverter);
    }
}
