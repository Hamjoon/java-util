import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.StringWriter;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import javax.xml.stream.XMLOutputFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IOUtilities_close_3_Test {

    // injected by MockitoExtension
    @Mock
    XMLStreamWriter mockWriter;

    /**
     * Custom checked exception extending XMLStreamException for testing.
     */
    static class MyXMLStreamException extends XMLStreamException {

        MyXMLStreamException(String msg) {
            super(msg);
        }
    }

    /**
     * Custom unchecked exception for testing propagation.
     */
    static class CustomRuntimeException extends RuntimeException {

        CustomRuntimeException(String msg) {
            super(msg);
        }
    }

//     @Test
//     void close_NullWriter_DoesNothing() {
//         // given: a null writer
//         XMLStreamWriter writer = null;
//         // when / then: method should not throw any exception
//         assertDoesNotThrow(() -> IOUtilities.close(writer));
//     }

//     @Test
//     void close_ValidWriter_ClosesWriter() throws XMLStreamException {
//         // when
//         IOUtilities.close(mockWriter);
//         // then: close() must have been invoked exactly once
//         verify(mockWriter, times(1)).close();
//     }

//     @Test
//     void close_WriterThrowsXMLStreamException_ExceptionIsSwallowed() throws XMLStreamException {
//         // given: a writer that throws XMLStreamException on close()
//         doThrow(new XMLStreamException("simulated")).when(mockWriter).close();
//         // when / then: the utility method must swallow the exception and not rethrow
//         assertDoesNotThrow(() -> IOUtilities.close(mockWriter));
//         // and: close() was still called once
//         verify(mockWriter, times(1)).close();
//     }

//     @Test
//     void close_WriterThrowsUncheckedRuntimeException_Propagates() throws XMLStreamException {
//         // given: a writer that throws an unchecked IllegalStateException
//         doThrow(new IllegalStateException("illegal state")).when(mockWriter).close();
//         // when / then: the exception should propagate out of the utility method
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> IOUtilities.close(mockWriter));
//         assertEquals("illegal state", ex.getMessage());
//         // and: close() was invoked exactly once before propagation
//         verify(mockWriter, times(1)).close();
//     }

//     @Test
//     void close_WriterThrowsSubclassOfXMLStreamException_IsSwallowed() throws XMLStreamException {
//         // given: a custom subclass of XMLStreamException
//         doThrow(new MyXMLStreamException("subclass")).when(mockWriter).close();
//         // when / then: the subclass is caught by the catch block and swallowed
//         assertDoesNotThrow(() -> IOUtilities.close(mockWriter));
//         // and: close() was called once
//         verify(mockWriter, times(1)).close();
//     }

//     @Test
//     void close_WriterThrowsIllegalArgumentException_Propagates() throws XMLStreamException {
//         // given: a writer that throws an unchecked IllegalArgumentException
//         doThrow(new IllegalArgumentException("bad argument")).when(mockWriter).close();
//         // when / then: the exception must propagate
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> IOUtilities.close(mockWriter));
//         assertEquals("bad argument", ex.getMessage());
//         verify(mockWriter, times(1)).close();
//     }

//     @Test
//     void close_WriterThrowsAssertionError_Propagates() throws XMLStreamException {
//         // given: a writer that throws an AssertionError
//         doThrow(new AssertionError("assertion failed")).when(mockWriter).close();
//         // when / then: the error propagates unchanged
//         AssertionError err = assertThrows(AssertionError.class, () -> IOUtilities.close(mockWriter));
//         assertEquals("assertion failed", err.getMessage());
//         verify(mockWriter, times(1)).close();
//     }

//     @Test
//     void close_WriterThrowsCustomRuntimeException_Propagates() throws XMLStreamException {
//         // given: a user‑defined RuntimeException subclass
//         doThrow(new CustomRuntimeException("custom")).when(mockWriter).close();
//         // when / then: the custom unchecked exception propagates
//         CustomRuntimeException ex = assertThrows(CustomRuntimeException.class, () -> IOUtilities.close(mockWriter));
//         assertEquals("custom", ex.getMessage());
//         verify(mockWriter, times(1)).close();
//     }

//     @Test
//     void close_SpyWriter_InvokesCloseExactlyOnce() throws Exception {
//         // given: a real XMLStreamWriter instance wrapped in a Mockito spy.
//         // Using a simple StringWriter as the underlying destination.
//         XMLStreamWriter realWriter = XMLOutputFactory.newInstance().createXMLStreamWriter(new StringWriter());
//         XMLStreamWriter spyWriter = spy(realWriter);
//         // when
//         IOUtilities.close(spyWriter);
//         // then: close() must be called exactly once on the spy.
//         verify(spyWriter, times(1)).close();
//     }
}