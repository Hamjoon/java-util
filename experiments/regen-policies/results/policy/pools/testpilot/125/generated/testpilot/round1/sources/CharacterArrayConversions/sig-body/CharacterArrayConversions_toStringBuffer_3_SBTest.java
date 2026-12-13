package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CharacterArrayConversions_toStringBuffer_3_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange: create a Character array and a mock Converter (not used by the method)
        Character[] chars = new Character[] { 'J', 'U', 'N', 'I', 'T' };
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        StringBuffer result = CharacterArrayConversions.toStringBuffer(chars, mockConverter);

        // Assert: verify the result is a non‑null StringBuffer with the expected content
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertThat("StringBuffer should contain concatenated characters",
                result.toString(), Matchers.equalTo("JUNIT"));
        // Additionally, ensure the returned type is exactly StringBuffer
        assertTrue("Result should be an instance of StringBuffer", result instanceof StringBuffer);
    }
}
