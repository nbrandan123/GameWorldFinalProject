package testing;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import newsom.Canvas;
import newsom.Direction;

/**
 * Canvas opens a JFrame and runs a Swing timer, so these tests are skipped on a
 * machine with no display.
 *
 * The real Canvas constructor already adds four pieces (Types A-D, with A
 * selected). The tests add two recording pieces after those and TAB over to
 * them, so every test starts with {@code first} selected and {@code second}
 * next in line.
 *
 * The timer keeps calling actionPerformed in the background, so setup runs
 * while holding the canvas lock (actionPerformed is synchronized on it) and
 * resets the counters at the end.
 */
class TestCanvas {

	private Canvas canvas;
	private TestSupport.RecordingObject first;
	private TestSupport.RecordingObject second;

	@BeforeEach
	void setUp() {
		canvas = TestSupport.newCanvas(400, 300);
		first = new TestSupport.RecordingObject(10, 10);
		second = new TestSupport.RecordingObject(100, 100);
	}

	@AfterEach
	void tearDown() {
		TestSupport.closeWindows();
	}

	/** TABs until the given piece is the selected one. */
	private void selectPiece(TestSupport.RecordingObject target) {
		for (int i = 0; i < 20 && !target.isSelected(); i++) {
			canvas.selectNext();
		}
		assertTrue(target.isSelected(), "piece should be reachable with TAB");
	}

	/** Adds both test pieces, selects the first, and zeroes the counters. */
	private void addBoth() {
		synchronized (canvas) { // blocks the game-loop timer while we set up
			canvas.addGameObject(first);
			canvas.addGameObject(second);
			selectPiece(first);
			for (TestSupport.RecordingObject o : new TestSupport.RecordingObject[] { first, second }) {
				o.moves.set(0);
				o.autoMoves.set(0);
				o.images.set(0);
			}
		}
	}

	private KeyEvent key(int id, int keyCode) {
		return new KeyEvent(canvas, id, System.currentTimeMillis(), 0, keyCode, KeyEvent.CHAR_UNDEFINED);
	}

	private void tick() {
		canvas.actionPerformed(new ActionEvent(canvas, ActionEvent.ACTION_PERFORMED, "tick"));
	}

	// ------------------------------------------------------------------

	@Test
	void testCanvas() {
		assertTrue(canvas.isFocusable());
		assertFalse(canvas.getFocusTraversalKeysEnabled(),
				"TAB must reach keyReleased instead of moving keyboard focus");
		assertTrue(canvas.getKeyListeners().length > 0);
	}

	@Test
	void testCanvasStartsWithFourPieces() {
		canvas.addGameObject(first);
		assertFalse(first.isSelected(), "a default piece is already selected");

		int tabs = 0;
		while (!first.isSelected() && tabs < 20) {
			canvas.selectNext();
			tabs++;
		}

		assertEquals(4, tabs, "the new piece sits after the four default pieces");
	}

	@Test
	void testAddGameObject() {
		canvas.addGameObject(first);
		canvas.addGameObject(second);

		assertFalse(first.isSelected(), "adding a piece does not steal the selection");
		assertFalse(second.isSelected());

		selectPiece(first); // proves it joined the TAB order
		canvas.selectNext();
		assertTrue(second.isSelected());
	}

	@Test
	void testPaintGraphics() {
		addBoth();
		int firstBefore = first.icon.paints.get();
		int secondBefore = second.icon.paints.get();
		BufferedImage image = new BufferedImage(400, 300, BufferedImage.TYPE_INT_ARGB);
		Graphics g = image.createGraphics();
		try {
			canvas.paint(g);
		} finally {
			g.dispose();
		}

		assertTrue(first.icon.paints.get() > firstBefore);
		assertTrue(second.icon.paints.get() > secondBefore);
	}

	@Test
	void testActionPerformed() {
		addBoth();

		tick();

		assertTrue(first.moves.get() > 0, "selected piece is moved by the arrow keys");
		assertEquals(0, first.autoMoves.get());
		assertTrue(second.autoMoves.get() > 0, "unselected piece moves itself");
		assertEquals(0, second.moves.get());
		assertTrue(first.images.get() > 0);
		assertTrue(second.images.get() > 0);
	}

	@Test
	void testActionPerformedSwapsRolesAfterTab() {
		addBoth();
		canvas.keyReleased(key(KeyEvent.KEY_RELEASED, KeyEvent.VK_TAB));

		tick();

		assertTrue(second.moves.get() > 0, "newly selected piece is now player-driven");
		assertTrue(first.autoMoves.get() > 0, "deselected piece goes back to moving itself");
	}

	@Test
	void testKeyTyped() {
		addBoth();
		KeyEvent typed = new KeyEvent(canvas, KeyEvent.KEY_TYPED, System.currentTimeMillis(), 0,
				KeyEvent.VK_UNDEFINED, 'a');

		canvas.keyTyped(typed);

		assertEquals(Direction.NONE, first.getDirection());
		assertTrue(first.isSelected());
	}

	@Test
	void testKeyPressed() {
		addBoth();
		int[][] mapping = {
				{ KeyEvent.VK_UP, Direction.UP },
				{ KeyEvent.VK_DOWN, Direction.DOWN },
				{ KeyEvent.VK_LEFT, Direction.LEFT },
				{ KeyEvent.VK_RIGHT, Direction.RIGHT } };

		for (int[] m : mapping) {
			canvas.keyPressed(key(KeyEvent.KEY_PRESSED, m[0]));
			assertEquals(m[1], first.getDirection());
			assertEquals(Direction.NONE, second.getDirection(), "only the selected piece is steered");
		}
	}

	@Test
	void testKeyReleased() {
		addBoth();
		canvas.keyPressed(key(KeyEvent.KEY_PRESSED, KeyEvent.VK_UP));
		assertEquals(Direction.UP, first.getDirection());

		canvas.keyReleased(key(KeyEvent.KEY_RELEASED, KeyEvent.VK_UP));

		assertEquals(Direction.NONE, first.getDirection(), "letting go of an arrow key stops the piece");
		assertTrue(first.isSelected(), "releasing an arrow key does not change the selection");
	}

	@Test
	void testKeyReleasedTabSelectsNextPiece() {
		addBoth();

		canvas.keyReleased(key(KeyEvent.KEY_RELEASED, KeyEvent.VK_TAB));

		assertFalse(first.isSelected());
		assertTrue(second.isSelected());
	}

	@Test
	void testKeyReleasedTabWrapsAround() {
		addBoth();
		KeyEvent tab = key(KeyEvent.KEY_RELEASED, KeyEvent.VK_TAB);

		canvas.keyReleased(tab); // first -> second (the last piece in the list)
		assertTrue(second.isSelected());

		canvas.keyReleased(tab); // wraps to the first default piece
		assertFalse(second.isSelected());
		assertFalse(first.isSelected());

		for (int i = 0; i < 20 && !first.isSelected(); i++) {
			canvas.keyReleased(tab);
		}
		assertTrue(first.isSelected(), "TAB eventually comes back around to the first test piece");
	}

	@Test
	void testKeyReleasedTabStopsThePreviousPiece() {
		addBoth();
		canvas.keyPressed(key(KeyEvent.KEY_PRESSED, KeyEvent.VK_LEFT));

		canvas.keyReleased(key(KeyEvent.KEY_RELEASED, KeyEvent.VK_TAB));

		assertEquals(Direction.NONE, first.getDirection());
	}

	@Test
	void testUpdateCanvas() {
		addBoth();

		canvas.update(canvas);

		// the game loop never calls move() on an unselected piece, so for `second`
		// this can only come from update()
		assertTrue(second.moves.get() > 0);
		assertTrue(first.moves.get() > 0);
		assertTrue(second.images.get() > 0);
	}

	@Test
	void testSelectNext() {
		addBoth();

		canvas.selectNext();

		assertFalse(first.isSelected());
		assertTrue(second.isSelected());
	}

	@Test
	void testSelectNextOnDefaultWorld() {
		assertDoesNotThrow(() -> canvas.selectNext());
	}

	@Test
	void testSteerSelected() {
		addBoth();

		canvas.steerSelected(Direction.LEFT);

		assertEquals(Direction.LEFT, first.getDirection());
		assertEquals(Direction.NONE, second.getDirection());
	}

	@Test
	void testReleaseSelected() {
		addBoth();
		canvas.steerSelected(Direction.DOWN);

		canvas.releaseSelected();

		assertEquals(Direction.NONE, first.getDirection());
	}
}