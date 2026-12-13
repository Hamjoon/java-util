package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;
import java.util.Optional;
import java.lang.reflect.Field;

/**
 * Tests for {@link GraphComparator#compare(Object, Object, GraphComparator.ID)}.
 * The test builds two tiny object graphs that share the same root ID but have
 * different child objects.  The expected result is:
 * <ul>
 *   <li>A delta that assigns the new child (OBJECT_ASSIGN_FIELD).</li>
 *   <li>A delta that marks the old child as orphaned (OBJECT_ORPHAN).</li>
 * </ul>
 */
public class GraphComparator_compare_1_SBDUTest {

    /** Simple POJO used as graph nodes. */
    static class Node {
        final Long id;
        String name;
        Node child;

        Node(Long id, String name, Node child) {
            this.id = id;
            this.name = name;
            this.child = child;
        }
    }

    @Test
    public void testCompare() throws Exception {
        // ----- build source graph -----
        Node sourceChild = new Node(2L, "B", null);
        Node sourceRoot  = new Node(1L, "Root", sourceChild);

        // ----- build target graph -----
        Node targetChild = new Node(3L, "C", null);
        Node targetRoot  = new Node(1L, "Root", targetChild);

        // ----- ID fetcher -------------------------------------------------------
        GraphComparator.ID idFetcher = obj -> ((Node) obj).id;

        // ----- invoke the method under test ------------------------------------
        List<Delta> deltas = GraphComparator.compare(sourceRoot, targetRoot, idFetcher);

        // ----- basic sanity checks ------------------------------------------------
        assertThat("Exactly two deltas expected (assign + orphan)", deltas, hasSize(2));

        // ----- locate the OBJECT_ASSIGN_FIELD delta -----------------------------
        Optional<Delta> assignDeltaOpt = deltas.stream()
                .filter(d -> {
                    try {
                        Field cmdField = d.getClass().getDeclaredField("cmd");
                        cmdField.setAccessible(true);
                        Command cmd = (Command) cmdField.get(d);
                        return cmd == Command.OBJECT_ASSIGN_FIELD;
                    } catch (Exception e) {
                        return false;
                    }
                })
                .findFirst();

        assertTrue("Missing OBJECT_ASSIGN_FIELD delta", assignDeltaOpt.isPresent());
        Delta assignDelta = assignDeltaOpt.get();

        // verify that the delta points from the old child to the new child
        Field srcValField = assignDelta.getClass().getDeclaredField("srcValue");
        srcValField.setAccessible(true);
        Object srcVal = srcValField.get(assignDelta);
        Field tgtValField = assignDelta.getClass().getDeclaredField("targetValue");
        tgtValField.setAccessible(true);
        Object tgtVal = tgtValField.get(assignDelta);
        assertSame("Source value of assign delta should be the old child", sourceChild, srcVal);
        assertSame("Target value of assign delta should be the new child", targetChild, tgtVal);

        // ----- locate the OBJECT_ORPHAN delta -----------------------------------
        Optional<Delta> orphanDeltaOpt = deltas.stream()
                .filter(d -> {
                    try {
                        Field cmdField = d.getClass().getDeclaredField("cmd");
                        cmdField.setAccessible(true);
                        Command cmd = (Command) cmdField.get(d);
                        return cmd == Command.OBJECT_ORPHAN;
                    } catch (Exception e) {
                        return false;
                    }
                })
                .findFirst();

        assertTrue("Missing OBJECT_ORPHAN delta", orphanDeltaOpt.isPresent());
        Delta orphanDelta = orphanDeltaOpt.get();

        // verify that the orphan delta carries the ID of the removed node (2L)
        Field idField = orphanDelta.getClass().getDeclaredField("id");
        idField.setAccessible(true);
        Object orphanId = idField.get(orphanDelta);
        assertEquals("Orphan delta should reference the ID of the removed node", 2L, orphanId);
    }
}
