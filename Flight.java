import java.time.Duration;
import java.time.LocalDateTime;

public class Flight {
    private String flightID, airline
    ,origin,destination,runway;
    private LocalDateTime startTime, endTime;
    final LocalDateTime originaltime;
    private int priority;
    private String status;


    Flight(String flightID, String airline, String origin, String destination, String runway, LocalDateTime startTime, LocalDateTime endTime, int priority, String status){
        this.originaltime=startTime;
        this.flightID= flightID;
        this.airline = airline;
        this.origin = origin;
        this.destination = destination;
        this.runway = runway;
        this.startTime = startTime;
        this.endTime = endTime;
        this.priority = priority;
        if (priority < 1 || priority > 3) {
    throw new IllegalArgumentException("Invalid priority");}
        this.status = status;
    }
    Flight(String id, String time, String status, int priority) {
        this(id, "TEST", "JFK", "BOS", "R1", LocalDateTime.parse(time.replace(' ', 'T')), LocalDateTime.parse(time.replace(' ', 'T')).plusMinutes(5), priority, status);
    }
    Flight(String id, int priority) {
        this(id, "2026-11-27 00:00", "SCHEDULED", priority);
    }
    public LocalDateTime getOriginalTime(){return originaltime;}
    public String getFlightID() { return flightID; }
    public String getAirline() { return airline; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public String getRunway() { return runway; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public int getPriority() { return priority; }
    public String getStatus() { return status; }

    public Duration getDuration() {
         return Duration.between(startTime, endTime);
    }
    public void reschedule(LocalDateTime newStartTime) {
        Duration duration = getDuration();

        this.startTime=newStartTime;

        this.endTime = newStartTime.plus(duration);
        this.status = newStartTime.isAfter(originaltime) ? "DELAYED":"SCHEDULED";
    }

    public void cancel() {
        this.status = "CANCELLED";
    }
    public void setStartTime(LocalDateTime startTime) {
    this.startTime = startTime;
}

public void setEndTime(LocalDateTime endTime) {
    this.endTime = endTime;
}

public void setStatus(String status) {
    this.status = status;
}
@Override
public boolean equals(Object obj){
     if (this == obj) 
            return true;
        if (obj == null || getClass() != obj.getClass()) 
            return false;
        Flight flight = (Flight) obj;
        return flightID.equals(flight.flightID);
}
}
