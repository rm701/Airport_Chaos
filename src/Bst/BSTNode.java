package Bst;

import java.time.LocalDateTime;

public class BSTNode {
	LocalDateTime endTime;
	Flight flight;
	BSTNode left;
	BSTNode right;
	
	public BSTNode (Flight f) {
		endTime= f.getEndTime();
		flight= f;
		left= null;
		right= null;
	}
}
