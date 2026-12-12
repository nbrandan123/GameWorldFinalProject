package testing;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import newsom.Canvas;
import newsom.Direction;
import newsom.GameObject;

/**
 * Per-type behaviour: A moves up/down only, B moves in all four directions,
 * C moves left/right only, and D only moves when the player steers it.
 * (Type_D's movement and images are also covered in TestGameObject.)
 */
class TestGameObjectTypes {

	private Canvas canvas; // created lazily: setImage / allowed-direction tests don't need one

	@AfterEach
	void tearDown() {
		TestSupport.closeWindows();
	}

	private Canvas canvas() {
		if (canvas == null) {
			canvas = TestSupport.newCanvas(600, 500);
		}
		return canvas;
	}

	private static Set<Integer> setOf(int... values) {
		Set<Integer> set = new HashSet<Integer>();
		for (int v : values) {
			set.add(v);
		}
		return set;
	}

	private static void moveRepeatedly(GameObject piece, Canvas c, int direction, int times) {
		piece.setDirection(direction);
		for (int i = 0; i < times; i++) {
			piece.move(c);
		}
	}

	// ------------------------------------------------------------------
	// Type A: up / down only
	// ------------------------------------------------------------------

	@Test
	void typeA_allowedDirectionsAreUpAndDown() {
		TestSupport.ProbeA piece = new TestSupport.ProbeA(300, 100);
		assertEquals(setOf(Direction.UP, Direction.DOWN), setOf(piece.allowedDirections()));
	}

	@Test
	void typeA_movesUpAndDownByVelocity() {
		TestSupport.ProbeA piece = new TestSupport.ProbeA(300, 100);

		piece.setDirection(Direction.UP);
		piece.move(canvas());
		assertEquals(95, piece.getY());

		piece.setDirection(Direction.DOWN);
		piece.move(canvas());
		assertEquals(100, piece.getY());
		assertEquals(300, piece.getX());
	}

	@Test
	void typeA_stopsAtTopAndBottom() {
		TestSupport.ProbeA piece = new TestSupport.ProbeA(300, 100);
		int iconH = piece.getCurrentImage().getIconHeight();
		int canvasH = (int) canvas().getSize().getHeight();

		moveRepeatedly(piece, canvas(), Direction.UP, 200);
		assertEquals(0, piece.getY());

		moveRepeatedly(piece, canvas(), Direction.DOWN, 200);
		assertEquals(canvasH - iconH, piece.getY());
	}

	@Test
	void typeA_ignoresLeftAndRight() {
		TestSupport.ProbeA piece = new TestSupport.ProbeA(300, 100);

		moveRepeatedly(piece, canvas(), Direction.LEFT, 5);
		moveRepeatedly(piece, canvas(), Direction.RIGHT, 5);

		assertEquals(300, piece.getX());
		assertEquals(100, piece.getY());
	}

	@Test
	void typeA_setImage() {
		TestSupport.ProbeA piece = new TestSupport.ProbeA(0, 0);

		piece.setDirection(Direction.DOWN);
		piece.setImage();
		assertEquals(1, piece.imageIndex());

		piece.setDirection(Direction.UP);
		piece.setImage();
		assertEquals(0, piece.imageIndex());

		piece.setDirection(Direction.DOWN);
		piece.setImage();
		piece.setDirection(Direction.NONE);
		piece.setImage();
		assertEquals(1, piece.imageIndex(), "stopping keeps the last image");
	}

	// ------------------------------------------------------------------
	// Type B: all four directions
	// ------------------------------------------------------------------

	@Test
	void typeB_allowedDirectionsAreAllFour() {
		TestSupport.ProbeB piece = new TestSupport.ProbeB(100, 200);
		assertEquals(setOf(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT),
				setOf(piece.allowedDirections()));
	}

	@Test
	void typeB_movesInAllFourDirections() {
		TestSupport.ProbeB piece = new TestSupport.ProbeB(100, 200);

		piece.setDirection(Direction.UP);
		piece.move(canvas());
		assertEquals(195, piece.getY());

		piece.setDirection(Direction.DOWN);
		piece.move(canvas());
		assertEquals(200, piece.getY());

		piece.setDirection(Direction.LEFT);
		piece.move(canvas());
		assertEquals(95, piece.getX());

		piece.setDirection(Direction.RIGHT);
		piece.move(canvas());
		assertEquals(100, piece.getX());
	}

	@Test
	void typeB_stopsAtLeftAndRightWalls() {
		TestSupport.ProbeB piece = new TestSupport.ProbeB(100, 200);
		int iconW = piece.getCurrentImage().getIconWidth();
		int canvasW = (int) canvas().getSize().getWidth();

		moveRepeatedly(piece, canvas(), Direction.LEFT, 200);
		assertEquals(0, piece.getX());

		moveRepeatedly(piece, canvas(), Direction.RIGHT, 300);
		assertEquals(canvasW - iconW, piece.getX());
	}

	@Test
	void typeB_setImage() {
		TestSupport.ProbeB piece = new TestSupport.ProbeB(0, 0);
		// { direction, expected image index }
		int[][] expected = {
				{ Direction.UP, 0 },
				{ Direction.DOWN, 1 },
				{ Direction.LEFT, 3 },
				{ Direction.RIGHT, 2 } };

		for (int[] e : expected) {
			piece.setDirection(e[0]);
			piece.setImage();
			assertEquals(e[1], piece.imageIndex());
		}
	}

	// ------------------------------------------------------------------
	// Type C: left / right only
	// ------------------------------------------------------------------

	@Test
	void typeC_allowedDirectionsAreLeftAndRight() {
		TestSupport.ProbeC piece = new TestSupport.ProbeC(150, 350);
		assertEquals(setOf(Direction.LEFT, Direction.RIGHT), setOf(piece.allowedDirections()));
	}

	@Test
	void typeC_movesLeftAndRightByVelocity() {
		TestSupport.ProbeC piece = new TestSupport.ProbeC(150, 350);

		piece.setDirection(Direction.LEFT);
		piece.move(canvas());
		assertEquals(145, piece.getX());

		piece.setDirection(Direction.RIGHT);
		piece.move(canvas());
		assertEquals(150, piece.getX());
		assertEquals(350, piece.getY());
	}

	@Test
	void typeC_stopsAtLeftAndRightWalls() {
		TestSupport.ProbeC piece = new TestSupport.ProbeC(150, 350);
		int iconW = piece.getCurrentImage().getIconWidth();
		int canvasW = (int) canvas().getSize().getWidth();

		moveRepeatedly(piece, canvas(), Direction.LEFT, 200);
		assertEquals(0, piece.getX());

		moveRepeatedly(piece, canvas(), Direction.RIGHT, 300);
		assertEquals(canvasW - iconW, piece.getX());
	}

	@Test
	void typeC_ignoresUpAndDown() {
		TestSupport.ProbeC piece = new TestSupport.ProbeC(150, 350);

		moveRepeatedly(piece, canvas(), Direction.UP, 5);
		moveRepeatedly(piece, canvas(), Direction.DOWN, 5);

		assertEquals(150, piece.getX());
		assertEquals(350, piece.getY());
	}

	@Test
	void typeC_setImage() {
		TestSupport.ProbeC piece = new TestSupport.ProbeC(0, 0);

		piece.setDirection(Direction.RIGHT);
		piece.setImage();
		assertEquals(0, piece.imageIndex());

		piece.setDirection(Direction.LEFT);
		piece.setImage();
		assertEquals(1, piece.imageIndex());
	}

	// ------------------------------------------------------------------
	// Type D: only moves when steered (movement and images are in TestGameObject)
	// ------------------------------------------------------------------

	@Test
	void typeD_hasNoAutoMoveDirections() {
		TestSupport.ProbeD piece = new TestSupport.ProbeD(300, 500);
		assertEquals(setOf(Direction.NONE), setOf(piece.allowedDirections()));
	}

	@Test
	void typeD_staysPutWhenNotSelected() {
		TestSupport.ProbeD piece = new TestSupport.ProbeD(300, 400);

		for (int i = 0; i < 10; i++) {
			piece.autoMove(canvas());
		}

		assertEquals(300, piece.getX());
		assertEquals(400, piece.getY());
	}
}