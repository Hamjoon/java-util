package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Writer;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FastWriter_close_5_SBUTest {

    @Test
    public void testClose() throws Exception {
        // ------------------------------------------------------------
        // Arrange – a FastWriter that wraps a mocked Writer
        // ------------------------------------------------------------
        Writer mockOut = Mockito.mock(Writer.class);
        FastWriter fw = new FastWriter(mockOut);               // assume this ctor exists
        FastWriter spy = Mockito.spy(fw);                     // spy to verify close() behavior

        // Access the private fields that the close() method manipulates
        Field outField = FastWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        Field cbField = FastWriter.class.getDeclaredField("cb");
        cbField.setAccessible(true);

        // Ensure the fields start in the expected state
        assertSame("out should be the mocked Writer before close()", mockOut, outField.get(spy));
        // cb may be null by default – we set a dummy value to verify it is cleared
        Object dummyCb = new Object();
        cbField.set(spy, dummyCb);
        assertSame("cb should be set before close()", dummyCb, cbField.get(spy));

        // ------------------------------------------------------------
        // Act – first close()
        // ------------------------------------------------------------
        spy.close();

        // ------------------------------------------------------------
        // Assert – first close() performed the expected actions
        // ------------------------------------------------------------
        // the underlying Writer must have been closed
        Mockito.verify(mockOut, Mockito.times(1)).close();
        // the fields must have been nulled out
        assertNull("out must be null after close()", outField.get(spy));
        assertNull("cb must be null after close()", cbField.get(spy));

        // ------------------------------------------------------------
        // Act – second close() (out is already null)
        // ------------------------------------------------------------
        spy.close();

        // ------------------------------------------------------------
        // Assert – second close() does nothing extra
        // ------------------------------------------------------------
        // No additional Writer.close() calls
        Mockito.verify(mockOut, Mockito.times(1)).close();   // still only one call
    }
}
