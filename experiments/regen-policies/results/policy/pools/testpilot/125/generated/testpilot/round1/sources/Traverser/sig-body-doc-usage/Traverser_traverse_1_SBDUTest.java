package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.function.Consumer;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * Tests for {@link Traverser#traverse(Object, Consumer, Set)}.
 */
public class Traverser_traverse_1_SBDUTest {

    @Test
    public void testTraverse() {
        // ----- arrange -------------------------------------------------------
        // Simple object graph: A -> B -> String (which we will skip)
        class B {
            String s = "skipMe";
        }
        class A {
            B b = new B();
            int i = 7;
        }
        A root = new A();

        // Mock consumer to capture the NodeVisit objects
        @SuppressWarnings("unchecked")
        Consumer<Traverser.NodeVisit> visitor = Mockito.mock(Consumer.class);

        // Skip traversal of String instances
        Set<Class<?>> skip = new HashSet<>();
        skip.add(String.class);

        // ----- act -----------------------------------------------------------
        Traverser.traverse(root, visitor, skip);

        // ----- assert --------------------------------------------------------
        // Capture all NodeVisit arguments passed to the consumer
        ArgumentCaptor<Traverser.NodeVisit> captor = ArgumentCaptor.forClass(Traverser.NodeVisit.class);
        // At least the root (A) and the nested B should have been visited
        Mockito.verify(visitor, Mockito.atLeast(2)).accept(captor.capture());

        // Verify that we visited an A instance
        boolean visitedA = captor.getAllValues().stream()
                .anyMatch(v -> v.getNode() != null && v.getNode().getClass() == A.class);
        assertTrue("Root object of type A should be visited", visitedA);

        // Verify that we visited a B instance
        boolean visitedB = captor.getAllValues().stream()
                .anyMatch(v -> v.getNode() != null && v.getNode().getClass() == B.class);
        assertTrue("Nested object of type B should be visited", visitedB);

        // Verify that no String instance was visited because it was in the skip set
        boolean visitedString = captor.getAllValues().stream()
                .anyMatch(v -> v.getNode() instanceof String);
        assertFalse("String instances should be skipped", visitedString);
    }
}
