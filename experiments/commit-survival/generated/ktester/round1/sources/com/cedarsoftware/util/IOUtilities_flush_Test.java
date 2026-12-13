import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.Flushable;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_flush_Test {

    // injected by Mockito
    @Mock
    Flushable mockFlushable;

    class SideEffectFlushable implements Flushable {

        boolean flushed = false;

        @Override
        public void flush() {
            flushed = true;
            throw new IllegalArgumentException("boom");
        }
    }

    class SideEffectIOExceptionFlushable implements Flushable {

        boolean flushed = false;

        @Override
        public void flush() throws IOException {
            flushed = true;
            throw new IOException("io");
        }
    }

    // Helper classes used by some tests
//     class SideEffectFlushable implements Flushable {

        boolean flushed = false;

        @Override
        public void flush() {
            flushed = true;
            throw new IllegalArgumentException("boom");
        }
    }

//     class SideEffectIOExceptionFlushable implements Flushable {

        boolean flushed = false;

        @Override
        public void flush() throws IOException {
            flushed = true;
            throw new IOException("io");
        }
    }

//     class SideEffectFlushable implements Flushable {

        boolean flushed = false;

        @Override
        public void flush() {
            flushed = true;
            throw new IllegalArgumentException("boom");
        }
    }

//     class SideEffectIOExceptionFlushable implements Flushable {

        boolean flushed = false;

        @Override
        public void flush() throws IOException {
            flushed = true;
            throw new IOException("io");
        }
    }

//     @Test
//     void flush_NullArgument_DoesNotThrow() {
//         assertDoesNotThrow(() -> IOUtilities.flush(null));
//     }

//     @Test
//     void flush_FlushableSucceeds_FlushInvokedOnce() {
//         // Act
//         IOUtilities.flush(mockFlushable);
//         // Assert
//         verify(mockFlushable, times(1)).flush();
//     }

//     @Test
//     void flush_FlushableThrowsIOException_ExceptionIsIgnored() throws IOException {
//         // Arrange
//         doThrow(new IOException("simulated IO error")).when(mockFlushable).flush();
//         // Act & Assert – the method should swallow the exception
//         assertDoesNotThrow(() -> IOUtilities.flush(mockFlushable));
//         // Verify that flush was still called despite the exception
//         verify(mockFlushable, times(1)).flush();
//     }

//     @Test
//     void flush_UncheckedException_IsPropagated() throws IOException {
//         // Arrange – mock throws an unchecked exception
//         doThrow(new IllegalStateException("boom")).when(mockFlushable).flush();
//         // Act & Assert – the unchecked exception must propagate
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> IOUtilities.flush(mockFlushable));
//         assertEquals("boom", ex.getMessage());
//         // Verify that flush was invoked exactly once
//         verify(mockFlushable, times(1)).flush();
//     }

//     @Test
//     void flush_UncheckedException_WithSideEffect_PropagatesAndSideEffectOccurs() {
//         // Arrange – a Flushable that sets a flag before throwing
//         class SideEffectFlushable implements Flushable {
// 
//             boolean flushed = false;
// 
//             @Override
//             public void flush() {
//                 flushed = true;
//                 throw new IllegalArgumentException("boom");
//             }
//         }
//         SideEffectFlushable flushable = new SideEffectFlushable();
//         // Act & Assert – the IllegalArgumentException should bubble up
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> IOUtilities.flush(flushable));
//         assertEquals("boom", ex.getMessage());
//         // The side‑effect must have been performed before the exception
//         assertTrue(flushable.flushed, "Flush should have been executed before exception");
//     }

//     @Test
//     void flush_RealBufferedOutputStream_FlushInvokedOnce_NoException() {
//         // Arrange – a concrete Flushable from the JDK
//         BufferedOutputStream bos = new BufferedOutputStream(new ByteArrayOutputStream());
//         // Act & Assert – method should complete without throwing
//         assertDoesNotThrow(() -> IOUtilities.flush(bos));
//         // No easy way to verify internal call count, but the absence of exception is sufficient
//     }

//     @Test
//     void flush_SubclassOfIOException_IsSwallowed() throws IOException {
//         // Arrange – mock throws EOFException (subclass of IOException)
//         doThrow(new EOFException("eof")).when(mockFlushable).flush();
//         // Act & Assert – EOFException must be swallowed
//         assertDoesNotThrow(() -> IOUtilities.flush(mockFlushable));
//         verify(mockFlushable, times(1)).flush();
//     }

//     @Test
//     void flush_Error_IsPropagated() throws IOException {
//         // Arrange – mock throws an AssertionError (subclass of Error)
//         doThrow(new AssertionError("boom")).when(mockFlushable).flush();
//         // Act & Assert – the Error must propagate
//         AssertionError err = assertThrows(AssertionError.class, () -> IOUtilities.flush(mockFlushable));
//         assertEquals("boom", err.getMessage());
//         verify(mockFlushable, times(1)).flush();
//     }

//     @Test
//     void flush_IOExceptionWithSideEffect_IsSwallowedAndSideEffectOccurs() {
//         // Arrange – a Flushable that records a side‑effect before throwing IOException
//         class SideEffectIOExceptionFlushable implements Flushable {
// 
//             boolean flushed = false;
// 
//             @Override
//             public void flush() throws IOException {
//                 flushed = true;
//                 throw new IOException("io");
//             }
//         }
//         SideEffectIOExceptionFlushable flushable = new SideEffectIOExceptionFlushable();
//         // Act – method should swallow the IOException
//         assertDoesNotThrow(() -> IOUtilities.flush(flushable));
//         // Assert – side‑effect flag must be true
//         assertTrue(flushable.flushed, "Flush should have been executed before swallowing IOException");
//     }
}