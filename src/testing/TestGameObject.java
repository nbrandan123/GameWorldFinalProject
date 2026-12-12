package testing;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;

import javax.swing.Icon;
import javax.swing.JPanel;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import newsom.Canvas;
import newsom.Direction;

class TestGameObject {

	private Canvas canvas; // created lazily: only tests that call move/autoMove need one

	@AfterEach
	void tearDown() {
		TestSupport.closeWindows();
	}

	private Canvas canvas() {
		if (canvas == null) {
			canvas = TestSupport.newCanvas(400, 300);
		}
		return canvas;
	}

	private static Set<Integer> asSet(int[] values) {
		Set<Integer> set = new HashSet<Integer>();
		for (int v : values) {
			set.add(v);
		}
		return set;
	}

	// ------------------------------------------------------------------
	// constructor
	// ------------------------------------------------------------------

	@Test
	void testGameObject() {
		TestSupport.RecordingObject obj = new TestSupport.RecordingObject(30, 40);

		assertEquals(30, obj.getX());
		assertEquals(40, obj.getY());
		assertEquals(5, obj.getVelocity());
		assertEquals(Direction.NONE, obj.getDirection());
		assertFalse(obj.isSelected());
		assertEquals(0, obj.imageIndex());
	}

	// ------------------------------------------------------------------
	// draw
	// ------------------------------------------------------------------

	@Test
	void testDraw() {
		TestSupport.RecordingObject obj = new TestSupport.RecordingObject(10, 10); // 20x20 icon
		BufferedImage image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
		Graphics g = image.createGraphics();
		try {
			obj.draw(new JPanel(), g);
		} finally {
			g.dispose();
		}

		assertEquals(1, obj.icon.paints.get());
		assertEquals(10, obj.icon.lastX);
		assertEquals(10, obj.icon.lastY);
		assertEquals(0, image.getRGB(8, 8), "an unselected piece gets no highlight");
	}

	@Test
	void testDrawSelectedHasRedOutline() {
		TestSupport.RecordingObject obj = new TestSupport.RecordingObject(10, 10); // 20x20 icon
		obj.setSelected(true);
		BufferedImage image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
		Graphics g = image.createGraphics();
		try {
			obj.draw(new JPanel(), g);
		} finally {
			g.dispose();
		}

		// outline is drawRect(x - 2, y - 2, w + 4, h + 4) => corners at (8,8) and (32,32)
		assertEquals(Color.RED.getRGB(), image.getRGB(8, 8));
		assertEquals(Color.RED.getRGB(), image.getRGB(32, 32));
	}

	// ------------------------------------------------------------------
	// getAllowedDirections / autoMove
	// ------------------------------------------------------------------

	@Test
	void testGetAllowedDirections() {
		TestSupport.RecordingObject obj = new TestSupport.RecordingObject(0, 0);

		Set<Integer> expected = new HashSet<Integer>();
		expected.add(Direction.UP);
		expected.add(Direction.DOWN);
		expected.add(Direction.LEFT);
		expected.add(Direction.RIGHT);

		assertEquals(4, obj.allowedDirections().length);
		assertEquals(expected, asSet(obj.allowedDirections()));
	}

	@Test
	void testAutoMove() {
		TestSupport.SimpleMover obj = new TestSupport.SimpleMover(100, 100, Direction.RIGHT, Direction.DOWN);

		obj.autoMove(canvas());

		assertEquals(Direction.RIGHT, obj.getDirection(), "starts with the first allowed direction");
		assertEquals(105, obj.getX());
		assertEquals(100, obj.getY());
	}

	@Test
	void testAutoMoveTurnsToNextDirectionAtWall() {
		// canvas is 400 wide and the icon is 10 wide, so the right wall stops x at 390
		TestSupport.SimpleMover obj = new TestSupport.SimpleMover(380, 100, Direction.RIGHT, Direction.DOWN);

		obj.autoMove(canvas()); // 385
		obj.autoMove(canvas()); // 390
		assertEquals(390, obj.getX());

		obj.autoMove(canvas()); // blocked: turn, no movement this tick
		assertEquals(390, obj.getX());
		assertEquals(100, obj.getY());
		assertEquals(Direction.DOWN, obj.getDirection());

		obj.autoMove(canvas()); // now heading down
		assertEquals(390, obj.getX());
		assertEquals(105, obj.getY());
	}

	@Test
	void testAutoMoveBouncesBetweenTwoDirections() {
		TestSupport.SimpleMover obj = new TestSupport.SimpleMover(0, 5, Direction.UP, Direction.DOWN);

		obj.autoMove(canvas()); // up to the top wall
		assertEquals(0, obj.getY());

		obj.autoMove(canvas()); // blocked: reverses
		assertEquals(0, obj.getY());
		assertEquals(Direction.DOWN, obj.getDirection());

		obj.autoMove(canvas());
		assertEquals(5, obj.getY());
	}

	@Test
	void testAutoMoveResumesHeadingAfterBeingSelected() {
		TestSupport.SimpleMover obj = new TestSupport.SimpleMover(380, 100, Direction.RIGHT, Direction.DOWN);
		obj.autoMove(canvas());
		obj.autoMove(canvas());
		obj.autoMove(canvas()); // now heading DOWN

		obj.setSelected(true); // user takes over (clears direction)
		obj.setSelected(false); // and tabs away again
		obj.autoMove(canvas());

		assertEquals(Direction.DOWN, obj.getDirection());
		assertEquals(390, obj.getX());
		assertEquals(105, obj.getY());
	}

	@Test
	void testAutoMoveWithSingleAllowedDirectionDoesNotCrash() {
		TestSupport.SimpleMover obj = new TestSupport.SimpleMover(10, 0, Direction.UP);

		assertDoesNotThrow(() -> {
			obj.autoMove(canvas());
			obj.autoMove(canvas());
		});
		assertEquals(0, obj.getY());
		assertEquals(Direction.UP, obj.getDirection());
	}

	// ------------------------------------------------------------------
	// selection
	// ------------------------------------------------------------------

	@Test
	void testIsSelected() {
		TestSupport.RecordingObject obj = new TestSupport.RecordingObject(0, 0);

		assertFalse(obj.isSelected());
		obj.setSelected(true);
		assertTrue(obj.isSelected());
	}

	@Test
	void testSetSelected() {
		TestSupport.RecordingObject obj = new TestSupport.RecordingObject(0, 0);

		obj.setSelected(true);
		assertTrue(obj.isSelected());
		obj.setSelected(false);
		assertFalse(obj.isSelected());
	}

	@Test
	void testSetSelectedClearsDirection() {
		TestSupport.RecordingObject obj = new TestSupport.RecordingObject(0, 0);

		obj.setDirection(Direction.UP);
		obj.setSelected(true);
		assertEquals(Direction.NONE, obj.getDirection());

		obj.setDirection(Direction.LEFT);
		obj.setSelected(false);
		assertEquals(Direction.NONE, obj.getDirection());
	}

	// ------------------------------------------------------------------
	// getters and setters
	// ------------------------------------------------------------------

	@Test
	void testGetX() {
		assertEquals(7, new TestSupport.RecordingObject(7, 9).getX());
	}

	@Test
	void testSetX() {
		TestSupport.RecordingObject obj = new TestSupport.RecordingObject(0, 0);
		obj.setX(123);
		assertEquals(123, obj.getX());
	}

	@Test
	void testGetY() {
		assertEquals(9, new TestSupport.RecordingObject(7, 9).getY());
	}

	@Test
	void testSetY() {
		TestSupport.RecordingObject obj = new TestSupport.RecordingObject(0, 0);
		obj.setY(321);
		assertEquals(321, obj.getY());
	}

	@Test
	void testSetVelocity() {
		TestSupport.RecordingObject obj = new TestSupport.RecordingObject(0, 0);
		obj.setVelocity(12);
		assertEquals(12, obj.getVelocity());
	}

	@Test
	void testGetVelocity() {
		assertEquals(5, new TestSupport.RecordingObject(0, 0).getVelocity());
	}

	@Test
	void testGetDirection() {
		assertEquals(Direction.NONE, new TestSupport.RecordingObject(0, 0).getDirection());
	}

	@Test
	void testSetDirection() {
		TestSupport.RecordingObject obj = new TestSupport.RecordingObject(0, 0);
		obj.setDirection(Direction.RIGHT);
		assertEquals(Direction.RIGHT, obj.getDirection());
	}

	@Test
	void testGetCurrentImage() {
		TestSupport.RecordingObject obj = new TestSupport.RecordingObject(0, 0);
		Icon other = new TestSupport.FixedIcon(5, 5);
		obj.addImage(other);

		assertSame(obj.icon, obj.getCurrentImage());
		obj.showImage(1);
		assertSame(other, obj.getCurrentImage());
	}

	// ------------------------------------------------------------------
	// abstract methods, exercised through a real subclass (Type_D: all 4 directions)
	// ------------------------------------------------------------------

	@Test
	void testMove() {
		Canvas c = canvas();
		TestSupport.ProbeD piece = new TestSupport.ProbeD(100, 100);

		piece.setDirection(Direction.NONE);
		piece.move(c);
		assertEquals(100, piece.getX());
		assertEquals(100, piece.getY());

		piece.setDirection(Direction.UP);
		piece.move(c);
		assertEquals(95, piece.getY());

		piece.setDirection(Direction.DOWN);
		piece.move(c);
		assertEquals(100, piece.getY());

		piece.setDirection(Direction.LEFT);
		piece.move(c);
		assertEquals(95, piece.getX());

		piece.setDirection(Direction.RIGHT);
		piece.move(c);
		assertEquals(100, piece.getX());
	}

	@Test
	void testMoveUsesVelocity() {
		TestSupport.ProbeD piece = new TestSupport.ProbeD(100, 100);
		piece.setVelocity(10);
		piece.setDirection(Direction.UP);

		piece.move(canvas());

		assertEquals(90, piece.getY());
	}

	@Test
	void testMoveStopsAtCanvasEdges() {
		Canvas c = canvas();
		int canvasW = (int) c.getSize().getWidth();
		int canvasH = (int) c.getSize().getHeight();
		TestSupport.ProbeD piece = new TestSupport.ProbeD(100, 100);
		int iconW = piece.getCurrentImage().getIconWidth();
		int iconH = piece.getCurrentImage().getIconHeight();

		piece.setDirection(Direction.UP);
		for (int i = 0; i < 200; i++) {
			piece.move(c);
		}
		assertEquals(0, piece.getY());

		piece.setDirection(Direction.LEFT);
		for (int i = 0; i < 200; i++) {
			piece.move(c);
		}
		assertEquals(0, piece.getX());

		piece.setDirection(Direction.DOWN);
		for (int i = 0; i < 200; i++) {
			piece.move(c);
		}
		assertEquals(canvasH - iconH, piece.getY());

		piece.setDirection(Direction.RIGHT);
		for (int i = 0; i < 200; i++) {
			piece.move(c);
		}
		assertEquals(canvasW - iconW, piece.getX());
	}

	@Test
	void testSetImage() {
		TestSupport.ProbeD piece = new TestSupport.ProbeD(0, 0);

		piece.setDirection(Direction.UP);
		piece.setImage();
		assertEquals(0, piece.imageIndex());

		piece.setDirection(Direction.DOWN);
		piece.setImage();
		assertEquals(1, piece.imageIndex());

		piece.setDirection(Direction.LEFT);
		piece.setImage();
		assertEquals(3, piece.imageIndex());

		piece.setDirection(Direction.RIGHT);
		piece.setImage();
		assertEquals(2, piece.imageIndex());
	}

	@Test
	void testSetImageKeepsLastImageWhenStopped() {
		TestSupport.ProbeD piece = new TestSupport.ProbeD(0, 0);
		piece.setDirection(Direction.LEFT);
		piece.setImage();

		piece.setDirection(Direction.NONE);
		piece.setImage();

		assertEquals(3, piece.imageIndex());
	}
}