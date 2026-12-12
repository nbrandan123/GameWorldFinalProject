package newsom;
import java.awt.event.KeyEvent;
import java.util.LinkedList;

import javax.swing.Icon;
import javax.swing.ImageIcon;

public class Type_C_GameObject extends GameObject {

	public Type_C_GameObject(int x, int y) {
	    super(x, y);
	    setDirection(Direction.NONE);
	    
	    imageList = new LinkedList<Icon>();
	    imageList.add(new ImageIcon("images/Type_C_Left.png"));
	    imageList.add(new ImageIcon("images/Type_C_Right.png"));
	    
	  }

	  public void move(Canvas c) {
	    Icon icon = getCurrentImage();

	    int  iconWidth    = icon.getIconWidth();
	    int  canvasWidth  = (int)c.getSize().getWidth();
	    
	    //MOVE PINK GAME OBJECT
	    switch (getDirection()) {
	      case Direction.RIGHT:
	        setX(getX() + getVelocity());
	        if (getX() + iconWidth > canvasWidth) {
	          setX((int)(canvasWidth - iconWidth));
	        }
	        break;
	      case Direction.LEFT:
	        setX(getX() - getVelocity());
	        if (getX() < 0) {
	          setX(0);
	        }
	        break;
		default:
			break;
	    }

	  }

	  //SPECIFY THE IMAGE TO DISPLAY
	  //   USED FOR ANIMATION
	  public void setImage() {
		    switch (getDirection()) {
		      case Direction.NONE:
		        break;
		      case Direction.LEFT:
		        currentImage = 1;
		        break;
		      case Direction.RIGHT:
		        currentImage = 0;
		        break;
		    }
		  }

	  public void keyTyped(KeyEvent e) {
	  }

	  
	  @Override
	  protected int[] getAllowedDirections() {
	      return new int[] { Direction.LEFT, Direction.RIGHT };
	  }
}
