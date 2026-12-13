package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class FastReader_read_Test {

    /**
     * Instance under test – created per‑test in the “given” phase.
     */
    private FastReader fastReader;

    /**
     * Common constants used by several tests.
     */
    private static final int CUSTOM_BUFFER_SIZE = 16;

    private static final int CUSTOM_PUSHBACK_SIZE = 4;

    @BeforeEach
    void setupBeforeEach() {
        // Each test creates its own FastReader, so nothing is required here.
        fastReader = null;
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (fastReader != null) {
            fastReader.close();
        }
    }

    @Test
    void givenSingleCharacter_whenRead_thenReturnsThatCharacter() throws IOException {
        // given
        Reader src = new StringReader("x");
        fastReader = new FastReader(src);
        // when
        int result = fastReader.read();
        // then
        assertEquals('x', result, "read() should return the only character present");
    }

    @Test
    void givenMultipleCharacters_whenReadSequentially_thenReturnsInOrder() throws IOException {
        // given
        fastReader = new FastReader(new StringReader("abcde"));
        // when / then
        assertEquals('a', fastReader.read());
        assertEquals('b', fastReader.read());
        assertEquals('c', fastReader.read());
        assertEquals('d', fastReader.read());
        assertEquals('e', fastReader.read());
    }

    @Test
    void givenEmptySource_whenRead_thenReturnsMinusOne() throws IOException {
        // given
        fastReader = new FastReader(new StringReader(""));
        // when
        int result = fastReader.read();
        // then
        assertEquals(-1, result, "read() must signal end‑of‑stream with -1");
    }

    @Test
    void givenContent_thenReadBeyondEnd_returnsMinusOne() throws IOException {
        // given
        fastReader = new FastReader(new StringReader("z"));
        // when
        // should be 'z'
        int first = fastReader.read();
        // should be -1 (EOS)
        int second = fastReader.read();
        // then
        assertEquals('z', first);
        assertEquals(-1, second);
    }

    @Test
    void givenClosedReader_whenRead_thenThrowsIOException() throws IOException {
        // given
        fastReader = new FastReader(new StringReader("closed"));
        fastReader.close();
        // when / then
        assertThrows(IOException.class, () -> fastReader.read(), "Reading from a closed FastReader must throw IOException");
    }

    @Test
    void givenPushbackCharacter_whenRead_thenReturnsPushedBackCharFirst() throws IOException {
        // given
        fastReader = new FastReader(new StringReader("123"));
        // push back a character before any read
        fastReader.pushback('X');
        // when
        // should be the pushed‑back char
        int first = fastReader.read();
        // now the first real char from the source
        int second = fastReader.read();
        // then
        assertEquals('X', first, "The first read must return the push‑back character");
        assertEquals('1', second, "The second read must return the first character of the underlying source");
    }

    @Test
    void givenPushbackAfterSomeReads_whenRead_thenPushbackIsReturnedBeforeBuffer() throws IOException {
        // given
        fastReader = new FastReader(new StringReader("ABCD"));
        // consume 'A'
        assertEquals('A', fastReader.read());
        // consume 'B'
        assertEquals('B', fastReader.read());
        // push back a character – it should be returned before the next buffered char
        fastReader.pushback('Z');
        // when
        // should be 'Z'
        int firstAfterPush = fastReader.read();
        // should be 'C'
        int secondAfterPush = fastReader.read();
        // then
        assertEquals('Z', firstAfterPush, "Pushback character must be read before remaining buffer");
        assertEquals('C', secondAfterPush);
    }

    @Test
    void givenCustomBufferAndPushback_whenReadAcrossBufferBoundary_thenBehavesCorrectly() throws IOException {
        // given a string longer than the custom buffer size to force a refill
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CUSTOM_BUFFER_SIZE * 2; i++) {
            sb.append((char) ('a' + (i % 26)));
        }
        String data = sb.toString();
        fastReader = new FastReader(new StringReader(data), CUSTOM_BUFFER_SIZE, CUSTOM_PUSHBACK_SIZE);
        // consume the entire first buffer
        for (int i = 0; i < CUSTOM_BUFFER_SIZE; i++) {
            assertEquals(data.charAt(i), fastReader.read(), "Character at position " + i + " should match source");
        }
        // push back a character right after the first buffer has been exhausted
        fastReader.pushback('Z');
        // the next read must return the pushed‑back char, not the first char of the second buffer
        int pushed = fastReader.read();
        assertEquals('Z', pushed, "Pushback must be honoured even across buffer refills");
        // subsequent reads continue with the second buffer
        for (int i = CUSTOM_BUFFER_SIZE; i < data.length(); i++) {
            assertEquals(data.charAt(i), fastReader.read(), "After pushback, character at position " + i + " should match source");
        }
        // finally, end of stream
        assertEquals(-1, fastReader.read(), "After all data consumed, read() must return -1");
    }

    /**
     * 1. Closed stream handling – same scenario as existing test but
     *  verifies the exception message.
     */
    @Test
    void givenClosedStream_whenRead_thenThrowsIOExceptionWithMessage() throws IOException {
        fastReader = new FastReader(new StringReader("any"));
        fastReader.close();
        IOException ex = assertThrows(IOException.class, () -> fastReader.read(), "Reading after close must throw IOException");
        assertEquals("FastReader stream is closed.", ex.getMessage(), "Exception message must match contract");
    }

    /**
     * 2. Normal reading without push‑back – three sequential reads
     *  followed by EOF.
     */
    @Test
    void givenNormalReadingWithoutPushback_thenSequenceMatchesSource() throws IOException {
        fastReader = new FastReader(new StringReader("abc"));
        assertEquals('a', fastReader.read(), "First character should be 'a'");
        assertEquals('b', fastReader.read(), "Second character should be 'b'");
        assertEquals('c', fastReader.read(), "Third character should be 'c'");
        assertEquals(-1, fastReader.read(), "Fourth read should signal EOF with -1");
    }

    /**
     * 3. Reading with a populated push‑back buffer (LIFO order).
     */
    @Test
    void givenPushbackBuffer_whenRead_thenLifoOrderIsObserved() throws IOException {
        fastReader = new FastReader(new StringReader("xyz"), CUSTOM_BUFFER_SIZE, 2);
        // first push
        fastReader.pushback('A');
        // second push – should be read first
        fastReader.pushback('B');
        assertEquals('B', fastReader.read(), "First read must return last pushed char ('B')");
        assertEquals('A', fastReader.read(), "Second read must return earlier pushed char ('A')");
        assertEquals('x', fastReader.read(), "Third read resumes normal source reading");
    }

    /**
     * 4. Push‑back buffer exhausted then EOF.
     */
    @Test
    void givenPushbackExhaustedAndEmptySource_thenReadReturnsEof() throws IOException {
        fastReader = new FastReader(new StringReader(""), CUSTOM_BUFFER_SIZE, 1);
        fastReader.pushback('p');
        assertEquals('p', fastReader.read(), "First read returns the pushed‑back character");
        assertEquals(-1, fastReader.read(), "Second read should return EOF because source is empty");
    }

    /**
     * 5. Multiple push‑backs exceeding buffer size – expect overflow exception.
     */
    @Test
    void givenPushbackOverflow_whenPushbackExceedsCapacity_thenThrowsIOException() throws IOException {
        fastReader = new FastReader(new StringReader("data"), CUSTOM_BUFFER_SIZE, 2);
        fastReader.pushback('a');
        fastReader.pushback('b');
        IOException ex = assertThrows(IOException.class, () -> fastReader.pushback('c'), "Third pushback should overflow the buffer");
        assertTrue(ex.getMessage().contains("Pushback buffer overflow"), "Exception message should indicate pushback overflow");
    }

    /**
     * 6. Zero‑length push‑back buffer – pushback should fail, normal read works.
     */
    @Test
    void givenZeroLengthPushbackBuffer_whenPushback_thenThrowsAndReadContinues() throws IOException {
        // buffer size 0 means no space for push‑back characters
        fastReader = new FastReader(new StringReader("x"), CUSTOM_BUFFER_SIZE, 0);
        IOException ex = assertThrows(IOException.class, () -> fastReader.pushback('x'), "Pushback on zero‑length buffer must fail");
        assertTrue(ex.getMessage().contains("Pushback buffer overflow"), "Exception message should indicate overflow");
        // after the failed pushback, reading should behave normally
        assertEquals('x', fastReader.read(), "Read must return the underlying character");
    }

    /**
     * 7. Underlying reader throws IOException during fill – propagate exception.
     */
//     @Test
//     void givenUnderlyingReaderThrowsDuringFill_whenRead_thenPropagatesIOException() throws IOException {
//         // Mock a Reader that throws on any bulk read
//         Reader mockReader = mock(Reader.class);
//         when(mockReader.read(any(char[].class), anyInt(), anyInt())).thenThrow(new IOException("Simulated read error"));
//         // FastReader will invoke fill() which calls the mocked read()
//         fastReader = new FastReader(mockReader, CUSTOM_BUFFER_SIZE, CUSTOM_PUSHBACK_SIZE);
//         IOException ex = assertThrows(IOException.class, () -> fastReader.read(), "read() must propagate IOException from underlying reader");
//         assertEquals("Simulated read error", ex.getMessage(), "Exception message must be the one thrown by the underlying reader");
//     }

    /**
     * 8. Read after explicit close – already covered but we also verify message.
     */
    @Test
    void givenExplicitClose_whenRead_thenThrowsClosedStreamException() throws IOException {
        fastReader = new FastReader(new StringReader("anything"));
        fastReader.close();
        IOException ex = assertThrows(IOException.class, () -> fastReader.read(), "Reading after explicit close must throw IOException");
        assertEquals("FastReader stream is closed.", ex.getMessage(), "Exception message must match the contract");
    }
}