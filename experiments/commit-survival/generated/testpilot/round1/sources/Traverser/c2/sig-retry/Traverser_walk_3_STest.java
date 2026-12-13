package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link Traverser#walk(Object, Class[], Traverser.Visitor)}.
 */
public class Traverser_walk_3_STest {

    /** Simple holder class used for the object graph. */
    public static class A {
        public B b;
    }

    /** Simple holder class that will be skipped during traversal. */
    public static class B {
        public String s;
    }

    @Test
    public void testWalk() {
        // Build a tiny object graph: A -> B -> "hello"
        A a = new A();
        a.b = new B();
        a.b.s = "hello";

        // Collect every object the Visitor sees.
        final List<Object> visited = new ArrayList<>();

        // Create a Visitor implementation that records each visited object.
        Traverser.Visitor visitor = new Traverser.Visitor() {
            @Override
            public boolean process(Object o) {
                visited.add(o);
                // continue walking the graph
                return true;
            }
        };

        // Traverser is instantiated because walk(...) is an instance method.
        Traverser traverser = new Traverser();

        // Instruct Traverser to skip any instance of B (and its fields)
        traverser.walk(a, new Class<?>[]{B.class}, visitor);

        // The root object (instance of A) must have been visited.
        assertTrue("Root object A should be visited", visited.contains(a));

        // The B instance must NOT be visited because its class was in the skip list.
        assertFalse("Instance of B should be skipped", visited.contains(a.b));

        // The String value inside B is a leaf node; because B itself is skipped,
        // its fields are not traversed, so the string should also be absent.
        assertFalse("String inside skipped B should not be visited", visited.contains("hello"));
    }
}
