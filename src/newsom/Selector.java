package newsom;
import java.util.List;

public class Selector {
	private final List<GameObject> objects;
	private int selectedIndex = -1;

	public Selector(List<GameObject> objects) {
		this.objects = objects;
		syncSelection();
	}

	// Selects the first object
	public final void syncSelection() {
		if (selectedIndex < 0 && !objects.isEmpty()) {
			selectedIndex = 0;
			objects.get(0).setSelected(true);
		}
	}

	// When user presses TAB, selects the next object
	public void selectNext() {
		if (objects.isEmpty()) {
			return;
		}
		objects.get(selectedIndex).setSelected(false); // returns to its original behavior
		selectedIndex = (selectedIndex + 1) % objects.size();
		objects.get(selectedIndex).setSelected(true);
	}

	// Returns the selected object
	public GameObject getSelected() {
		return selectedIndex < 0 ? null : objects.get(selectedIndex);
	}

	// Steers the selected object
	public void steerSelected(int direction) {
		GameObject selected = getSelected();
		if (selected != null) {
			selected.setDirection(direction);
		}
	}

	// Stop selected object when the user lets go of a key
	public void releaseSelected() {
		steerSelected(Direction.NONE);
	}
}
