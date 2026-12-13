package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Tests for {@link Traverser#traverse(Object, Consumer, Set)}.
 */
public class Traverser_traverse_1_SDTest {

    @Test
    public void testTraverse() {
        // Arrange: create a simple root object and a skip‑set that contains the root's class.
        String root = "rootString";

        Set<Class<?>> classesToSkip = new HashSet<>();
        classesToSkip.add(String.class);               // we want the Traverser to skip the root object

        // Use a Mockito mock for the Consumer<NodeVisit> so we can verify interactions.
        @SuppressWarnings("unchecked")
        Consumer<Traverser.NodeVisit> visitor = (Consumer<Traverser.NodeVisit>) Mockito.mock(Consumer.class);

        // Act: invoke the traversal.
        Traverser.traverse(root, visitor, classesToSkip);

        // Assert: because the root object's class is in the skip set, the visitor should never be called.
        Mockito.verify(visitor, Mockito.never()).accept(Mockito.any());
    }
}
