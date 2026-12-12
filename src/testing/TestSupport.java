package testing;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.util.LinkedList;
import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.Icon;

import org.junit.jupiter.api.Assumptions;

import newsom.Canvas;
import newsom.Direction;
import newsom.GameObject;
import newsom.Type_A_GameObject;
import newsom.Type_B_GameObject;
import newsom.Type_C_GameObject;
import newsom.Type_D_GameObject;


/**
 * Shared helpers for the test classes.
 *
 * Canvas opens a JFrame in its constructor, so any test that needs a Canvas is
 * skipped (not failed) when the machine has no display.
 */
final class TestSupport {
	
	/** Probes expose protected members of the real pieces to tests in this package. */
	static class ProbeA extends Type_A_GameObject {
	    ProbeA(int x, int y) { super(x, y); }
	    int imageIndex()          { return currentImage; }
	    int[] allowedDirections() { return getAllowedDirections(); }
	}

	static class ProbeB extends Type_B_GameObject {
	    ProbeB(int x, int y) { super(x, y); }
	    int imageIndex()          { return currentImage; }
	    int[] allowedDirections() { return getAllowedDirections(); }
	}

	static class ProbeC extends Type_C_GameObject {
	    ProbeC(int x, int y) { super(x, y); }
	    int imageIndex()          { return currentImage; }
	    int[] allowedDirections() { return getAllowedDirections(); }
	}

	static class ProbeD extends Type_D_GameObject {
	    ProbeD(int x, int y) { super(x, y); }
	    int imageIndex()          { return currentImage; }
	    int[] allowedDirections() { return getAllowedDirections(); }
	}

	private TestSupport() {
	}

	/** Skips the calling test when there is no display. */
	static void requireDisplay() {
		Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(),
				"needs a display: Canvas creates a JFrame");
	}

	/** A Canvas whose getSize() is fixed, so movement/clamping math is predictable. */
	static Canvas newCanvas(final int width, final int height) {
		requireDisplay();
		return new Canvas() {
			@Override
			public Dimension getSize() {
				return new Dimension(width, height);
			}
		};
	}

	/** Closes every window the tests opened. Call from @AfterEach. */
	static void closeWindows() {
		for (Window w : Window.getWindows()) {
			w.dispose();
		}
	}

	/** An icon with a fixed size that records how it was painted. */
	static class FixedIcon implements Icon {
		private final int width;
		private final int height;
		final AtomicInteger paints = new AtomicInteger();
		volatile int lastX = Integer.MIN_VALUE;
		volatile int lastY = Integer.MIN_VALUE;

		FixedIcon(int width, int height) {
			this.width = width;
			this.height = height;
		}

		public void paintIcon(Component c, Graphics g, int x, int y) {
			paints.incrementAndGet();
			lastX = x;
			lastY = y;
		}

		public int getIconWidth() {
			return width;
		}

		public int getIconHeight() {
			return height;
		}
	}

	/**
	 * A piece that never moves by itself and just counts how often the game loop
	 * called it. Counters are atomic because Canvas's Swing timer calls in from
	 * another thread.
	 */
	static class RecordingObject extends GameObject {
		final AtomicInteger moves = new AtomicInteger();
		final AtomicInteger autoMoves = new AtomicInteger();
		final AtomicInteger images = new AtomicInteger();
		final FixedIcon icon = new FixedIcon(20, 20);
		
		int imageIndex()          { return currentImage; }
		int[] allowedDirections() { return getAllowedDirections(); }
		void addImage(Icon icon)  { imageList.add(icon); }
		void showImage(int index) { currentImage = index; }

		RecordingObject(int x, int y) {
			super(x, y);
			imageList = new LinkedList<Icon>();
			imageList.add(icon);
		}

		@Override
		public void move(Canvas c) {
			moves.incrementAndGet();
		}

		@Override
		public void autoMove(Canvas c) {
			autoMoves.incrementAndGet();
		}

		@Override
		public void setImage() {
			images.incrementAndGet();
		}
	}

	/**
	 * A piece with simple, known movement (10x10 icon, clamped to the canvas) and
	 * a configurable list of allowed directions. Uses GameObject's real autoMove.
	 */
	static class SimpleMover extends GameObject {
		static final int SIZE = 10;
		private final int[] allowed;

		SimpleMover(int x, int y, int... allowed) {
			super(x, y);
			this.allowed = allowed;
			imageList = new LinkedList<Icon>();
			imageList.add(new FixedIcon(SIZE, SIZE));
		}

		@Override
		protected int[] getAllowedDirections() {
			return allowed;
		}

		@Override
		public void move(Canvas c) {
			int w = (int) c.getSize().getWidth();
			int h = (int) c.getSize().getHeight();
			switch (getDirection()) {
			case Direction.UP:
				setY(Math.max(0, getY() - getVelocity()));
				break;
			case Direction.DOWN:
				setY(Math.min(h - SIZE, getY() + getVelocity()));
				break;
			case Direction.LEFT:
				setX(Math.max(0, getX() - getVelocity()));
				break;
			case Direction.RIGHT:
				setX(Math.min(w - SIZE, getX() + getVelocity()));
				break;
			default:
				break;
			}
		}

		@Override
		public void setImage() {
		}
	}
}
