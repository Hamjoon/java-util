package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.NodeVisit;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Consumer;
import java.lang.reflect.Field;

/**
 * Tests for {@link Traverser#traverse(Object, Consumer, Set)}.
 */
public class Traverser_traverse_1_SBTest {

    /** Simple object graph used for the traversal test. */
    public static class A {
        public B b;
    }

    public static class B {
        public String s;
    }

    @Test
    public void testTraverse() {
        // -----------------------------------------------------------------
        // 1. Verify that a null visitor results in IllegalArgumentException.
        // -----------------------------------------------------------------
        A root = new A();
        root.b = new B();
        root.b.s = "skip me";

        Set<Class<?>> skipSet = Collections.singleton(String.class);

        try {
            Traverser.traverse(root, null, skipSet);
            fail("Expected IllegalArgumentException when visitor is null");
        } catch (IllegalArgumentException e) {
            assertEquals("visitor cannot be null", e.getMessage());
        }

        // -----------------------------------------------------------------
        // 2. Verify normal traversal and class‑skipping behaviour.
        // -----------------------------------------------------------------
        List<NodeVisit> visited = new ArrayList<>();

        Consumer<NodeVisit> visitor = visited::add;   // collect each NodeVisit

        // Perform traversal – String class should be skipped.
        Traverser.traverse(root, visitor, skipSet);

        // We expect exactly two visits: the A instance and the B instance.
        assertEquals("Unexpected number of visited nodes", 2, visited.size());

        // Helper to extract the underlying object from a NodeVisit via reflection
        // (NodeVisit is a package‑private class in the library, so we avoid a direct call).
        List<Object> visitedObjects = new ArrayList<>();
        for (NodeVisit nv : visited) {
            try {
                // NodeVisit does not expose a public getter; retrieve the private field named "object".
                Field objectField = nv.getClass().getDeclaredField("object");
                objectField.setAccessible(true);
                Object obj = objectField.get(nv);
                visitedObjects.add(obj);
            } catch (Exception ex) {
                fail("Unable to retrieve visited object via reflection: " + ex);
            }
        }

        // Verify that the visited objects are of the expected types.
        assertTrue("A instance not visited", visitedObjects.stream().anyMatch(o -> o instanceof A));
        assertTrue("B instance not visited", visitedObjects.stream().anyMatch(o -> o instanceof B));

        // Ensure that the String value was indeed skipped.
        assertFalse("String instance should have been skipped",
                visitedObjects.stream().anyMatch(o -> o instanceof String));
    }
}
