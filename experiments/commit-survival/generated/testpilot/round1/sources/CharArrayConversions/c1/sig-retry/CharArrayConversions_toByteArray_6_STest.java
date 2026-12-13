package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link CharArrayConversions#toByteArray(Object, Converter)}.
 */
public class CharArrayConversions_toByteArray_6_STest {

    @Test
    public void testToByteArray() {
        // -----------------------------------------------------------------
        // 1) When the source is a char[] the method should convert it to a
        //    byte[] using the platform default charset (UTF‑8 in the test).
        //    The method expects a non‑null Converter, so we provide a mock
        //    that returns a harmless options map (null is acceptable).
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // The implementation may call getOptions(); returning null is fine.
        Mockito.when(mockConverter.getOptions()).thenReturn(null);

        char[] charSource = "hello".toCharArray();
        byte[] expectedFromCharArray = "hello".getBytes(StandardCharsets.UTF_8);

        byte[] actualFromCharArray = CharArrayConversions.toByteArray(charSource, mockConverter);
        assertArrayEquals("Conversion from char[] did not produce the expected byte[]",
                expectedFromCharArray, actualFromCharArray);

        // -----------------------------------------------------------------
        // 2) When the source is a CharSequence the method should delegate to the
        //    supplied Converter.  We verify the delegation and the returned value.
        // -----------------------------------------------------------------
        String charSeqSource = "world";
        byte[] expectedFromCharSequence = charSeqSource.getBytes(StandardCharsets.UTF_8);

        // Configure the mock to return the expected byte[] when asked to convert.
        Mockito.when(mockConverter.convert(charSeqSource, byte[].class))
               .thenReturn(expectedFromCharSequence);

        byte[] actualFromCharSequence = CharArrayConversions.toByteArray(charSeqSource, mockConverter);
        assertArrayEquals("Conversion from CharSequence did not return the bytes supplied by the mock Converter",
                expectedFromCharSequence, actualFromCharSequence);

        // Verify that the Converter was invoked exactly once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(charSeqSource, byte[].class);
    }
}
