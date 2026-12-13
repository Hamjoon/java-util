package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.ByteBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteBufferConversions#toCharArray(Object, Converter)}.
 */
public class ByteBufferConversions_toCharArray_5_STest {

    @Test
    public void testToCharArray() {
        // Arrange – a ByteBuffer containing the ASCII characters H, i, !
        byte[] source = new byte[] { 'H', 'i', '!' };
        ByteBuffer buffer = ByteBuffer.wrap(source);

        // Mock a Converter that knows how to turn a Byte into a Character
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(Character.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   // The framework passes a Byte (the primitive is boxed)
                   return (char) ((Byte) arg).byteValue();
               });

        // Act – invoke the method under test
        char[] result = ByteBufferConversions.toCharArray(buffer, converter);

        // Assert – the resulting char array matches the expected characters
        assertArrayEquals(new char[] { 'H', 'i', '!' }, result);

        // Verify that the converter was used exactly once per byte in the buffer
        Mockito.verify(converter, Mockito.times(source.length))
               .convert(Mockito.any(), Mockito.eq(Character.class));
    }
}
