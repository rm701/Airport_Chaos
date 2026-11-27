import java.time.Duration;
import java.time.LocalDateTime;

public class Flight {
    String flightID, airline,origin,destination,runway;
    LocalDateTime startTime, endTime;
    int priority;
    String status;

    Flight(String flightID, String airline, String origin, String destination, String runway, LocalDateTime startTime, LocalDateTime endTime, int priority, String status){
        this.flightID= flightID;
        this.airline = airline;
        this.origin = origin;
        this.destination = destination;
        this.runway = runway;
        this.startTime = startTime;
        this.endTime = endTime;
        this.priority = priority;
        this.status = status;
    }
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
        this.startTime = newStartTime;
        this.endTime = newStartTime.plus(duration);
        this.status = "DELAYED";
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
}
