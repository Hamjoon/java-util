import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FastWriter_flush_Test {

//     private FastWriter fastWriter;

    @Mock
    private Writer mockWriter;

    /* --------------------------------------------------------------------- */
//     class LocalIOExceptionFastWriter extends FastWriter {

        LocalIOExceptionFastWriter(Writer out) {
            super(out);
        }

        public void flushBuffer() throws IOException {
            throw new IOException("buffer failure");
        }
    }

//     class LocalRecordingFastWriter extends FastWriter {

        boolean bufferFlushed = false;

        LocalRecordingFastWriter(Writer out) {
            super(out);
        }

        public void flushBuffer() throws IOException {
            // simulate successful buffer flush
            bufferFlushed = true;
        }
    }

//     class LocalRuntimeExceptionFastWriter extends FastWriter {

        LocalRuntimeExceptionFastWriter(Writer out) {
            super(out);
        }

        public void flushBuffer() {
            throw new IllegalStateException("illegal state in buffer");
        }
    }

    /**
     * Subclass that forces {@code flushBuffer()} to throw an {@link IOException}.
     */
//     class IOExceptionFastWriter extends FastWriter {

        IOExceptionFastWriter(Writer out) {
            super(out);
        }

        // Not overriding – {@code FastWriter.flushBuffer()} is private in the
        // production code, so we simply provide a new method that will be
        // called by the test via reflection or by the subclass's own {@code flush()}.
        public void flushBuffer() throws IOException {
            throw new IOException("buffer failure");
        }
    }

    /**
     * Subclass that records whether {@code flushBuffer()} was executed.
     */
//     class RecordingFastWriter extends FastWriter {

        boolean bufferFlushed = false;

        RecordingFastWriter(Writer out) {
            super(out);
        }

        public void flushBuffer() throws IOException {
            // simulate successful buffer flush
            bufferFlushed = true;
        }
    }

    /**
     * Subclass that forces {@code flushBuffer()} to throw a runtime exception.
     */
//     class RuntimeExceptionFastWriter extends FastWriter {

        RuntimeExceptionFastWriter(Writer out) {
            super(out);
        }

        public void flushBuffer() {
            throw new IllegalStateException("illegal state in buffer");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the FastWriter with a mocked underlying Writer
//         fastWriter = new FastWriter(mockWriter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated
        reset(mockWriter);
    }

    @Test
    @DisplayName("flush() should delegate to the underlying Writer's flush")
    void flushInvokesUnderlyingWriterFlush() throws IOException {
        // When
        fastWriter.flush();
        // Then
        verify(mockWriter, times(1)).flush();
    }

    @Test
    @DisplayName("flush() should propagate IOException thrown by the underlying Writer")
    void flushPropagatesIOException() throws IOException {
        // Given
        doThrow(new IOException("boom")).when(mockWriter).flush();
        // When / Then
        IOException thrown = assertThrows(IOException.class, () -> fastWriter.flush());
        assertEquals("boom", thrown.getMessage());
        verify(mockWriter, times(1)).flush();
    }

//     @Test
//     @DisplayName("Successful flush – flushBuffer() then out.flush() are each called exactly once and in order")
//     void successfulFlushCallsFlushBufferThenWriterFlush() throws Exception {
//         // Use a spy of a subclass that makes flushBuffer() visible.
//         FastWriter spyWriter = spy(new RecordingFastWriter(mockWriter));
//         // When
//         spyWriter.flush();
//         // Then – verify order: first flushBuffer, then the underlying writer's flush()
//         InOrder inOrder = inOrder(spyWriter, mockWriter);
//         inOrder.verify(spyWriter, times(1)).flushBuffer();
//         inOrder.verify(mockWriter, times(1)).flush();
//     }

//     @Test
//     @DisplayName("flushBuffer throws IOException – exception propagates and out.flush() is never invoked")
//     void flushBufferThrowsIOException() throws Exception {
//         FastWriter writer = new LocalIOExceptionFastWriter(mockWriter);
//         // When / Then
//         IOException ex = assertThrows(IOException.class, writer::flush);
//         assertEquals("buffer failure", ex.getMessage());
//         // Verify that the underlying writer's flush() was never called
//         verify(mockWriter, never()).flush();
//     }

//     @Test
//     @DisplayName("Underlying writer.flush() throws IOException – flushBuffer succeeds first")
//     void underlyingWriterFlushThrowsIOException() throws Exception {
//         doThrow(new IOException("writer failure")).when(mockWriter).flush();
//         LocalRecordingFastWriter writer = new LocalRecordingFastWriter(mockWriter);
//         // When / Then
//         IOException ex = assertThrows(IOException.class, writer::flush);
//         assertEquals("writer failure", ex.getMessage());
//         // Ensure flushBuffer() was called before the exception propagated
//         assertTrue(writer.bufferFlushed, "flushBuffer() should have been executed");
//         verify(mockWriter, times(1)).flush();
//     }

//     @Test
//     @DisplayName("Underlying writer is null – NullPointerException is thrown")
//     void underlyingWriterIsNull() throws Exception {
//         // Create a FastWriter with a non‑null writer, then replace the private field with null
//         FastWriter writer = new FastWriter(mockWriter);
//         // Use reflection to set the private 'out' field to null
//         Field outField = FastWriter.class.getDeclaredField("out");
//         outField.setAccessible(true);
//         outField.set(writer, null);
//         // When / Then
//         assertThrows(NullPointerException.class, writer::flush);
//     }

//     @Test
//     @DisplayName("flushBuffer throws RuntimeException – exception propagates and out.flush() is never invoked")
//     void flushBufferThrowsRuntimeException() throws Exception {
//         FastWriter writer = new LocalRuntimeExceptionFastWriter(mockWriter);
//         // When / Then
//         IllegalStateException ex = assertThrows(IllegalStateException.class, writer::flush);
//         assertEquals("illegal state in buffer", ex.getMessage());
//         // Verify that the underlying writer's flush() was never called
//         verify(mockWriter, never()).flush();
//     }
}