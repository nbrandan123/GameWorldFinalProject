package newsom;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.Graphics;
import java.util.LinkedList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.Timer;

public class Canvas extends JComponent implements ActionListener, KeyListener {
	// DEFAULT SERIAL NUMBER
	private static final long serialVersionUID = 1L;

	private JFrame frame;
	private Timer gameLoopTimer;
	private final List<GameObject> gameObjectList = new LinkedList<GameObject>();;
	private final Selector selector = new Selector(gameObjectList);
	


	public Canvas() {
		// CREATE A WINDOW FOR THE APPLICATION
		frame = new JFrame("Animation Canvas");
		frame.setSize(800, 800);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.add(this);

		// CONSTRUCT A TIMER FOR GAME LOOP
		gameLoopTimer = new Timer(25, this);
		gameLoopTimer.start();
		
		// ADD GAME OBJECTS
		this.addGameObject(new Type_A_GameObject(500, 50));  // first = selected by default
		this.addGameObject(new Type_B_GameObject(100, 200));
		this.addGameObject(new Type_C_GameObject(150, 350));
		this.addGameObject(new Type_D_GameObject(300, 500));
		
		setFocusTraversalKeysEnabled(false);
		setFocusable(true);
	    addKeyListener(this);

		// MAKE THE WINDOW VISIBLE
		frame.setVisible(true);
		requestFocusInWindow();

	}
	
	/**
	 * Adds GameObjects to the List, which are latter added to the Canvas
	 */
	public synchronized void addGameObject(GameObject sprite) {
		gameObjectList.add(sprite);
		selector.syncSelection();
	}

	/**
	 * Draws the GameObject graphic onto the Canvas
	 */
	public synchronized void paint(Graphics g) {
		for (GameObject s : gameObjectList) {
			s.draw(this, g);
		}
	}
	
	
	// ****************************************************
	// Canvas must implement the inherited abstract method
	// ActionListener.actionPerformed(ActionEvent)
	public synchronized void actionPerformed(ActionEvent e) {
			updateWorld();
		    repaint();
	}
	
	private void updateWorld() {
	    for (GameObject object : gameObjectList) {
	        if (object.isSelected()) {
	            object.move(this);        // driven by the arrow keys
	        } else {
	            object.autoMove(this);    // drives itself
	        }
	        object.setImage();
	    }
	}


	
	
	// ****************************************************
	// Canvas must implement the inherited abstract methods
	// for KeyListener
	
	  public void keyTyped(KeyEvent e) {
	  }

	  public void keyPressed(KeyEvent e) {
		    switch (e.getKeyCode()) {
	        case KeyEvent.VK_UP:    steerSelected(Direction.UP);    break;
	        case KeyEvent.VK_DOWN:  steerSelected(Direction.DOWN);  break;
	        case KeyEvent.VK_LEFT:  steerSelected(Direction.LEFT);  break;
	        case KeyEvent.VK_RIGHT: steerSelected(Direction.RIGHT); break;
	    }
	  }

	  public void keyReleased(KeyEvent e) {
		    if (e.getKeyCode() == KeyEvent.VK_TAB) {
		        selectNext();
		    } else {
		        releaseSelected();            // stop when the arrow key is let go
		    }
		}

	  // ****************************************************
	  // Game movement and update methods
		public void update(Canvas bounds) {
			for (GameObject object : gameObjectList) {
				object.move(bounds);
				object.setImage();
			}
		}
		
		public void selectNext() {
			selector.syncSelection();
			selector.selectNext();
		}

		public void steerSelected(int direction) {
			selector.steerSelected(direction);
		}

		public void releaseSelected() {
			selector.releaseSelected();
		}
}
