package Bst;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class RunwayScheduler {
	ArrayList<RunwayBST> runways;
	FlightRegistry registry;   //change acc to rehams class name and methods and attributes later in the code
	private String lastError= "";

	public String getLastError () {return lastError;}
	
	public RunwayScheduler (FlightRegistry reg) {
		this.registry= reg;
		runways= new ArrayList<RunwayBST>();
		for (int i=1; i<=5; i++) {
			runways.add(new RunwayBST("R"+i));
		}
	}

	//find the tree of a runway
	public RunwayBST findRunway (String id) {
		for (int i= 0; i < runways.size(); i++) {
			if (runways.get(i).getRunwayID().equals(id)) //we are searching fot it in the runways list
				return runways.get(i);
		}
		return null;
	}
	
	private RunwayBST getOrCreateRunway (String id) {
	    RunwayBST bst= findRunway(id);
	    if (bst == null) {
	        bst = new RunwayBST(id);
	        runways.add(bst);
	    }
	    return bst;
	}
	
	public boolean addFlight (Flight f) {
		lastError= "";
		
		if (f == null) {
			lastError= "no flight given";
			return false;
		}
		
		if (f.getStartTime() == null || f.getEndTime() == null
				|| f.getStartTime().isBefore(f.getEndTime()) == false) {
			lastError= "invalid times: start must be before end";
			return false;
		}
		if (f.getStatus().equalsIgnoreCase("CANCELLED")) {
			lastError= "cannot schedule a CANCELLED flight";
			return false;
		}
		
		if (f.getFlightID() == null || !f.getFlightID().matches("[A-Za-z0-9]+") || f.getRunway() == null || !f.getRunway().matches("R[1-5]") || f.getPriority() < 1 || f.getPriority() > 3 || !("SCHEDULED".equals(f.getStatus()) || "DELAYED".equals(f.getStatus()))) {
			lastError= "invalid flight ID, runway, priority or status";
			return false;
		}
		
		if (registry.lookup(f.getFlightID()) != null) {
			lastError= "duplicate flight id " + f.getFlightID();
			return false;
		}

		RunwayBST bst = getOrCreateRunway(f.getRunway());
		if (bst.insert(f) == false) {
			lastError= "invalid times or time conflict on runway " + f.getRunway();
			return false;
		}
		
		//registry refused: undo the BST insert
		if (registry.insert(f) == false) {     //check registery method
			bst.delete(f);	
			lastError= "registry rejected " + f.getFlightID();
			return false;
		}
		return true;
	}
	
	public boolean cancelFlight (String id) {
		lastError= "";
		Flight f= registry.lookup(id);
		
		if (f == null) {
			lastError= "unknown flight " + id;
			return false;
		}
		if (f.getStatus().equals("CANCELLED")) {
			lastError= id + " is already CANCELLED";
			return false;
		}
		
		RunwayBST bst= findRunway(f.getRunway());
		if (bst == null) {
			lastError= "unknown runway " + f.getRunway();
			return false;
		}
		
		if (bst.delete(f) == false) { //remove from BST if it is possible and no error in deleting occurred and if there is error enter if
			lastError= id + " not found in runway " + f.getRunway() + " (registry and BST out of sync)";
			return false;
		}
		f.setStatus("CANCELLED");                 //record stays in the registry
		return true;
	}

	public boolean rescheduleFlight (String id, LocalDateTime newStart) {
		lastError= "";
		Flight f= registry.lookup(id);
		if (f == null) {
			lastError= "unknown flight " + id;
			return false;
		}
		if (f.getStatus().equals("CANCELLED")) {
			lastError= id + " is CANCELLED and cannot be rescheduled";
			return false;
		}
		
		if (newStart == null || newStart.isEqual(f.getStartTime()) == true) {	//invalid start time
			lastError= newStart + " is an invalid start time";
			return false;
		}
		
		RunwayBST bst= findRunway(f.getRunway());
		if (bst == null) {
			lastError= "unknown runway " + f.getRunway();
			return false;
		}
		
		LocalDateTime oldStart= f.getStartTime();
		LocalDateTime oldEnd= f.getEndTime();
		Duration d= Duration.between(oldStart, oldEnd);   //keep the same duration

		if (bst.delete(f) == false) {                     //delete BEFORE changing the times
			lastError= id + " not found in runway " + f.getRunway() + " (registry and BST out of sync)";
			return false;
		}
		
		f.setStartTime(newStart);
		f.setEndTime(newStart.plus(d));

		if (bst.insert(f) == false) {          //new slot has a conflict: put it back
			f.setStartTime(oldStart);
			f.setEndTime(oldEnd);
			if (!bst.insert(f)) 
				throw new IllegalStateException("Rollback failed");              
			lastError= "new slot conflicts with another flight on runway " + f.getRunway();
			return false;
		}
		f.setStatus("DELAYED");
		return true;
	}

	public ArrayList<Flight> listRunway (String runway) {
		lastError= "";
		RunwayBST bst= findRunway(runway);
		if (bst == null) {
			lastError= "unknown runway " + runway;
			return null;
		}
		return bst.inorder();
	}

	//returns the conflicting flights (empty list = no conflict)
	public ArrayList<Flight> checkRunwayConflict (String runway, LocalDateTime start, LocalDateTime end) {
		lastError= "";
		RunwayBST bst= findRunway(runway);
		if (bst == null) {
			lastError= "unknown runway " + runway;
			return null;
		}
		
		if (start == null || end == null || !start.isBefore(end)) {
            lastError = "invalid interval";
            return null;
        }
		
		return bst.findConflicts(start, end);
	}

	//flights on ALL runways whose START is in [t1, t2)  (MASS_CANCEL)
	public ArrayList<Flight> getFlightsInRange (LocalDateTime t1, LocalDateTime t2) {
		ArrayList<Flight> all= new ArrayList<Flight>();
		for (int i= 0; i < runways.size(); i++)
			all.addAll(runways.get(i).getFlightsStartingIn(t1, t2));
		return all;
	}

	//reset all trees for a fresh LOAD (the registry must be cleared too)
	public void clear () {
		runways= new ArrayList<RunwayBST>();
		for (int i=1; i<=5; i++) 
			runways.add(new RunwayBST("R"+i));
		registry.clear();
		lastError= "";
	}
	
	public void setTrace(boolean enabled) { Trace.enabled = enabled; }
    
	public ArrayList<RunwayBST> getRunways() { return new ArrayList<RunwayBST>(runways); }
    
	public ArrayList<Flight> getAllActiveFlights() {
        ArrayList<Flight> all = new ArrayList<Flight>();
        for (RunwayBST bst : runways) all.addAll(bst.inorder());
        return all;
    }
    
	public int getTotalActiveFlights() { return getAllActiveFlights().size(); }
    
	public void printStats() {
        for (RunwayBST bst : runways)
            System.out.println(bst.getRunwayID() + ": size=" + bst.size() + ", height=" + bst.height());
        System.out.println("Active flights: " + getTotalActiveFlights());
    }
    
	public LocalDateTime findEarliestSlot(String runway, LocalDateTime start, Duration duration, LocalDateTime latestStart) {
        if (runway == null || start == null || duration == null || latestStart == null || duration.isZero() || duration.isNegative() || start.isAfter(latestStart)) return null;
        RunwayBST bst = findRunway(runway);
        if (bst == null) return start;
        return bst.earliestFreeStart(start, duration, latestStart);
    }
    
	public int massCancel(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !start.isBefore(end)) return 0;
        int count = 0;
        for (Flight f : getFlightsInRange(start, end))
            if (cancelFlight(f.getFlightID())) count++;
        return count;
    }
    
	public boolean consistencyCheck() {
        for (RunwayBST bst : runways) {
            if (!bst.validate()) return false;
            for (Flight f : bst.inorder())
                if (registry.lookup(f.getFlightID()) != f) return false;
        }
        for (Flight f : registry.getAllFlights()) {
            RunwayBST bst = findRunway(f.getRunway());
            BSTNode node = null;
            if (bst != null) node = bst.search(f);
            if ("CANCELLED".equalsIgnoreCase(f.getStatus())) {
                if (node != null) return false;
            } else if (node == null || node.flight != f) return false;
        }
        return true;
    }
}

