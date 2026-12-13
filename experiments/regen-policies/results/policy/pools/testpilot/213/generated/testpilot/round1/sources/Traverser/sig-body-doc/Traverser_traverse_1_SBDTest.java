package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.NodeVisit;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;
import java.util.function.Consumer;

/**
 * Tests for {@link Traverser#traverse(Object, Consumer, Set)}.
 */
public class Traverser_traverse_1_SBDTest {

    /** Simple POJO used for the traversal test. */
    static class A {
        B b;
        SkipMe skipMe;
        A(B b, SkipMe skipMe) { this.b = b; this.skipMe = skipMe; }
    }

    /** Simple POJO that should be visited. */
    static class B {
        int value;
        B(int value) { this.value = value; }
    }

    /** POJO that we will ask Traverser to skip. */
    static class SkipMe {
        String hidden = "secret";
    }

    @Test
    public void testTraverse() {
        // Build an object graph: A -> B and A -> SkipMe
        B b = new B(42);
        SkipMe skip = new SkipMe();
        A root = new A(b, skip);

        // Collect the actual node objects visited by Traverser
        List<Object> visited = new ArrayList<>();

        // Visitor that records each visited node
        Consumer<NodeVisit> visitor = nv -> visited.add(nv.getNode());

        // Tell Traverser to skip the SkipMe class
        Set<Class<?>> classesToSkip = Collections.singleton(SkipMe.class);

        // Perform the traversal
        Traverser.traverse(root, visitor, classesToSkip);

        // Verify that the root object and the B instance were visited,
        // but the SkipMe instance was not.
        assertThat("Visited nodes should contain exactly the root and B instance",
                visited,
                Matchers.containsInAnyOrder(root, b));

        // Additionally ensure that the hidden field inside SkipMe was never visited.
        assertFalse("SkipMe instance must not be present in visited nodes",
                visited.contains(skip));
    }
}
