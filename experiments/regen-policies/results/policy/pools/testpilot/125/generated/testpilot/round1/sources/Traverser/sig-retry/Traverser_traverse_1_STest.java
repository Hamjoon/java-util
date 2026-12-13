package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.NodeVisit;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Consumer;

/**
 * Tests for {@link Traverser#traverse(Object, Consumer, Set)}.
 */
public class Traverser_traverse_1_STest {

    /** Simple object graph used for the test. */
    static class A {
        B b;
        C c;
        List<C> list;
    }

    static class B {
        String ignored = "skip me";
    }

    static class C {
        int value;
        C(int v) { this.value = v; }
    }

    @Test
    public void testTraverse() {
        // Build a graph:
        // A -> B (to be skipped)
        // A -> C (value 1)
        // A -> list[ C(2), C(3) ]
        A root = new A();
        root.b = new B();
        root.c = new C(1);
        root.list = Arrays.asList(new C(2), new C(3));

        // Set of classes that Traverser should skip entirely.
        Set<Class<?>> classesToSkip = new HashSet<>();
        classesToSkip.add(B.class);   // B and everything inside it must be ignored

        // Capture visited objects.
        List<Object> visited = new ArrayList<>();

        // NodeVisit is a record in the current library version, so use the generated accessor.
        Consumer<NodeVisit> visitor = nv -> visited.add(nv.object());

        // Execute traversal.
        Traverser.traverse(root, visitor, classesToSkip);

        // Verify that the root and all C instances were visited, but B was not.
        // Expected visited objects: root (A), root.c (C1), list[0] (C2), list[1] (C3)
        assertEquals("Unexpected number of visited nodes", 4, visited.size());
        assertTrue("Root A not visited", visited.contains(root));
        assertTrue("C instance with value 1 not visited", visited.contains(root.c));
        assertTrue("C instance with value 2 not visited", visited.contains(root.list.get(0)));
        assertTrue("C instance with value 3 not visited", visited.contains(root.list.get(1)));
        assertFalse("B instance should have been skipped", visited.contains(root.b));
    }
}
