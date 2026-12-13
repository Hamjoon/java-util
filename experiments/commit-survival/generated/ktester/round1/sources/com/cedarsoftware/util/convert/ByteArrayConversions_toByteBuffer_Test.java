package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toByteBuffer_Test {

    @Mock
    Converter // not used by the method but required by the signature
    converter;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the mock is clean before each test
        Mockito.reset(converter);
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(arguments(new byte[] { 0x01, 0x02, 0x03 }, false, "Proper non‑empty byte array with a mock converter"), arguments(new byte[] {}, true, "Empty byte array with a null converter"));
    }

    @Test
    void toByteBuffer_returnsByteBufferWithSameContent() {
        byte[] source = { 10, 20, 30, 40 };
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(source, converter);
        assertNotNull(buffer, "Returned ByteBuffer should not be null");
        assertEquals(source.length, buffer.remaining(), "ByteBuffer should contain all bytes");
        byte[] actual = new byte[source.length];
        buffer.get(actual);
        assertArrayEquals(source, actual, "ByteBuffer content must match the source array");
    }

    @Test
    void toByteBuffer_withEmptyArray_returnsEmptyBuffer() {
        byte[] source = new byte[0];
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(source, converter);
        assertNotNull(buffer, "Returned ByteBuffer should not be null");
        assertEquals(0, buffer.remaining(), "ByteBuffer should be empty for an empty source array");
    }

    @Test
    void toByteBuffer_withNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toByteBuffer(null, converter), "Passing null as the source should throw NullPointerException");
    }

    @Test
    void toByteBuffer_withNonByteArray_throwsClassCastException() {
        String notAByteArray = "not a byte array";
        assertThrows(ClassCastException.class, () -> ByteArrayConversions.toByteBuffer(notAByteArray, converter), "Passing a non‑byte[] object should result in ClassCastException");
    }

    @ParameterizedTest(name = "{index} => from={0}, converterIsNull={1}")
    @MethodSource("validConversionProvider")
    void toByteBuffer_validConversion(byte[] source, boolean converterIsNull, String description) {
        Converter usedConverter = converterIsNull ? null : converter;
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(source, usedConverter);
        assertNotNull(buffer, "Buffer must not be null");
        assertEquals(source.length, buffer.remaining(), "Buffer should contain exactly the source length");
        // Verify that the buffer shares the same backing array
        byte[] readBack = new byte[source.length];
        buffer.get(readBack);
        assertArrayEquals(source, readBack, "Content of the buffer must equal the original array");
    }

    @Test
    void toByteBuffer_converterNotUsed_evenIfItThrows() {
        // Create a mock that throws on any interaction
        Converter explodingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        byte[] source = new byte[] { 0x0A, 0x0B };
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(source, explodingConverter);
        assertNotNull(buffer);
        assertEquals(2, buffer.remaining());
        // Ensure the buffer still reflects the source data
        assertEquals(0x0A, buffer.get(0));
        assertEquals(0x0B, buffer.get(1));
    }

    @Test
    void toByteBuffer_largeArray_handling() {
        int size = 1024;
        byte[] largeArray = new byte[size];
        // Fill with a repeating pattern 0x00..0xFF
        for (int i = 0; i < size; i++) {
            largeArray[i] = (byte) (i & 0xFF);
        }
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(largeArray, null);
        assertNotNull(buffer);
        assertEquals(size, buffer.capacity(), "Buffer capacity must match the source array length");
        assertEquals(0, buffer.position(), "Buffer position should start at 0");
        assertEquals(size, buffer.limit(), "Buffer limit should be equal to capacity");
        // Verify first and last bytes
        assertEquals(0x00, buffer.get(0));
        assertEquals((byte) 0xFF, buffer.get(size - 1));
    }

    @Test
    void toByteBuffer_sharedBackingArray_mutability() {
        byte[] source = new byte[] { 0x01, 0x02 };
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(source, null);
        // Change the original array and verify the buffer sees the change
        source[0] = 0x09;
        assertEquals(0x09, buffer.get(0), "Buffer must reflect modifications made to the original array");
        // Change the buffer and verify the original array sees the change
        buffer.put(1, (byte) 0x0A);
        assertEquals(0x0A, source[1], "Original array must reflect modifications made through the buffer");
    }
}
