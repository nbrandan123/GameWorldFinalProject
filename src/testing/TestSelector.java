package testing;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import newsom.Direction;
import newsom.GameObject;
import newsom.Selector;

/** Selector never touches the GUI, so these tests run headless. */
class TestSelector {

	private List<GameObject> objects;
	private TestSupport.RecordingObject a;
	private TestSupport.RecordingObject b;
	private TestSupport.RecordingObject c;

	@BeforeEach
	void setUp() {
		objects = new ArrayList<GameObject>();
		a = new TestSupport.RecordingObject(0, 0);
		b = new TestSupport.RecordingObject(10, 10);
		c = new TestSupport.RecordingObject(20, 20);
	}

	private void fill() {
		objects.add(a);
		objects.add(b);
		objects.add(c);
	}

	private void assertOnlySelected(GameObject expected) {
		for (GameObject o : objects) {
			assertEquals(o == expected, o.isSelected());
		}
	}

	// ------------------------------------------------------------------

	@Test
	void testSelector() {
		fill();

		Selector selector = new Selector(objects);

		assertSame(a, selector.getSelected(), "first object is selected by default");
		assertOnlySelected(a);
	}

	@Test
	void testSelectorWithEmptyWorld() {
		Selector selector = new Selector(objects);

		assertNull(selector.getSelected());
	}

	@Test
	void testSyncSelection() {
		Selector selector = new Selector(objects); // empty at construction
		assertNull(selector.getSelected());

		fill();
		assertNull(selector.getSelected(), "nothing is selected until syncSelection is called");

		selector.syncSelection();

		assertSame(a, selector.getSelected());
		assertOnlySelected(a);
	}

	@Test
	void testSyncSelectionKeepsExistingSelection() {
		fill();
		Selector selector = new Selector(objects);
		selector.selectNext(); // b

		selector.syncSelection();

		assertSame(b, selector.getSelected());
		assertOnlySelected(b);
	}

	@Test
	void testSelectNext() {
		fill();
		Selector selector = new Selector(objects);

		selector.selectNext();
		assertSame(b, selector.getSelected());
		assertOnlySelected(b);

		selector.selectNext();
		assertSame(c, selector.getSelected());
		assertOnlySelected(c);
	}

	@Test
	void testSelectNextWrapsAround() {
		fill();
		Selector selector = new Selector(objects);

		selector.selectNext(); // b
		selector.selectNext(); // c
		selector.selectNext(); // back to a

		assertSame(a, selector.getSelected());
		assertOnlySelected(a);
	}

	@Test
	void testSelectNextWithOneObjectKeepsItSelected() {
		objects.add(a);
		Selector selector = new Selector(objects);

		selector.selectNext();

		assertSame(a, selector.getSelected());
		assertTrue(a.isSelected());
	}

	@Test
	void testSelectNextWithEmptyWorld() {
		Selector selector = new Selector(objects);

		assertDoesNotThrow(selector::selectNext);
		assertNull(selector.getSelected());
	}

	@Test
	void testSelectNextClearsPreviousPiecesDirection() {
		fill();
		Selector selector = new Selector(objects);
		selector.steerSelected(Direction.UP);
		assertEquals(Direction.UP, a.getDirection());

		selector.selectNext();

		assertEquals(Direction.NONE, a.getDirection(), "a piece that loses selection stops being steered");
	}

	@Test
	void testGetSelected() {
		fill();
		Selector selector = new Selector(objects);

		assertSame(a, selector.getSelected());
		selector.selectNext();
		assertSame(b, selector.getSelected());
	}

	@Test
	void testSteerSelected() {
		fill();
		Selector selector = new Selector(objects);

		selector.steerSelected(Direction.LEFT);

		assertEquals(Direction.LEFT, a.getDirection());
		assertEquals(Direction.NONE, b.getDirection());
		assertEquals(Direction.NONE, c.getDirection());
	}

	@Test
	void testSteerSelectedFollowsSelection() {
		fill();
		Selector selector = new Selector(objects);
		selector.selectNext();

		selector.steerSelected(Direction.DOWN);

		assertEquals(Direction.DOWN, b.getDirection());
		assertEquals(Direction.NONE, a.getDirection());
	}

	@Test
	void testSteerSelectedWithEmptyWorld() {
		Selector selector = new Selector(objects);

		assertDoesNotThrow(() -> selector.steerSelected(Direction.UP));
	}

	@Test
	void testReleaseSelected() {
		fill();
		Selector selector = new Selector(objects);
		selector.steerSelected(Direction.RIGHT);

		selector.releaseSelected();

		assertEquals(Direction.NONE, a.getDirection());
	}

	@Test
	void testReleaseSelectedWithEmptyWorld() {
		Selector selector = new Selector(objects);

		assertDoesNotThrow(selector::releaseSelected);
	}
}
