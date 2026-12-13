package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.NodeVisit;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Consumer;

/**
 * Tests for {@link Traverser#traverse(Object, Consumer, Set)}.
 */
public class Traverser_traverse_1_SUTest {

    /** Simple POJO used for traversal testing. */
    public static class A {
        public int id;
        public String name;
        public B child;
        public List<String> tags;

        public A(int id, String name, B child, List<String> tags) {
            this.id = id;
            this.name = name;
            this.child = child;
            this.tags = tags;
        }
    }

    /** Nested POJO used for traversal testing. */
    public static class B {
        public String description;

        public B(String description) {
            this.description = description;
        }
    }

    @Test
    public void testTraverse() {
        // Build an object graph:
        // A -> B (child) and List<String> (tags)
        B b = new B("inner bean");
        List<String> tags = Arrays.asList("alpha", "beta");
        A root = new A(42, "rootObject", b, tags);

        // Capture all NodeVisit instances produced by Traverser
        List<NodeVisit> visited = new ArrayList<>();

        // Skip traversing into java.lang.String objects – we still want the String fields themselves,
        // but we do not want Traverser to walk the internal fields of a String (which are none, but this
        // also serves as a sanity‑check that the skip‑set is honoured).
        Set<Class<?>> skip = Collections.singleton(String.class);

        // Perform traversal
        Traverser.traverse(root, (Consumer<NodeVisit>) visited::add, skip);

        // -----------------------------------------------------------------
        // Assertions
        // -----------------------------------------------------------------
        // 1. At least three distinct nodes must have been visited: the root A,
        //    the child B, and the List instance.
        assertTrue("Expected at least three visited nodes", visited.size() >= 3);

        // 2. Verify that a node of type A was visited and its fields are correct.
        Optional<NodeVisit> aVisitOpt = visited.stream()
                .filter(v -> v.getNode() instanceof A)
                .findFirst();
        assertTrue("Root A node should be visited", aVisitOpt.isPresent());
        NodeVisit aVisit = aVisitOpt.get();
        Map<java.lang.reflect.Field, Object> aFields = aVisit.getFields();
        // Expect four fields: id, name, child, tags
        assertEquals("A should have 4 fields", 4, aFields.size());
        // Verify each field is present and holds the expected value
        aFields.forEach((field, value) -> {
            switch (field.getName()) {
                case "id":
                    assertEquals(42, value);
                    break;
                case "name":
                    assertEquals("rootObject", value);
                    break;
                case "child":
                    assertSame(b, value);
                    break;
                case "tags":
                    assertSame(tags, value);
                    break;
                default:
                    fail("Unexpected field on A: " + field.getName());
            }
        });

        // 3. Verify that a node of type B was visited and its single field is correct.
        Optional<NodeVisit> bVisitOpt = visited.stream()
                .filter(v -> v.getNode() instanceof B)
                .findFirst();
        assertTrue("Child B node should be visited", bVisitOpt.isPresent());
        NodeVisit bVisit = bVisitOpt.get();
        Map<java.lang.reflect.Field, Object> bFields = bVisit.getFields();
        assertEquals("B should have 1 field", 1, bFields.size());
        java.lang.reflect.Field bField = bFields.keySet().iterator().next();
        assertEquals("description", bField.getName());
        assertEquals("inner bean", bFields.get(bField));

        // 4. Verify that the List instance was visited. The concrete class is
        //    java.util.Arrays$ArrayList (the list returned by Arrays.asList).
        Optional<NodeVisit> listVisitOpt = visited.stream()
                .filter(v -> v.getNode() instanceof List)
                .findFirst();
        assertTrue("List node should be visited", listVisitOpt.isPresent());
        NodeVisit listVisit = listVisitOpt.get();
        // The list itself has no user‑declared fields, but Traverser may expose internal
        // fields (e.g., the backing array). We only assert that the node is the same instance.
        assertSame("Visited list should be the same instance as tags", tags, listVisit.getNode());

        // 5. Ensure that no String instances were traversed as separate nodes.
        boolean anyStringNode = visited.stream()
                .anyMatch(v -> v.getNode() instanceof String);
        assertFalse("String instances should be skipped", anyStringNode);
    }
}
