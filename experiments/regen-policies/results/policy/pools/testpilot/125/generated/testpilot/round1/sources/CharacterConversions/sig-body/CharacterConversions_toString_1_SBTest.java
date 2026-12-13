package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toString(Object, Converter)}.
 */
public class CharacterConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Simple String
        String str = "hello";
        String resultStr = CharacterConversions.toString(str, mockConverter);
        assertEquals("hello", resultStr);

        // Integer (auto‑boxing)
        Integer num = 42;
        String resultNum = CharacterConversions.toString(num, mockConverter);
        assertEquals("42", resultNum);

        // Custom object with overridden toString()
        class Custom {
            @Override
            public String toString() {
                return "CustomObject";
            }
        }
        Custom custom = new Custom();
        String resultCustom = CharacterConversions.toString(custom, mockConverter);
        assertEquals("CustomObject", resultCustom);

        // Null value should produce the literal "null"
        String resultNull = CharacterConversions.toString(null, mockConverter);
        assertEquals("null", resultNull);
    }
}
