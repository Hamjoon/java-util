package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser.NodeVisit;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;

import static org.junit.Assert.*;

public class Traverser_traverse_1_SDUTest {

    // Simple POJOs to build an object graph
    public static class C {
        String name = "cName";
    }

    public static class B {
        int x = 42;
        C c = new C();
    }

    public static class A {
        B b = new B();
        String s = "hello";
    }

    @Test
    public void testTraverse() {
        // Build the root object
        A root = new A();

        // Capture visited nodes and their field maps
        List<Object> visitedNodes = new ArrayList<>();
        List<Map<Field, Object>> visitedFields = new ArrayList<>();

        // Skip traversal into class C (its fields should not be visited)
        Set<Class<?>> classesToSkip = Collections.singleton(C.class);

        // Perform traversal
        Traverser.traverse(root, (Consumer<NodeVisit>) visit -> {
            visitedNodes.add(visit.getNode());
            visitedFields.add(visit.getFields());
        }, classesToSkip);

        // -----------------------------------------------------------------
        // Verify that the traversal visited exactly three distinct node objects:
        // A (root), B (field of A), and C (field of B).  The String field is a
        // leaf value and does not become a separate node.
        // -----------------------------------------------------------------
        assertEquals("Expected three visited nodes (A, B, C)", 3, visitedNodes.size());

        // Helper to find a node of a given class in the visited list
        Object nodeA = visitedNodes.stream().filter(o -> o instanceof A).findFirst().orElse(null);
        Object nodeB = visitedNodes.stream().filter(o -> o instanceof B).findFirst().orElse(null);
        Object nodeC = visitedNodes.stream().filter(o -> o instanceof C).findFirst().orElse(null);

        assertNotNull("Node of type A should be visited", nodeA);
        assertNotNull("Node of type B should be visited", nodeB);
        assertNotNull("Node of type C should be visited", nodeC);

        // -----------------------------------------------------------------
        // Verify fields for each visited node.
        // A should expose fields 'b' and 's'.
        // B should expose fields 'x' and 'c'.
        // C should expose no fields because its class was skipped.
        // -----------------------------------------------------------------
        Map<Field, Object> fieldsA = visitedFields.get(visitedNodes.indexOf(nodeA));
        Map<Field, Object> fieldsB = visitedFields.get(visitedNodes.indexOf(nodeB));
        Map<Field, Object> fieldsC = visitedFields.get(visitedNodes.indexOf(nodeC));

        // A's fields
        assertEquals("A should have 2 fields", 2, fieldsA.size());
        assertTrue("A should contain field 'b'",
                fieldsA.keySet().stream().anyMatch(f -> f.getName().equals("b")));
        assertTrue("A should contain field 's'",
                fieldsA.keySet().stream().anyMatch(f -> f.getName().equals("s")));

        // B's fields
        assertEquals("B should have 2 fields", 2, fieldsB.size());
        assertTrue("B should contain field 'x'",
                fieldsB.keySet().stream().anyMatch(f -> f.getName().equals("x")));
        assertTrue("B should contain field 'c'",
                fieldsB.keySet().stream().anyMatch(f -> f.getName().equals("c")));

        // C's fields – should be empty because C.class was in the skip set
        assertTrue("C's fields map should be empty when class is skipped", fieldsC.isEmpty());
    }
}
