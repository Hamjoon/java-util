package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Traverser_traverse_2_SBTest {

    /** Simple POJO used for the traversal test. */
    static class Sample {
        String s;
        Integer i;
        Sample(String s, Integer i) {
            this.s = s;
            this.i = i;
        }
    }

    @Test
    public void testTraverse() {
        // Arrange – create an object graph containing a String (to be skipped) and an Integer.
        Sample root = new Sample("skipMe", 123);

        // Create a mock Visitor.  The Traverser expects the visit method to return true to continue.
        Traverser.Visitor visitor = mock(Traverser.Visitor.class);
        // The Visitor interface in this project defines a two‑argument visit method:
        //   boolean visit(Object o, TraverserContext ctx)
        // (the TraverserContext type is not needed for the test, so we match it with any()).
        when(visitor.visit(any(), any())).thenReturn(true);

        // Act – invoke the static traverse method, telling it to skip String.class.
        Traverser.traverse(root, new Class[]{String.class}, visitor);

        // Assert – the visitor should have been called for the root object and the Integer value,
        // but never for the String value because String.class was in the skip list.
        verify(visitor, times(1)).visit(eq(root), any());
        verify(visitor, times(1)).visit(eq(123), any());
        verify(visitor, never()).visit(eq("skipMe"), any());

        // No other interactions should have occurred.
        verifyNoMoreInteractions(visitor);
    }
}
