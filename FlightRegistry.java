import java.security.SecureRandom;
import java.math.BigInteger;//to prevent overflow sice flight ids can become so huge
import java.nio.charset.StandardCharsets;
public class FlightRegistry {
    
    //chose p to be a prime number and secured it form the beginning
    private static final long  P = 1_000_003L;
    private final long a;
    private final long b;
    private int size;//numbers currenlty stored in the hasj table
    // creates array in which flights will be stored
    private Entry[] table;
    private int tombstoneCount;
    private boolean[] deleted;

    private int lastProbes;//numner of positions examined during latest operation 
    private int lastCollisions;//number of occupied positions

    //converts flight ID  into a non-negative integer
    private BigInteger toIntegerKey(String flightId) {
    byte[] bytes = flightId.getBytes(StandardCharsets.UTF_8);
    return new BigInteger(1, bytes);
    }

    private static class Entry {
    String flightId;
    Flight flight;

    Entry(Flight flight) {
        this.flightId = flight.getFlightID();
        this.flight = flight;
    }
}   //constructor
    public FlightRegistry(int capacity){
        if(capacity<1){
            throw new IllegalArgumentException("capacity should be positive");

        }//capacity is how many slots the table starts with
        table = new Entry[capacity];
        deleted = new boolean[capacity];
        SecureRandom random = new SecureRandom();

        a= 1+ random.nextInt((int)P-1);// a is between 1 and p-1
        b=random.nextInt((int)P);//b between 0 and p-1
    }
    //computing the hash functiom: h(k)=((a*k+b)mod p)mod m

    private int hash(String flightId){
        BigInteger k = toIntegerKey(flightId);//convert ID to UTF-8bytes
        BigInteger p = BigInteger.valueOf(P);
        BigInteger m = BigInteger.valueOf(table.length);//table length
        
        BigInteger result = BigInteger.valueOf(a).multiply(k).add(BigInteger.valueOf(b)).mod(p).mod(m);
    
        return result.intValue();//transform big integer to int

    
    }
    public int size(){
        return size;
    }
    public int capacity(){
        return table.length;
    }
    public long getp(){
        return P;
    }
    public long getA(){
        return a;
    }
    public long getB(){
        return b;
    }
    public double loadFactor(){
        return (double) size/table.length;
    }
    public int getLastProbes(){
        return lastProbes;
    }
    public int getLastCollisions(){
        return lastCollisions;
    }
    
    public Flight lookup (String flightId){
        if(flightId==null){
            throw new IllegalArgumentException("flight id cannot be null");
        }
        int index = findIndex(flightId);

        if(index == -1){
            System.out.println("Flight not found");
            return null;

        }
    return table[index].flight;
    }
    private int findIndex(String flightId){
        lastProbes =0;// how many table positions we examine
        lastCollisions=0;//counts how many occupied positions contain a diff ID
        //we reset these attributes everytime we search
        int index=hash(flightId);//initial index
        //starting linear probe
        for(int i=0;i<table.length;i++){
            lastProbes++;//count probes
            if(Trace.enabled) System.out.println("hash probe:"+ index);
            if(table[index]==null && !deleted[index]){
                return -1;//position is empty, null meaning no flight is stored and it was nexer deleted just empty
            }
            if(table[index]!= null && table[index].flightId.equals(flightId)){
                return index;// we check if we found the flight with a matching id
            }
            if(table[index]!= null){
                lastCollisions++;//position contains a diff flight , couont it as a collision and continue searching
            }
            index=(index+1)%table.length;//move tio the next position
        }
        return -1;

    }
    public boolean insert(Flight flight){
        if(flight == null || flight.getFlightID()==null||flight.getFlightID().isEmpty()){
            throw new IllegalArgumentException("invalid flight");
        }
        if (flight.getPriority() < 1 || flight.getPriority() > 3) {
        System.out.println( "Invalid priority");
        return false;
        }
        //extracting the flight ID
        String flightId = flight.getFlightID();
        //chekc for duplicates by calling find index, if it return an actual index, then that flight already exists
        if(findIndex(flightId) != -1){
            System.out.println("duplicate flight ID");
            return false;
        }
        //resizing if load factor exceeds 70%, load factor is (number of stored flight)/(able capacity)
        if((size+1) *10 >table.length*7){
            rehash(table.length*2);
        }
        //reset the statistics to start actual insertions
        lastProbes =0;
        lastCollisions =0;
        //finding initial position
        int index =hash(flightId);

        //linear probing
        for(int i=0;i<table.length;i++){
            lastProbes++;
            if (Trace.enabled) System.out.println("Hash probe: " + index);
            if(table[index]==null){//checking if the position is available
                
                if(deleted[index]){
                    tombstoneCount--;
                }
                table[index]=new Entry(flight);//creating a new entry containing the flight object
                deleted[index] =false;//mark it as no longer deleted
                size++;//increase number of stored flights
                return true;
            }

            lastCollisions++;//if already occupied
            index = (index+1)%table.length;// we move to the next position 
        }
        //of no positon is available , double the capacity and try again
        rehash(table.length *2);
        return insert(flight);
    }

    private void rehash(int newCapacity){
        Entry[] oldTable = table;//saving old table

        table = new Entry[newCapacity];
        deleted = new boolean[newCapacity];//tracks deleted positions

        size=0;
        tombstoneCount=0;

        for(Entry e: oldTable){
            if(e != null){
                insertWithoutResize(e);
            }
        }
        System.out.println("hash table resized to : "+ newCapacity);

    }
    private void insertWithoutResize(Entry e){
        int index = hash(e.flightId);
        while(table[index] != null){//checks if occupied
            index=(index+1) %table.length;
        }
        table[index]=e;
        size++;
    }

    public boolean delete(String flightId){
        if(flightId == null){
            throw new IllegalArgumentException("flight id cannot be null");
        }
        int index = findIndex(flightId);

        if(index == -1){
            System.out.println("cannot delete: flight not found");
            return false;

        }
        //we cannot make the slot empty, otherwise, lookup might stop before reacing other flights
        table[index]=null;
        deleted[index]=true;

        size--;
        tombstoneCount++;

        System.out.println("flight deleted: "+flightId);
        return true;
    }
    public void clear() {
    table = new Entry[table.length];
    deleted = new boolean[table.length];

    size = 0;
    tombstoneCount = 0;

    lastProbes = 0;
    lastCollisions = 0;
}
public Flight[]  getAllFlights(){
     Flight[] flights = new Flight[size];
        int i = 0;
        for (Entry e : table) {
            if (e != null) flights[i++] = e.flight;
        }
        return flights;
    }
}




    
}
