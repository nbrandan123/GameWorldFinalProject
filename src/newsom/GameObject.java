package newsom;
import java.awt.Component;
import java.awt.Graphics;
import java.util.List;
import javax.swing.Icon;

public abstract class GameObject {
	//EACH GAME OBJECT HAS AN X,Y LOCATION, VELOCITY, AND A DIRECTION

	private int x;
	private int y;
	private int velocity;
	private int direction;
	private boolean selected = false;
	private int autoIndex = 0;

	//EACH GAME OBJECT CAN HAVE A COLLECTION OF IMAGES
	protected List<Icon> imageList;
	protected int currentImage; 

	public GameObject(int x, int y) {
		this.x = x;
		this.y = y;
		velocity = 5;
		currentImage = 0;
	}

	public void draw(Component c, Graphics g) {
	    Icon icon = imageList.get(currentImage);
	    icon.paintIcon(c, g, x, y);
	    if (selected) {
	        g.setColor(java.awt.Color.RED);
	        g.drawRect(x - 2, y - 2, icon.getIconWidth() + 4, icon.getIconHeight() + 4);
	    }
	}
	
	// MOVEMENT METHODS
	protected int[] getAllowedDirections() {
	    return new int[] { Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.LEFT };
	}
	
	public void autoMove(Canvas c) {
	    int[] allowed = getAllowedDirections();
	    setDirection(allowed[autoIndex]);

	    int oldX = getX();
	    int oldY = getY();
	    move(c);

	    if (getX() == oldX && getY() == oldY) {            // hit a wall
	        autoIndex = (autoIndex + 1) % allowed.length;
	        setDirection(allowed[autoIndex]);
	    }
	}
	
	// SELECTORS
	
	public boolean isSelected() {
		return selected;
	}

	public void setSelected(boolean selected) {
		this.selected = selected;
		this.direction = Direction.NONE; // clear any stale input or heading on every switch
	}

	// SETTERS AND GETTERS

	public int getX() {
		return x;
	}

	public void setX(int x) {
		this.x = x;
	}

	public int getY() {
		return y;
	}

	public void setY(int y) {
		this.y = y;
	}

	public void setVelocity(int velocity) {
		this.velocity = velocity;
	}

	public int getVelocity() {
		return velocity;
	}

	public int getDirection() {
		return direction;
	}

	public void setDirection(int direction) {
		this.direction = direction;
	}

	public Icon getCurrentImage() {
		return imageList.get(currentImage);
	}
	
	//ABSTRACT METHODS
	public abstract void move(Canvas c);
	public abstract void setImage();

}
