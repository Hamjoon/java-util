package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.NodeVisit;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;

/**
 * Tests for {@link Traverser#traverse(Object, Consumer, Set)}.
 */
public class Traverser_traverse_1_SUTest {

    // Simple POJO hierarchy used for the test
    static class A {
        B b;
        List<String> strings = new ArrayList<>();
    }

    static class B {
        int value;
        String ignored; // should be skipped when String.class is in the skip set
    }

    /**
     * Helper that searches the list of {@link NodeVisit} objects for the one that
     * wraps the supplied node instance.
     *
     * @param node   the object instance we are looking for
     * @param visits the list of visits produced by {@link Traverser}
     * @return the matching {@link NodeVisit} or {@code null} if not found
     */
    private NodeVisit findVisit(Object node, List<NodeVisit> visits) {
        for (NodeVisit v : visits) {
            if (v.getNode() == node) {
                return v;
            }
        }
        return null;
    }

    @Test
    public void testTraverse() {
        // ------------------------------------------------------------
        // Build a small object graph
        // ------------------------------------------------------------
        A root = new A();
        B b = new B();
        b.value = 42;
        b.ignored = "skip me";
        root.b = b;
        root.strings.addAll(Arrays.asList("one", "two", "three"));

        // ------------------------------------------------------------
        // Prepare a skip‑set that tells Traverser not to descend into
        // String objects (including the List<String> elements)
        // ------------------------------------------------------------
        Set<Class<?>> skip = new HashSet<>();
        skip.add(String.class);

        // ------------------------------------------------------------
        // Capture the visits
        // ------------------------------------------------------------
        List<NodeVisit> visits = new ArrayList<>();

        Consumer<NodeVisit> collector = visits::add;

        // ------------------------------------------------------------
        // Execute traversal
        // ------------------------------------------------------------
        Traverser.traverse(root, collector, skip);

        // ------------------------------------------------------------
        // Verify that the expected node types were visited
        // ------------------------------------------------------------
        List<Class<?>> visitedTypes = new ArrayList<>();
        for (NodeVisit v : visits) {
            visitedTypes.add(v.getNode().getClass());
        }

        // A, B and the List implementation should be visited; String should not.
        assertThat(visitedTypes, Matchers.containsInAnyOrder(
                A.class,
                B.class,
                ArrayList.class   // the concrete type of root.strings
        ));

        // ------------------------------------------------------------
        // Verify field information for each visited node
        // ------------------------------------------------------------
        // A's fields: should contain 'b' and 'strings'
        NodeVisit aVisit = findVisit(root, visits);
        assertNotNull("Visit for root A not found", aVisit);
        Map<Field, Object> aFields = aVisit.getFields();
        assertThat(aFields.keySet(), Matchers.hasSize(2));

        // locate fields by name
        Field aBField = aFields.keySet().stream()
                .filter(f -> f.getName().equals("b"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Field 'b' not found on A"));
        assertSame(b, aFields.get(aBField));

        Field aStringsField = aFields.keySet().stream()
                .filter(f -> f.getName().equals("strings"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Field 'strings' not found on A"));
        assertSame(root.strings, aFields.get(aStringsField));

        // B's fields: should contain 'value' and 'ignored' (the field exists even if its value is a skipped class)
        NodeVisit bVisit = findVisit(b, visits);
        assertNotNull("Visit for B not found", bVisit);
        Map<Field, Object> bFields = bVisit.getFields();
        assertThat(bFields.keySet(), Matchers.hasSize(2));

        Field bValueField = bFields.keySet().stream()
                .filter(f -> f.getName().equals("value"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Field 'value' not found on B"));
        assertEquals(42, bFields.get(bValueField));

        Field bIgnoredField = bFields.keySet().stream()
                .filter(f -> f.getName().equals("ignored"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Field 'ignored' not found on B"));
        // The value is a String, but the field itself should still be reported.
        assertEquals("skip me", bFields.get(bIgnoredField));

        // The List<String> elements (String objects) must NOT appear as separate visits.
        for (NodeVisit v : visits) {
            assertFalse("String instance should have been skipped",
                    v.getNode() instanceof String);
        }
    }
}
