package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;

/**
 * Comprehensive JUnit‑4 test suite for {@link Traverser}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public API methods (including deprecated overloads).</li>
 *   <li>Normal traversal of objects, arrays, collections and maps.</li>
 *   <li>Cycle detection, class‑skip logic and handling of {@code null} arguments.</li>
 *   <li>Correct construction of {@link Traverser.NodeVisit} (node, fields, node class).</li>
 * </ul>
 */
public class TraverserTest {

    /** Simple POJO used throughout the tests. */
    static class Simple {
        int id;
        String name;
        Simple child;

        Simple(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /** POJO that contains an array field. */
    static class WithArray {
        Object[] elems;

        WithArray(Object... elems) {
            this.elems = elems;
        }
    }

    /** POJO that contains a collection field. */
    static class WithCollection {
        List<Object> list = new ArrayList<>();

        void add(Object o) { list.add(o); }
    }

    /** POJO that contains a map field. */
    static class WithMap {
        Map<Object, Object> map = new HashMap<>();

        void put(Object k, Object v) { map.put(k, v); }
    }

    /** Helper consumer that records every {@link Traverser.NodeVisit} it receives. */
    private static class RecordingConsumer implements Consumer<Traverser.NodeVisit> {
        final List<Traverser.NodeVisit> visits = new ArrayList<>();

        @Override
        public void accept(Traverser.NodeVisit nodeVisit) {
            visits.add(nodeVisit);
        }

        List<Object> getVisitedNodes() {
            List<Object> nodes = new ArrayList<>();
            for (Traverser.NodeVisit v : visits) {
                nodes.add(v.getNode());
            }
            return nodes;
        }
    }

    // ------------------------------------------------------------------------
    // 1. Public API extraction (for documentation purposes only)
    // ------------------------------------------------------------------------
    // public static void traverse(Object root, Consumer<NodeVisit> visitor, Set<Class<?>> classesToSkip)
    // public static void traverse(Object root, Visitor visitor)                // deprecated
    // public static void traverse(Object root, Class<?>[] skip, Visitor visitor) // deprecated
    // NodeVisit getters: getNode(), getFields(), getNodeClass()
    // Visitor interface: void process(Object o)

    // ------------------------------------------------------------------------
    // 2. Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testTraverseWithConsumerVisitsRootAndChildren() {
        Simple leaf = new Simple(2, "leaf");
        Simple root = new Simple(1, "root");
        root.child = leaf;

        RecordingConsumer consumer = new RecordingConsumer();

        Traverser.traverse(root, consumer, null);

        // Expect both root and leaf to be visited exactly once.
        assertThat(consumer.getVisitedNodes(), containsInAnyOrder(root, leaf));
        assertEquals(2, consumer.visits.size());

        // Verify NodeVisit metadata for root.
        Traverser.NodeVisit rootVisit = consumer.visits.stream()
                .filter(v -> v.getNode() == root).findFirst().orElse(null);
        assertNotNull(rootVisit);
        Map<Field, Object> rootFields = rootVisit.getFields();
        // The class Simple has three fields: id, name, child
        assertThat(rootFields.keySet().size(), is(3));
        // Ensure the value for "child" field is the leaf instance.
        Field childField = getFieldByName(Simple.class, "child");
        assertSame(leaf, rootFields.get(childField));
    }

    @Test
    public void testTraverseArrayObjectsAreVisited() {
        Simple a = new Simple(1, "A");
        Simple b = new Simple(2, "B");
        Object[] array = new Object[] { a, b, "ignoreString" };

        RecordingConsumer consumer = new RecordingConsumer();

        Traverser.traverse(array, consumer, null);

        // The array itself is visited, plus the two Simple objects.
        assertThat(consumer.getVisitedNodes(), containsInAnyOrder(array, a, b));
        assertEquals(3, consumer.visits.size());

        // Verify that the primitive‑type array elements are not processed further.
        Traverser.NodeVisit arrayVisit = consumer.visits.stream()
                .filter(v -> v.getNode() == array).findFirst().orElse(null);
        assertNotNull(arrayVisit);
        // The array fields map will contain the synthetic "length" field (implementation dependent),
        // but we only assert that the map is non‑null.
        assertNotNull(arrayVisit.getFields());
    }

    @Test
    public void testTraversePrimitiveArrayDoesNotRecurse() {
        int[] primitiveArray = new int[] {1, 2, 3};

        RecordingConsumer consumer = new RecordingConsumer();

        Traverser.traverse(primitiveArray, consumer, null);

        // Only the primitive array itself should be visited.
        assertThat(consumer.getVisitedNodes(), contains(primitiveArray));
        assertEquals(1, consumer.visits.size());
    }

    @Test
    public void testTraverseCollectionVisitsElements() {
        Simple a = new Simple(1, "A");
        Simple b = new Simple(2, "B");
        List<Object> list = new ArrayList<>();
        list.add(a);
        list.add(b);
        list.add(null); // null should be ignored

        RecordingConsumer consumer = new RecordingConsumer();

        Traverser.traverse(list, consumer, null);

        // The collection itself + two Simple objects.
        assertThat(consumer.getVisitedNodes(), containsInAnyOrder(list, a, b));
        assertEquals(3, consumer.visits.size());
    }

    @Test
    public void testTraverseMapVisitsKeysAndValues() {
        Simple key = new Simple(1, "key");
        Simple value = new Simple(2, "value");
        Map<Object, Object> map = new HashMap<>();
        map.put(key, value);
        map.put(null, "ignored"); // null key ignored
        map.put("ignored", null); // null value ignored

        RecordingConsumer consumer = new RecordingConsumer();

        Traverser.traverse(map, consumer, null);

        // Expect map itself, key and value.
        assertThat(consumer.getVisitedNodes(), containsInAnyOrder(map, key, value));
        assertEquals(3, consumer.visits.size());
    }

    @Test
    public void testTraverseWithClassSkipSkipsSpecifiedTypes() {
        Simple leaf = new Simple(2, "leaf");
        Simple root = new Simple(1, "root");
        root.child = leaf;
        // Add a String field that should be skipped.
        root.name = "shouldSkip";

        RecordingConsumer consumer = new RecordingConsumer();

        Set<Class<?>> skip = new HashSet<>();
        skip.add(String.class); // skip all Strings

        Traverser.traverse(root, consumer, skip);

        // The String instance is not visited as a separate node.
        assertThat(consumer.getVisitedNodes(), not(hasItem("shouldSkip")));
        // Only root and leaf are visited.
        assertThat(consumer.getVisitedNodes(), containsInAnyOrder(root, leaf));
        assertEquals(2, consumer.visits.size());
    }

    @Test
    public void testTraverseDetectsCyclesAndStops() {
        Simple a = new Simple(1, "A");
        Simple b = new Simple(2, "B");
        a.child = b;
        b.child = a; // cycle

        RecordingConsumer consumer = new RecordingConsumer();

        Traverser.traverse(a, consumer, null);

        // Both objects should be visited exactly once.
        assertThat(consumer.getVisitedNodes(), containsInAnyOrder(a, b));
        assertEquals(2, consumer.visits.size());
    }

    @Test
    public void testTraverseNullRootDoesNothing() {
        RecordingConsumer consumer = new RecordingConsumer();

        Traverser.traverse(null, consumer, null);

        assertTrue(consumer.visits.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTraverseWithNullConsumerThrows() {
        Traverser.traverse(new Object(), (Consumer<Traverser.NodeVisit>) null, null);
    }

    // ------------------------------------------------------------------------
    // 3. Deprecated Visitor overloads
    // ------------------------------------------------------------------------

    @Test
    public void testDeprecatedTraverseVisitorCallsProcess() {
        Simple node = new Simple(1, "node");
        List<Object> processed = new ArrayList<>();

        Traverser.Visitor visitor = processed::add; // lambda implements Visitor

        Traverser.traverse(node, visitor);

        // The visitor should receive the node itself (no NodeVisit wrapper).
        assertThat(processed, contains(node));
    }

    @Test
    public void testDeprecatedTraverseVisitorWithSkipArray() {
        Simple a = new Simple(1, "A");
        Simple b = new Simple(2, "B");
        Simple[] array = new Simple[] { a, b };
        List<Object> processed = new ArrayList<>();

        Traverser.Visitor visitor = processed::add;

        Traverser.traverse(array, new Class<?>[]{Simple.class}, visitor);

        // All Simple instances are skipped, only the array itself should be processed.
        assertThat(processed, contains((Object) array));
        assertEquals(1, processed.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDeprecatedTraverseVisitorNullThrows() {
        Traverser.traverse(new Object(), (Traverser.Visitor) null);
    }

    // ------------------------------------------------------------------------
    // 4. NodeVisit API verification
    // ------------------------------------------------------------------------

    @Test
    public void testNodeVisitGettersReturnCorrectData() throws NoSuchFieldException {
        Simple node = new Simple(10, "test");
        Map<Field, Object> fields = new HashMap<>();
        Field idField = Simple.class.getDeclaredField("id");
        Field nameField = Simple.class.getDeclaredField("name");
        fields.put(idField, node.id);
        fields.put(nameField, node.name);

        Traverser.NodeVisit visit = new Traverser.NodeVisit(node, fields);

        assertSame(node, visit.getNode());
        assertEquals(Simple.class, visit.getNodeClass());

        Map<Field, Object> returned = visit.getFields();
        assertThat(returned.keySet(), containsInAnyOrder(idField, nameField));
        assertEquals(10, returned.get(idField));
        assertEquals("test", returned.get(nameField));

        // Verify unmodifiable nature.
        try {
            returned.put(idField, 99);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------------
    // 5. Helper utilities for tests
    // ------------------------------------------------------------------------

    /** Utility to fetch a {@link Field} by name, making it accessible for comparison. */
    private static Field getFieldByName(Class<?> clazz, String name) {
        try {
            Field f = clazz.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }
}
