package analysis;

public class Sorting{
    private static final java.util.Random RAND = new java.util.Random(42);

    public static Flight[] SORT_PRIORITY(Flight[] flights){
        int max = 0;
        for (Flight flight : flights) {
            if (flight.getPriority() < 1 || flight.getPriority() > 3) {
                throw new IllegalArgumentException( "Invalid priority: " + flight.getPriority() + " for flight " + flight.getFlightID());
               
        }
            if (flight.getPriority() > max) {
                max = flight.getPriority();
            }
        }

        int [] C = new int[max];

        for(int j = 0; j < flights.length; j++){
            C[flights[j].getPriority() - 1]++;
        }
        if (Trace.enabled) {
            System.out.println("Counting sort (priority) - counts per priority: " + java.util.Arrays.toString(C)); 
        }
        for(int i = 1; i < max; i++){
            C[i] += C[i - 1];
        }

         if (Trace.enabled) {
            System.out.println("Prefix sums: " + java.util.Arrays.toString(C)); 
        }

        Flight[] B = new Flight[flights.length];
        for(int j = flights.length - 1; j >= 0; j--){
            B[C[flights[j].getPriority() - 1] - 1] = flights[j];
            C[flights[j].getPriority() - 1]--;
        }



        if(Trace.enabled) print(B);
        return B;
    }

    private static boolean checkStabilityPriority(Flight[] original, Flight[] sorted) {
        if(original.length != sorted.length) {
            throw new IllegalArgumentException("Original and sorted arrays must have the same length.");
        }

        for (int i = 0; i < original.length - 1; i++) {
            if (sorted[i].getPriority() == sorted[i + 1].getPriority()){
                int originalIndex1 = findIndex(original, sorted[i]);
                int originalIndex2 = findIndex(original, sorted[i + 1]);

                if (originalIndex1 > originalIndex2) {
                    System.out.println("Stability violation: Flight " + sorted[i].getFlightID() + " and Flight " + sorted[i + 1].getFlightID() + " have the same priority but their order changed after sorting.");
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean checkStabilityID(Flight[] original, Flight[] sorted){
        if(original.length != sorted.length) {
            throw new IllegalArgumentException("Original and sorted arrays must have the same length.");
        }

        for (int i = 0; i < original.length - 1; i++) {
            if (sorted[i].getFlightID().equals(sorted[i + 1].getFlightID())) {
                int originalIndex1 = findIndex(original, sorted[i]);
                int originalIndex2 = findIndex(original, sorted[i + 1]);

                if (originalIndex1 > originalIndex2) {
                    System.out.println("Stability violation: Flight " + sorted[i].getFlightID() + " and Flight " + sorted[i + 1].getFlightID() + " have the same ID but their order changed after sorting.");
                    return false;
                }
            }
        }
        return true;
    }


    private static boolean isSortedByPriority(Flight[] flights) {
        for (int i = 0; i < flights.length - 1; i++) {
            if (flights[i].getPriority() > flights[i + 1].getPriority()) {
                return false;
            }
        }
        return true;
    }

    private static int findIndex(Flight[] flights, Flight f) {
        for (int i = 0; i < flights.length; i++) {
            if (flights[i].equals(f)) {
                return i;
            }
        }
        return -1;
    }


    public static Flight[] SORT_ID(Flight[] flights){
        int m = 0;
        for (Flight flight : flights) {
            if (flight.getFlightID().length() > m) {
                m = flight.getFlightID().length();
            }
        }

        for (int i = m - 1; i >= 0; i--) {
            flights = countingSort(flights, i);
            if(Trace.enabled){
                System.out.println("After sorting by character at position " + i + ":");
                print(flights);
            }
            
        }
        if(Trace.enabled){
            System.out.println("Final sorted flights by ID:");
            print(flights);
        }

        return flights;
        
    }

    private static boolean isSortedByID(Flight[] flights) {
        for (int i = 0; i < flights.length - 1; i++) {
            if (flights[i].getFlightID().compareTo(flights[i + 1].getFlightID()) > 0) {
                return false;
            }
        }
        return true;
    }


    private static Flight[] countingSort(Flight[] flights, int i) {
        int n = flights.length;
       
        int[] C = new int[257];
         for (int j = 0; j <= 256; j++) {
            C[j] = 0;
        }


        for (int j = 0; j < n; j++) {
            String id = flights[j].getFlightID();
            if(id.length() > i){
                C[id.charAt(i) + 1]++;
            }else{
                C[0]++;
            }



        }

        for (int j = 1; j <= 256; j++) {
            C[j] += C[j - 1];
        }

        Flight[] B = new Flight[n];

        for (int k = n - 1; k >= 0; k--) {
            String id = flights[k].getFlightID();
            if(id.length() > i){
                B[C[id.charAt(i) + 1] - 1] = flights[k];
                C[id.charAt(i) + 1]--;
            }else{
                B[C[0] - 1] = flights[k];
                C[0]--;
            }
        }

        return B;
    }

    
    public static void runStabilityDemo() {
        Flight[] flights = new Flight[5];
        flights[0] = new Flight("DA012", 2);
        flights[1] = new Flight("BA456", 1);
        flights[2] = new Flight("EA345", 1);
        flights[3] = new Flight("AA123", 2);
        flights[4] = new Flight("CA789", 3);

        System.out.println("Original Flights:");
        print(flights);
        
        Flight[] sortedByPriority = SORT_PRIORITY(flights);
        System.out.println("Sorted by Priority:");
        print(sortedByPriority);
        System.out.println("Is the array sorted by priority? " + isSortedByPriority(sortedByPriority));
        System.out.println("Is the sorting stable? " + checkStabilityPriority(flights, sortedByPriority));
        

        Flight[] sortedByID = SORT_ID(flights);
        System.out.println("\nSorted by ID:");
        print(sortedByID);
        System.out.println("Is the array sorted by ID? " + isSortedByID(sortedByID));
        System.out.println("Is the sorting stable? " + checkStabilityID(flights, sortedByID));

    }

    public static void print(Flight[] flights) {
        for (Flight flight : flights) {
            System.out.println("Flight ID: " + flight.getFlightID() + ", Priority: " + flight.getPriority());
        }
    }


    public static void runBenchmark() {
        int[] sizes = {1000, 10000, 100000, 1000000};
        int repeats = 5;

        boolean traceEnabled = Trace.enabled;
        Trace.enabled = false; // Disable tracing for benchmarking

        System.out.println("Java " + System.getProperty("java.version") + ", " + System.getProperty("os.name") + ", CPUs=" + Runtime.getRuntime().availableProcessors() + ", repeats=" + repeats + ", seed=42");
        System.out.printf("%10s %14s %14s %14s %14s%n", "n", "counting(ms)", "cmp(ms)", "radix(ms)", "cmpid(ms)");

        Flight[] warmup = generateRandomFlights(1000);

        SORT_PRIORITY(warmup);
        SORT_ID(warmup);

        for (int n : sizes) {
            Flight[] flights = generateRandomFlights(n);
            long cnt = 0, cmpP = 0, rad = 0, cmpI = 0; // Initialize timing variables. cnt is for counting sort, cmpP is for Java's built-in sort by priority, rad is for radix sort, and cmpI is for Java's built-in sort by ID.

            for (int r = 0; r < repeats; r++) {
                long t = System.nanoTime();
                SORT_PRIORITY(flights);
                cnt += System.nanoTime() - t;

                Flight[] copy = flights.clone(); // shallow copy; same objects
                t = System.nanoTime();
                java.util.Arrays.sort(copy, (x, y) -> Integer.compare(x.getPriority(), y.getPriority()));
                cmpP += System.nanoTime() - t;

                t = System.nanoTime();
                SORT_ID(flights);
                rad += System.nanoTime() - t;

                copy = flights.clone();
                t = System.nanoTime();
                java.util.Arrays.sort(copy, (x, y) -> x.getFlightID().compareTo(y.getFlightID()));
                cmpI += System.nanoTime() - t;
            }

            System.out.printf("%10d %14.2f %14.2f %14.2f %14.2f%n", n, cnt / repeats / 1e6, cmpP / repeats / 1e6, rad / repeats / 1e6, cmpI / repeats / 1e6);
    }
        Trace.enabled = traceEnabled; // Restore original trace setting
    }

    private static Flight[] generateRandomFlights(int numFlights) {
        Flight[] flights = new Flight[numFlights];
        for (int i = 0; i < numFlights; i++) {
            String flightID = generateRandomFlightID();
            int priority = (int) (RAND.nextInt(3) + 1); // Random priority between 1 and 3
            flights[i] = new Flight(flightID, priority);
        }
        return flights;
    }

    private static String generateRandomFlightID() {
        StringBuilder flightID = new StringBuilder();
        for (int i = 0; i < 2; i++) {
            flightID.append((char) ('A' + RAND.nextInt(26))); // Random uppercase letter
        }
        for (int i = 0; i < 3; i++) {
            flightID.append((char) ('0' + RAND.nextInt(10))); // Random digit
        }
        return flightID.toString();
    }















}