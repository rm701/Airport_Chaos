import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;



public class CrisisRecovery {
    private static final int MAX_DELAY_MINUTES=120;//in scenerio A , al flight can be delayed by atmost at most by 120min
    private static final int SLOT_STEP_MINUTE = 5;//when searching fro another slot , the program checks every 5min


    private static boolean overlaps(
        LocalDateTime startA,LocalDateTime endA, LocalDateTime startB, LocalDateTime endB ){
            return startA.isBefore(endB) && startB.isBefore(endA);
        }


    private static boolean isActive (Flight flight){
        // return false if the flight is cancelled otherwise it return true
        return !"CANCELLED".equalsIgnoreCase(flight.getStatus());
        }
        //return true only when the flight is active and uses closedRunway and its occupied time overlaps closure window
        public static boolean isAffectedByClosure( 
            Flight flight,
            String closedRunway,
            LocalDateTime closureStart,
            LocalDateTime closureEnd
        ){  //not cancelled and uses a closed runway and occupies the closure period
            return isActive(flight)&& closedRunway.equalsIgnoreCase(flight.getRunway())&&overlaps(flight.getStartTime(),flight.getEndTime(),closureStart,closureEnd);
        }

        private static Flight[] findAffectedFlights(
            Flight[] allflights,
            String closedRunway,
            LocalDateTime closurestart,
            LocalDateTime closureend){
                int count =0;
                //Fisrst pass to count the number of affected flights
                for(Flight flight : allflights){
                    if(isAffectedByClosure((flight), closedRunway, closurestart, closureend)){
                        count++;
                    }
                }
                //store affected flights
                Flight[] affected = new Flight[count];
                int index=0;
                for(Flight flight : allflights){
                    if(isAffectedByClosure(flight,closedRunway,closurestart,closureend)){
                        affected[index]=flight;
                        index++;
                    }
                }
                return affected;

            }
            private static void sortAffectedFlights(Flight[] affected){
                Arrays.sort(affected, new Comparator<Flight>(){
                    @Override 
                    public int compare(Flight first, Flight second){
                        //by priority
                        int byPriority = Integer.compare(first.getPriority(), second.getPriority());

                        if(byPriority != 0){
                            return byPriority;
                        }
                        //by start time
                        int byStartTime = first.getStartTime().compareTo(second.getStartTime());
                        if (byStartTime != 0) {
                        return byStartTime;
                            }
                            //flight ID

            return first.getFlightID().compareTo(second.getFlightID());
                }
                });
                    
                
                }
    private static int indexOfFlight(Flight[] flights, Flight target) {
    for (int i = 0; i < flights.length; i++) {
        if (flights[i] == target) {
            return i;
        }
    }
    //searches the affected array and retunr where it finds the same Floght object
    //as target , return -1 if the ibject in the arrayi 
    return -1;
    }

    
private static LocalDateTime findEarliestAvailableSlot(
        Flight flight,
        RunwayBST runwaybst,
        LocalDateTime closureEnd) {

    LocalDateTime candidate = closureEnd;
    //search begins when runway closure ends

    // Maximum permitted new starting time
    LocalDateTime latestStart =
            flight.getStartTime().plusMinutes(MAX_DELAY_MINUTES);//latest permitted starting time

    while (!candidate.isAfter(latestStart)) {//continue searching while the candidate time is not later than max permitted ti

        LocalDateTime candidateEnd =
                candidate.plus(flight.getDuration());

        // Find flights overlapping the proposed slot
        ArrayList<Flight> conflicts =
                runwaybst.findConflicts(candidate, candidateEnd);

        if (conflicts.isEmpty()) {
            return candidate;
        }

        // Try the next 5-minute slot
        candidate = candidate.plusMinutes(SLOT_STEP_MINUTE);
    }

    return null;
}

    //scenario A
   
public static void recoverRunwayClosure(
        Flight[] allFlights,
        String closedRunway,
        LocalDateTime closureStart,
        LocalDateTime closureEnd,
        RunwayBST runwaybst) {

    // 1. Find affected flights
    Flight[] affected = findAffectedFlights(
            allFlights,
            closedRunway,
            closureStart,
            closureEnd
    );

    // 2. Sort by priority, start time and flight ID
    sortAffectedFlights(affected);

    // 3. Remove ALL affected flights before recovery
    ArrayList<Flight> removed = new ArrayList<>();

    for (Flight flight : affected) {

        if (!runwaybst.delete(flight)) {

            // Restore previously removed flights
            for (Flight previous : removed) {
                runwaybst.insert(previous);
            }

            System.out.println(
                "Recovery stopped: failed to remove "
                + flight.getFlightID()
            );

            return;
        }

        removed.add(flight);
    }

    int delayed = 0;
    int cancelled = 0;
    int totalDelayMinutes = 0;

    // 4. Process flights in priority order
    for (Flight flight : affected) {

        LocalDateTime oldStart = flight.getStartTime();
        LocalDateTime oldEnd = flight.getEndTime();
        String oldStatus = flight.getStatus();
        LocalDateTime originalStart = flight.getOriginalTime();

        // 5. Search for an available slot
        LocalDateTime newStart = findEarliestAvailableSlot(
                flight,
                runwaybst,
                closureEnd
        );

        if (newStart != null) {

            // Calculate delay before changing the schedule
            int delay = (int) java.time.Duration.between(
                    originalStart, newStart
            ).toMinutes();

            // 6. Reschedule and reinsert
            flight.reschedule(newStart);

            if (runwaybst.insert(flight)) {

                delayed++;
                totalDelayMinutes += delay;

                System.out.println(
                    flight.getFlightID() +
                    " | old: " + oldStart + " - " + oldEnd + " | new: " + newStart + " - " + flight.getEndTime() + " | " + flight.getStatus()
                );

            } else {

                // Unexpected insertion failure: restore original schedule
                 flight.setStartTime(oldStart);
                 flight.setEndTime(oldEnd);
                 flight.setStatus(oldStatus);

                if (!runwaybst.insert(flight)) {
                    throw new IllegalStateException(
                        "Could not restore flight "
                        + flight.getFlightID()
                    );
                }
            }

        } else {

            // 7. No available slot within 120 minutes
            flight.cancel();
            cancelled++;

            System.out.println(
                flight.getFlightID() + " | old: " + oldStart + " - " + oldEnd + " | new: none | CANCELLED"
            );
        }
    }
     System.out.println("Affected: " + affected.length + ", delayed: " + delayed + ", cancelled: " + cancelled + ", total delay minutes: " + totalDelayMinutes);
}

//scenerio B
// Scenario B helper
private static LocalDateTime findEarliestLaterSlot(
        Flight emergency,
        RunwayScheduler scheduler) {

    // The requested 09:00 slot already conflicts,
    // so begin checking at 09:05.
    LocalDateTime candidate =
            emergency.getStartTime().plusMinutes(SLOT_STEP_MINUTE);

    while (true) {

        LocalDateTime candidateEnd =
                candidate.plus(emergency.getDuration()
        ArrayList<Flight> conflicts =
                scheduler.checkRunwayConflict(
                        emergency.getRunway(),
                        candidate,
                        candidateEnd
                );

        if (conflicts == null) throw new IllegalArgumentException(scheduler.getLastError());
        if (conflicts.isEmpty()) {
            return candidate;
        }

        candidate = candidate.plusMinutes(SLOT_STEP_MINUTE);
    }
}
public static LocalDateTime checkEmergencyInsert(
            Flight emergency,
            RunwayScheduler scheduler) {

        ArrayList<Flight> conflicts =
                scheduler.checkRunwayConflict(
                        emergency.getRunway(),
                        emergency.getStartTime(),
                        emergency.getEndTime()
                );

        

        if (conflicts == null) throw new IllegalArgumentException(scheduler.getLastError());
        if (conflicts.isEmpty()) {

            System.out.println("Conflict: NO");


            if (scheduler.addFlight(emergency)) {
                System.out.println("Emergency flight inserted successfully.");
                return emergency.getStartTime();
            }

            System.out.println("Insertion failed.");
            return null;
        }

        System.out.println("Conflict: YES");
        System.out.println("Conflicting flights:");

        for (Flight flight : conflicts) {
            System.out.println("- " + flight.getFlightID());
        }

        LocalDateTime suggestedSlot =
                findEarliestLaterSlot(emergency, scheduler);

        System.out.println("Earliest available later slot: "
                + suggestedSlot);

        System.out.println(
                "The flight has NOT been inserted. Awaiting confirmation."
        );

        return suggestedSlot;
    }
public static boolean confirmEmergencyInsert(
            Flight emergency,
            LocalDateTime chosenStart,
            RunwayScheduler scheduler) {

        if (chosenStart == null) {
            System.out.println("Invalid chosen time.");
            return false;
        }

        if (chosenStart.isBefore(emergency.getStartTime())) {
            System.out.println("Chosen time cannot be before the requested time.");
            return false;
        }

        LocalDateTime chosenEnd =
                chosenStart.plus(emergency.getDuration());

        ArrayList<Flight> conflicts =
                scheduler.checkRunwayConflict(
                        emergency.getRunway(),
                        chosenStart,
                        chosenEnd
                );

        if (!conflicts.isEmpty()) {
            System.out.println("Chosen slot is not available.");

            for (Flight flight : conflicts) {
                System.out.println("- " + flight.getFlightID());
            }

            return false;
        }

        // Preserve the original five-minute duration.
        if (!chosenStart.equals(emergency.getStartTime())) {
            emergency.reschedule(chosenStart);
        }

        if (scheduler.addFlight(emergency)) {
            System.out.println("Emergency flight inserted at "
                    + chosenStart);
            return true;
        }

        System.out.println("Insertion failed.");
        return false;
    }

    //scenerio C

 // SCENARIO C: MASS CANCEL

public static void massCancel(
        LocalDateTime cancelStart,
        LocalDateTime cancelEnd,
        RunwayScheduler scheduler) {

    // Validate the cancellation interval
    if (cancelStart == null || cancelEnd == null
            || !cancelStart.isBefore(cancelEnd)) {

        System.out.println("Invalid cancellation interval.");
        return;
    }

    // Get flights whose START times are in the interval
    ArrayList<Flight> flights =
            scheduler.getFlightsInRange(cancelStart, cancelEnd);

    int cancelled = 0;

    System.out.println("\n--- MASS CANCELLATION ---");
    System.out.println("Cancellation interval: "
            + cancelStart + " to " + cancelEnd);

    // Process each flight
    for (Flight flight : flights) {

        // Only cancel active flights
        if (flight != null
                && !"CANCELLED".equalsIgnoreCase(flight.getStatus())
                && !flight.getStartTime().isBefore(cancelStart)
                && flight.getStartTime().isBefore(cancelEnd)) {

            scheduler.cancelFlight(flight.getFlightID());

            cancelled++;

            System.out.println(
                    "Cancelled: " + flight.getFlightID()
                    + " | Runway: " + flight.getRunway()
                    + " | Start: " + flight.getStartTime()
            );
        }

}
         System.out.println("Affected: " + flights.size() + ", cancelled: " + cancelled + ", delayed: 0, total delay minutes: 0");
}
  

    
}
