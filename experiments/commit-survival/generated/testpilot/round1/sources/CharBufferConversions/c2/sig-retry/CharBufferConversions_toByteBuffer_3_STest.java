package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toByteBuffer(Object, Converter)}.
 */
public class CharBufferConversions_toByteBuffer_3_STest {

    @Test
    public void testToByteBuffer() {
        // Arrange – a simple String and a mock Converter that turns a Character into its byte value.
        String source = "AB";
        Converter mockConverter = Mockito.mock(Converter.class);

        // Provide a non‑null ConverterOptions with a charset to avoid NPE inside the method under test.
        ConverterOptions options = new ConverterOptions();
        options.setCharset(StandardCharsets.UTF_8);
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        // Stub the conversion of a Character to a Byte.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Byte.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   if (arg instanceof Character) {
                       return (byte) ((Character) arg).charValue();
                   }
                   // For any other type we return null – the method under test should never ask for it.
                   return null;
               });

        // Act – convert the String to a ByteBuffer.
        ByteBuffer result = CharBufferConversions.toByteBuffer(source, mockConverter);

        // Assert – the ByteBuffer contains the expected bytes and has the correct position/limit.
        assertNotNull("Resulting ByteBuffer must not be null", result);
        assertEquals("ByteBuffer limit must match source length", source.length(), result.limit());
        assertEquals("ByteBuffer position must be at start (0)", 0, result.position());

        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        byte[] expected = new byte[] { (byte) 'A', (byte) 'B' };
        assertArrayEquals("ByteBuffer content must match converted characters", expected, actual);

        // Verify that the converter was invoked exactly once per character.
        Mockito.verify(mockConverter, Mockito.times(source.length()))
               .convert(Mockito.any(Character.class), Mockito.eq(Byte.class));
        // No other interactions should have occurred.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
