package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.NodeVisit;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;
import java.util.function.Consumer;
import java.lang.reflect.Field;

/**
 * Test suite for {@link Traverser}.
 *
 * Public methods extracted from Traverser:
 * <ul>
 *   <li>public static void traverse(Object root, Consumer&lt;NodeVisit&gt; visitor, Set&lt;Class&lt;?&gt;&gt; classesToSkip)</li>
 *   <li>public static void traverse(Object root, Visitor visitor)</li>
 *   <li>public static void traverse(Object root, Class&lt;?&gt;[] skip, Visitor visitor)</li>
 *   <li>public static class NodeVisit {
 *         NodeVisit(Object node, Map&lt;Field, Object&gt; fields);
 *         Object getNode();
 *         Map&lt;Field, Object&gt; getFields();
 *         Class&lt;?&gt; getNodeClass();
 *     }
 * </ul>
 *
 * The tests below cover normal operation, edge‑cases and expected exception handling.
 */
public class TraverserTest {

    /** Simple POJO used for traversal tests – all fields are public for easy reflection access. */
    public static class SimpleNode {
        public String name;
        public SimpleNode child;
        public SimpleNode(String name) { this.name = name; }
    }

    /** Holds an Object[] array field. */
    public static class WithArray {
        public Object[] items;
        public WithArray(Object... items) { this.items = items; }
    }

    /** Holds a Collection field. */
    public static class WithCollection {
        public List<Object> list = new ArrayList<>();
    }

    /** Holds a Map field. */
    public static class WithMap {
        public Map<Object, Object> map = new HashMap<>();
    }

    /** Helper consumer that records visited NodeVisit objects. */
    private static class RecordingConsumer implements Consumer<NodeVisit> {
        final List<NodeVisit> visits = new ArrayList<>();
        @Override public void accept(NodeVisit visit) { visits.add(visit); }
    }

    /** --------------------------------------------------------------------- *
     *  BASIC FUNCTIONALITY TESTS
     *  --------------------------------------------------------------------- */

    @Test
    public void testTraverseWithConsumerVisitsAllNodes() {
        SimpleNode root = new SimpleNode("root");
        SimpleNode child = new SimpleNode("child");
        root.child = child;

        RecordingConsumer recorder = new RecordingConsumer();
        Traverser.traverse(root, recorder, null);

        // Expect exactly two NodeVisit objects (root and child)
        assertThat(recorder.visits, hasSize(2));

        // Verify that both nodes are present (order is not guaranteed)
        Set<Object> visitedObjects = new HashSet<>();
        for (NodeVisit v : recorder.visits) {
            visitedObjects.add(v.getNode());
        }
        assertTrue(visitedObjects.contains(root));
        assertTrue(visitedObjects.contains(child));
    }

    @Test
    public void testNodeVisitGetters() {
        SimpleNode node = new SimpleNode("test");
        Map<Field, Object> fakeFields = Collections.emptyMap();
        NodeVisit visit = new NodeVisit(node, fakeFields);

        assertSame(node, visit.getNode());
        assertSame(fakeFields, visit.getFields());
        assertEquals(SimpleNode.class, visit.getNodeClass());
    }

    @Test
    public void testTraverseNullRootDoesNothing() {
        RecordingConsumer recorder = new RecordingConsumer();
        Traverser.traverse(null, recorder, null);
        assertTrue(recorder.visits.isEmpty());
    }

    @Test
    public void testTraverseArrayObjectElementsAreVisited() {
        SimpleNode a = new SimpleNode("A");
        SimpleNode b = new SimpleNode("B");
        WithArray root = new WithArray(a, b);

        RecordingConsumer recorder = new RecordingConsumer();
        Traverser.traverse(root, recorder, null);

        // root (array) + two SimpleNode elements
        assertThat(recorder.visits, hasSize(3));

        Set<Object> visited = new HashSet<>();
        for (NodeVisit v : recorder.visits) visited.add(v.getNode());

        assertTrue(visited.contains(root));
        assertTrue(visited.contains(a));
        assertTrue(visited.contains(b));
    }

    @Test
    public void testTraversePrimitiveArrayDoesNotVisitElements() {
        int[] primitiveArray = new int[] {1, 2, 3};

        RecordingConsumer recorder = new RecordingConsumer();
        Traverser.traverse(primitiveArray, recorder, null);

        // Only the array itself should be visited
        assertThat(recorder.visits, hasSize(1));
        assertSame(primitiveArray, recorder.visits.get(0).getNode());
    }

    @Test
    public void testTraverseCollectionVisitsElements() {
        SimpleNode a = new SimpleNode("A");
        SimpleNode b = new SimpleNode("B");
        WithCollection root = new WithCollection();
        root.list.add(a);
        root.list.add(b);

        RecordingConsumer recorder = new RecordingConsumer();
        Traverser.traverse(root, recorder, null);

        // root collection holder + two elements
        assertThat(recorder.visits, hasSize(3));

        Set<Object> visited = new HashSet<>();
        for (NodeVisit v : recorder.visits) visited.add(v.getNode());

        assertTrue(visited.contains(root));
        assertTrue(visited.contains(a));
        assertTrue(visited.contains(b));
    }

    @Test
    public void testTraverseMapVisitsKeysAndValues() {
        SimpleNode key = new SimpleNode("key");
        SimpleNode value = new SimpleNode("value");
        WithMap root = new WithMap();
        root.map.put(key, value);

        RecordingConsumer recorder = new RecordingConsumer();
        Traverser.traverse(root, recorder, null);

        // root map holder + key + value
        assertThat(recorder.visits, hasSize(3));

        Set<Object> visited = new HashSet<>();
        for (NodeVisit v : recorder.visits) visited.add(v.getNode());

        assertTrue(visited.contains(root));
        assertTrue(visited.contains(key));
        assertTrue(visited.contains(value));
    }

    @Test
    public void testTraverseDetectsCyclesAndStops() {
        SimpleNode a = new SimpleNode("A");
        SimpleNode b = new SimpleNode("B");
        a.child = b;
        b.child = a; // cycle

        RecordingConsumer recorder = new RecordingConsumer();
        Traverser.traverse(a, recorder, null);

        // Should visit only a and b once each
        assertThat(recorder.visits, hasSize(2));

        Set<Object> visited = new HashSet<>();
        for (NodeVisit v : recorder.visits) visited.add(v.getNode());

        assertTrue(visited.contains(a));
        assertTrue(visited.contains(b));
    }

    /** --------------------------------------------------------------------- *
     *  EDGE CASES / EXCEPTION HANDLING
     *  --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testTraverseConsumerNullThrows() {
        Traverser.traverse(new Object(), null, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDeprecatedTraverseVisitorNullThrows() {
        Traverser.traverse(new Object(), (Visitor) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDeprecatedTraverseWithSkipArrayVisitorNullThrows() {
        Traverser.traverse(new Object(), new Class<?>[] {String.class}, null);
    }

    @Test
    public void testTraverseWithClassSkipSkipsMatchingObjects() {
        SimpleNode root = new SimpleNode("root");
        root.child = new SimpleNode("child");
        // Add a String field to root via subclass (public field)
        class NodeWithString extends SimpleNode {
            public String extra;
            NodeWithString(String name, String extra) {
                super(name);
                this.extra = extra;
            }
        }
        NodeWithString rootWithString = new NodeWithString("root", "skipMe");
        rootWithString.child = root.child; // reuse child

        RecordingConsumer recorder = new RecordingConsumer();
        Set<Class<?>> skip = new HashSet<>(Collections.singletonList(String.class));
        Traverser.traverse(rootWithString, recorder, skip);

        // The String instance should never appear as a visited node.
        for (NodeVisit v : recorder.visits) {
            assertNotEquals(String.class, v.getNodeClass());
        }

        // Still expect rootWithString and child to be visited (2 nodes)
        assertThat(recorder.visits, hasSize(2));
    }

    @Test
    public void testTraverseWithNullSkipArrayTreatsAsNoSkip() {
        SimpleNode a = new SimpleNode("A");
        SimpleNode b = new SimpleNode("B");
        a.child = b;

        RecordingConsumer recorder = new RecordingConsumer();
        Traverser.traverse(a, recorder, null); // null skip array is handled internally

        assertThat(recorder.visits, hasSize(2));
    }

    @Test
    public void testDeprecatedTraverseUsesVisitorAdapter() {
        SimpleNode root = new SimpleNode("root");
        SimpleNode child = new SimpleNode("child");
        root.child = child;

        final List<Object> visited = new ArrayList<>();
        Visitor visitor = visited::add; // lambda implements Visitor.process

        Traverser.traverse(root, visitor);

        // Visitor receives only the node objects, not NodeVisit wrappers.
        assertThat(visited, containsInAnyOrder(root, child));
    }

    @Test
    public void testDeprecatedTraverseWithClassArraySkip() {
        SimpleNode root = new SimpleNode("root");
        root.child = new SimpleNode("child");

        final List<Object> visited = new ArrayList<>();
        Visitor visitor = visited::add;

        Traverser.traverse(root, new Class<?>[] { SimpleNode.class }, visitor);

        // All SimpleNode instances are skipped, so visitor should receive nothing.
        assertTrue(visited.isEmpty());
    }
}
