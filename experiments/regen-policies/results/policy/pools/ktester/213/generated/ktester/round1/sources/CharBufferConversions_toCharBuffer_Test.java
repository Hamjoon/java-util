package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.nio.*;
import java.util.stream.Stream;

class CharBufferConversions_toCharBuffer_Test {

    // not used by the method but required by the signature
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The conversion logic does not depend on any ConverterOptions, so we can use a simple mock.
        converter = Mockito.mock(Converter.class);
    }

    // Not required for coverage but demonstrates usage of MethodSource.
    static Stream<CharBuffer> validCharBuffers() {
        // CharBuffer.allocate creates a non‑direct mutable buffer; we flip it to prepare for reading.
        return Stream.of(CharBuffer.wrap("a".toCharArray()), CharBuffer.wrap("test".toCharArray()).asReadOnlyBuffer(), CharBuffer.allocate(2).put(new char[] { 'X', 'Y' }).flip());
    }

    @Test
    void shouldReturnReadOnlyBufferWithSameContentAndState() {
        // GIVEN a mutable CharBuffer with known state
        CharBuffer mutable = CharBuffer.wrap("hello".toCharArray());
        // point to the third character ('l')
        mutable.position(2);
        // limit at the end
        mutable.limit(5);
        // WHEN the conversion method is invoked
        CharBuffer result = CharBufferConversions.toCharBuffer(mutable, converter);
        // THEN the returned buffer is a read‑only view
        assertTrue(result.isReadOnly(), "Resulting CharBuffer must be read‑only");
        // AND it preserves the original position and limit
        assertEquals(mutable.position(), result.position(), "Resulting buffer should have the same position as the source");
        assertEquals(mutable.limit(), result.limit(), "Resulting buffer should have the same limit as the source");
        // AND the content (remaining characters) is identical
        CharBuffer expected = mutable.asReadOnlyBuffer();
        assertEquals(expected, result, "Content of the read‑only buffer must match the source");
        // AND attempts to modify the returned buffer throw ReadOnlyBufferException
        assertThrows(ReadOnlyBufferException.class, () -> result.put('X'));
    }

    @Test
    void shouldNotAlterOriginalBufferState() {
        // GIVEN a CharBuffer with a specific position/limit
        CharBuffer original = CharBuffer.wrap("world".toCharArray());
        original.position(1);
        // remaining characters "orl"
        original.limit(4);
        // Capture state before conversion
        int originalPos = original.position();
        int originalLim = original.limit();
        // WHEN converting
        CharBuffer readOnly = CharBufferConversions.toCharBuffer(original, converter);
        // THEN original buffer's state is unchanged
        assertEquals(originalPos, original.position(), "Original buffer position must remain unchanged after conversion");
        assertEquals(originalLim, original.limit(), "Original buffer limit must remain unchanged after conversion");
        // AND the read‑only buffer reflects the same remaining characters
        assertEquals(original.subSequence(originalPos, originalLim).toString(), readOnly.subSequence(readOnly.position(), readOnly.limit()).toString(), "Read‑only buffer must expose the same characters as the original");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenFromIsNull() {
        // GIVEN a null source
        Object from = null;
        // WHEN & THEN a NullPointerException is thrown because the cast succeeds (null)
        // but asReadOnlyBuffer() is invoked on a null reference.
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toCharBuffer(from, converter));
    }

    @Test
    void shouldThrowClassCastExceptionForNonCharBufferInput() {
        // GIVEN a non‑CharBuffer object
        Object from = "just a string";
        // WHEN & THEN a ClassCastException is expected
        assertThrows(ClassCastException.class, () -> CharBufferConversions.toCharBuffer(from, converter));
    }

    @Test
    void shouldPreservePositionAndLimitWhenSourceHasCustomState() {
        // GIVEN a CharBuffer with position 2 and limit 5 (content "cde")
        CharBuffer src = CharBuffer.wrap("abcdef".toCharArray());
        src.position(2);
        src.limit(5);
        // WHEN converting
        CharBuffer result = CharBufferConversions.toCharBuffer(src, converter);
        // THEN the result is read‑only and retains the same position/limit
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertEquals(2, result.position(), "Position must be preserved");
        assertEquals(5, result.limit(), "Limit must be preserved");
        assertEquals("cde", result.subSequence(result.position(), result.limit()).toString(), "Remaining characters must match expected slice");
        // AND the original buffer is unchanged
        assertEquals(2, src.position());
        assertEquals(5, src.limit());
    }

    @Test
    void shouldThrowReadOnlyBufferExceptionWhenModifyingReturnedBuffer() {
        // GIVEN a simple CharBuffer
        CharBuffer src = CharBuffer.wrap("xyz".toCharArray());
        // WHEN converting
        CharBuffer result = CharBufferConversions.toCharBuffer(src, converter);
        // THEN attempts to modify the read‑only buffer fail
        assertThrows(ReadOnlyBufferException.class, () -> result.put('a'));
    }

    @Test
    void shouldReturnReadOnlyViewEvenIfSourceIsAlreadyReadOnly() {
        // GIVEN an already read‑only CharBuffer
        CharBuffer src = CharBuffer.wrap("alreadyReadOnly".toCharArray()).asReadOnlyBuffer();
        // WHEN converting
        CharBuffer result = CharBufferConversions.toCharBuffer(src, converter);
        // THEN the result is still read‑only and contains the same data
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertEquals(src, result, "Result should be equal to the source read‑only buffer");
        assertEquals("alreadyReadOnly", result.toString());
        // AND the original buffer's state is untouched
        assertEquals(0, src.position());
        assertEquals(src.limit(), src.capacity());
    }

    @Test
    void shouldHandleDirectCharBufferCorrectly() {
        // GIVEN a direct CharBuffer filled with "ABCD"
        // Direct CharBuffers are obtained via a direct ByteBuffer view.
        ByteBuffer byteBuf = ByteBuffer.allocateDirect(4 * Character.BYTES);
        CharBuffer src = byteBuf.asCharBuffer();
        src.put(new char[] { 'A', 'B', 'C', 'D' });
        // position 0, limit 4
        src.flip();
        // WHEN converting
        CharBuffer result = CharBufferConversions.toCharBuffer(src, converter);
        // THEN the result is read‑only, direct, and contains the same characters
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertTrue(result.isDirect(), "Result should preserve direct nature");
        assertEquals("ABCD", result.toString());
        // AND original buffer state is unchanged
        assertEquals(0, src.position());
        assertEquals(4, src.limit());
    }

    @Test
    void shouldReturnEmptyReadOnlyBufferWhenPositionEqualsLimit() {
        // GIVEN a buffer where position == limit (empty remaining)
        CharBuffer src = CharBuffer.wrap("empty".toCharArray());
        src.position(5);
        src.limit(5);
        // WHEN converting
        CharBuffer result = CharBufferConversions.toCharBuffer(src, converter);
        // THEN result is read‑only, has same position/limit, and no remaining characters
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertEquals(5, result.position());
        assertEquals(5, result.limit());
        assertEquals(0, result.remaining(), "No remaining characters expected");
    }

    @Test
    void shouldConvertSlicedBufferToReadOnlyView() {
        // GIVEN a sliced buffer: original "sliceMe", position 2, limit 6, then slice()
        CharBuffer original = CharBuffer.wrap("sliceMe".toCharArray());
        original.position(2);
        original.limit(6);
        // content "iceM", position 0, limit 4
        CharBuffer sliced = original.slice();
        // WHEN converting the sliced buffer
        CharBuffer result = CharBufferConversions.toCharBuffer(sliced, converter);
        // THEN result is read‑only and contains "iceM"
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertEquals("iceM", result.toString());
        assertEquals(0, result.position());
        assertEquals(4, result.limit());
        // AND original slice remains unchanged
        assertEquals(0, sliced.position());
        assertEquals(4, sliced.limit());
    }

    @Test
    void shouldIgnoreConverterArgument() {
        // GIVEN a source CharBuffer
        CharBuffer src = CharBuffer.wrap("converterIgnored".toCharArray());
        // AND a Converter that throws if any method is invoked
        Converter malicious = Mockito.mock(Converter.class);
        // make any call throw AssertionError
        Mockito.when(malicious.convert(Mockito.any(), Mockito.any())).thenThrow(new AssertionError("Converter must not be invoked"));
        // WHEN converting
        CharBuffer result = CharBufferConversions.toCharBuffer(src, malicious);
        // THEN conversion succeeds and result is read‑only with correct content
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertEquals("converterIgnored", result.toString());
        // AND the malicious converter was never called
        Mockito.verifyNoInteractions(malicious);
    }

    @ParameterizedTest
    @MethodSource("validCharBuffers")
    void parameterized_shouldReturnReadOnlyViewForVariousBuffers(CharBuffer src) {
        // Capture original state
        int pos = src.position();
        int lim = src.limit();
        CharBuffer result = CharBufferConversions.toCharBuffer(src, converter);
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertEquals(pos, result.position(), "Position must be preserved");
        assertEquals(lim, result.limit(), "Limit must be preserved");
        assertEquals(src.subSequence(pos, lim).toString(), result.subSequence(result.position(), result.limit()).toString(), "Content must match source");
    }
}
