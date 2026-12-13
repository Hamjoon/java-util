package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteArrayConversions#toCharArray(Object, Converter)}.
 */
public class ByteArrayConversions_toCharArray_4_STest {

    @Test
    public void testToCharArray() {
        // Arrange – a byte array containing a zero, an ASCII letter and a negative value.
        byte[] source = new byte[] {0, 65, -1};

        // A mock Converter – it should never be invoked for a direct byte[] conversion.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the byte array to a char array.
        char[] result = ByteArrayConversions.toCharArray(source, mockConverter);

        // Assert – each byte is converted to a char using an unsigned conversion (b & 0xFF).
        char[] expected = new char[] {
                (char) (0 & 0xFF),
                (char) (65 & 0xFF),
                (char) (-1 & 0xFF)   // 0xFF == 255
        };
        assertArrayEquals("The char array should reflect unsigned conversion of each byte", expected, result);

        // Verify that the mock Converter was never used.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
