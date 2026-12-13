package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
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
        when(visitor.visit(any())).thenReturn(true);

        // Act – invoke the static traverse method, telling it to skip String.class.
        Traverser.traverse(root, new Class[]{String.class}, visitor);

        // Assert – the visitor should have been called for the root object and the Integer value,
        // but never for the String value because String.class was in the skip list.
        verify(visitor, times(1)).visit(root);
        verify(visitor, times(1)).visit(123);
        verify(visitor, never()).visit("skipMe");

        // No other interactions should have occurred.
        verifyNoMoreInteractions(visitor);
    }
}
