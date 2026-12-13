package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import java.io.IOException;
import java.io.Reader;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class FastReader_close_5_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock Reader that FastReader will wrap
        Reader mockReader = mock(Reader.class);
        // FastReader has a constructor that accepts a Reader (or a subclass thereof)
        FastReader fastReader = new FastReader(mockReader);

        // Act: close the FastReader
        fastReader.close();

        // Assert: the underlying Reader's close method was invoked exactly once
        verify(mockReader, times(1)).close();

        // Also verify that calling close again does not throw and does not invoke close again
        fastReader.close();
        verify(mockReader, times(1)).close(); // still only one invocation
    }
}
