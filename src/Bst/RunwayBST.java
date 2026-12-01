package Bst;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Stack;

public class RunwayBST {
	private BSTNode root;
	String runwayID;
	
	public BSTNode getRoot() {return root;}
	public String getRunwayID () {return runwayID;}
	
	public RunwayBST (String id) {
		root= null;
		runwayID= id;
	}
	
	private static int compareTimes (Flight a, Flight b) {
		if (a.getStartTime().isBefore(b.getStartTime()))
			return -1;
		else if (a.getStartTime().isAfter(b.getStartTime()))
			return 1;
		else
			return 0;
	}
	
	private static int compareFlights (Flight a, Flight b) {
		int comparison= compareTimes(a, b);
	    if (comparison != 0)
	        return comparison;
		else {
			comparison= a.getFlightID().compareTo(b.getFlightID());
		    if (comparison<0)
		        return -1;
		    else if (comparison>0)
		        return 1;
		    else
		        return 0;
		}
	}
	
	public boolean checkConflict (Flight f) {
		//true means overlapping flights
		//false means non-overlapping flights
		
		BSTNode pred= null;
		BSTNode suc= null;
		BSTNode current= root;
		
		//to get the last flight starting right before f and the first flight starting right after f
		while (current != null) {
			trace("Visiting " + current.flight.getFlightID());
			int res= compareTimes(current.flight, f);
			if (res == -1) {
				pred= current;
				current= current.right;
			}
			else if (res == 1) {
				suc= current;
				current= current.left;
			}
			else
				return true; //same times
		}
		
		trace("Predecessor: " + (pred == null ? "none" : pred.flight.getFlightID()));
        trace("Successor: " + (suc == null ? "none" : suc.flight.getFlightID()));
        
		//after we found pred and suc we want to check if there is an overlap
		if (pred != null && pred.endTime.isAfter(f.getStartTime()))
				return true;
		
		if (suc != null && f.getEndTime().isAfter(suc.flight.getStartTime()))
				return true;
		
		return false; //both conditions are satisfied and none of the pred/suc caused a conflict
		
	}
	
	public boolean insert (Flight f) {
		if (f == null || f.getStartTime() == null || f.getEndTime() == null
				|| f.getStartTime().isBefore(f.getEndTime()) == false) //invalid flight
			return false;
		
		boolean flag= checkConflict (f);
		if (flag == false) { //no conflict -> we can insert f
			BSTNode parent= null;
			BSTNode current= root;
			while (current != null) {
				trace("Visiting " + current.flight.getFlightID());
				parent= current;
				int res= compareFlights(f,current.flight);
				if(res==-1)
					current= current.left;
				else if (res == 1)
					current= current.right;
				else
					return false;
			}
			if (parent==null)
				root= new BSTNode (f);
			else {
				int res= compareFlights(f,parent.flight);
				if (res==-1)
					parent.left= new BSTNode(f);
				else
					parent.right= new BSTNode(f);
			}
			return true;
		}
		else
			return false;
	}
	
	public BSTNode search (Flight f) {
		BSTNode current= root;
		while (current != null) {
			trace("Visiting " + current.flight.getFlightID());
			int compare= compareFlights(f,current.flight);
			if (compare == 0)
				return current;
			else if (compare == -1)
				current= current.left;
			else
				current= current.right;
		}
		return null;
	}
	
	public BSTNode successor (BSTNode node) {
	    if (node == null)
	        return null;

	    if (node.right != null) {
	        BSTNode current= node.right;
	        while (current.left != null)
	            current= current.left;
	        return current;
	    }

	    BSTNode suc= null;
	    BSTNode current= root;
	    while (current != null) {
	    	trace("Visiting " + current.flight.getFlightID());
	        int res= compareFlights(node.flight, current.flight);
	        if (res == -1) {
	            suc= current;
	            current= current.left;
	        }
	        else if (res == 1)
	            current= current.right;
	        else
	            break;
	    }
	    return suc;
	}
	
	public BSTNode predecessor (BSTNode node) {
	    if (node == null)
	        return null;

	    if (node.left != null) {
	        BSTNode current= node.left;
	        while (current.right != null)
	            current= current.right;
	        return current;
	    }

	    BSTNode pred= null;
	    BSTNode current= root;
	    while (current != null) {
	    	trace("Visiting " + current.flight.getFlightID());
	        int res= compareFlights(node.flight, current.flight);
	        if (res == 1) {
	            pred= current;
	            current= current.right;
	        }
	        else if (res == -1)
	            current= current.left;
	        else
	            break;
	    }
	    return pred;
	}
	
	public boolean delete (Flight f) {
	    BSTNode parent = null;
	    BSTNode current = root;

	    // Search for the node to delete
	    while (current != null) {
	    	trace("Visiting " + current.flight.getFlightID());
	        int res= compareFlights(f, current.flight);
	        if (res == 0)
	            break;

	        parent= current;
	        if (res == -1)
	            current = current.left;
	        else
	            current = current.right;
	    }

	    // Flight was not found
	    if (current == null)
	        return false;

	    // Case 2: two children
	    if (current.left != null && current.right != null) {
	        BSTNode suc= successor(current);
	        trace("Successor: " + suc.flight.getFlightID());
	        parent= current;
	        BSTNode temp= current.right;

	        // Find the parent of the successor
	        while (temp != suc) {
	            parent = temp;
	            temp = temp.left;
	        }

	        // Copy the successor's data
	        current.flight = suc.flight;
	        current.endTime = suc.endTime;

	        // The successor is now the node to remove
	        current = suc;
	    }

	    // Case 0 or Case 1
	    BSTNode child;
	    if (current.left != null)
	        child = current.left;
	    else
	        child = current.right;

	    // If the node to remove is the root
	    if (parent == null)
	        root = child;
	    else if (parent.left == current)
	        parent.left = child;
	    else
	        parent.right = child;

	    return true;
	}
	
	public ArrayList<Flight> inorder() {
        ArrayList<Flight> list = new ArrayList<Flight>();
        Stack<BSTNode> stack = new Stack<BSTNode>();
        BSTNode current = root;
        while (current != null || !stack.isEmpty()) {
            while (current != null) {
                stack.push(current);
                current = current.left;
            }
            current = stack.pop();
            list.add(current.flight);
            current = current.right;
        }
        return list;
    }
	
	//all flights on this runway that overlap [start, end)
	public ArrayList<Flight> findConflicts(LocalDateTime start, LocalDateTime end) {
	    ArrayList<Flight> list = new ArrayList<Flight>();
	    
	    if (start.isBefore(end) == false) //invalid input
	        return list;

	    Stack<BSTNode> stack = new Stack<BSTNode>();
	    BSTNode current = root;

	    while (current != null || stack.isEmpty() == false) {
	        while (current != null) {
	        	trace("Visiting " + current.flight.getFlightID());
	            if (current.endTime.isAfter(start) == false)
	                current = current.right;
	            else {
	                stack.push(current);
	                current = current.left;
	            }
	        }

	        if (stack.isEmpty())
	            break;

	        current = stack.pop();

	        if (current.flight.getStartTime().isBefore(end) == false)
	            break;

	        list.add(current.flight);
	        current = current.right;
	    }

	    return list;
	}

	//all flights on this runway whose START is in [t1, t2)
	public ArrayList<Flight> getFlightsStartingIn(LocalDateTime t1, LocalDateTime t2) {
	    ArrayList<Flight> list = new ArrayList<Flight>();
	    
	    if (t1.isBefore(t2) == false)
	        return list;

	    Stack<BSTNode> stack = new Stack<BSTNode>();
	    BSTNode current = root;
	    while (current != null || stack.isEmpty() == false) {
	        while (current != null) {
	        	trace("Visiting " + current.flight.getFlightID());
	            if (current.flight.getStartTime().isBefore(t1))
	                current = current.right;
	            else {
	                stack.push(current);
	                current = current.left;
	            }
	        }

	        if (stack.isEmpty())
	            break;

	        current = stack.pop();

	        if (current.flight.getStartTime().isBefore(t2) == false)
	            break;

	        list.add(current.flight);
	        current = current.right;
	    }

	    return list;
	}
	
	private void trace(String message) {
	    if (Trace.enabled)
	        System.out.println("BST [" + runwayID + "]: " + message);
	}
	
	public int size() { return inorder().size(); }
	
    public int height() {
        if (root == null) 
        	return -1;
        ArrayList<BSTNode> level = new ArrayList<BSTNode>();
        level.add(root);
        int h = -1;
        while (!level.isEmpty()) {
            ArrayList<BSTNode> next = new ArrayList<BSTNode>();
            for (BSTNode x : level) {
                if (x.left != null) 
                	next.add(x.left);
                if (x.right != null) 
                	next.add(x.right);
            }
            level = next;
            h++;
        }
        return h;
    }
    
    public boolean validate() {
        Stack<BSTNode> stack = new Stack<BSTNode>();
        BSTNode current = root;
        Flight previous = null;
        while (current != null || !stack.isEmpty()) {
            while (current != null) {
                stack.push(current);
                current = current.left;
            }
            current = stack.pop();
            Flight f = current.flight;
            if (f == null || f.getStartTime() == null || f.getEndTime() == null || !f.getStartTime().isBefore(f.getEndTime()) || !f.getEndTime().equals(current.endTime) || !runwayID.equals(f.getRunway()) || "CANCELLED".equalsIgnoreCase(f.getStatus())) return false;
            if (previous != null && (compareFlights(previous, f) >= 0 || previous.getEndTime().isAfter(f.getStartTime()))) return false;
            previous = f;
            current = current.right;
        }
        return true;
    }
    
    public boolean hasConflict(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !start.isBefore(end)) 
        	return false;
        BSTNode current = root;
        while (current != null) {
            trace("Checking " + current.flight.getFlightID());
            if (!current.endTime.isAfter(start)) 
            	current = current.right;
            else if (!current.flight.getStartTime().isBefore(end)) 
            	current = current.left;
            else 
            	return true;
        }
        return false;
    }
    
    public LocalDateTime earliestFreeStart(LocalDateTime start, Duration duration, LocalDateTime latestStart) {
        if (start == null || duration == null || latestStart == null || duration.isZero() || duration.isNegative()) return null;
        LocalDateTime candidate = start;
        while (!candidate.isAfter(latestStart)) {
            if (!hasConflict(candidate, candidate.plus(duration))) 
            	return candidate;
            candidate = candidate.plusMinutes(5);
        }
        return null;
    }
	
}

