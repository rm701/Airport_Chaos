import java.security.SecureRandom;

public class FksRuleTable {
    // FKS stands for Fredman, Komlos and Szemeredi 
    // the researchers who described this 2 level hashing method
    //it is designed for a fixed set of keys
    //build the table once then look up the keys without collision

    private static final int PRIME = 1009;//larger than every rule ID
    private static final int[] Rule_ids = {
        101,107,113,127,131,149,157,163,173,
        181,193,211,223,227,239,251,277,283
    };
    //first level hash parameters
    private int firstA;
    private int firstB;

    private int [][] secondLevelTables;
    private int[] secondA;
    private int[] secondB;

    private static final SecureRandom RANDOM = new SecureRandom();
    private int[][] buckets;

    public FksRuleTable() {
    buildFirstLevel();
    buildSecondLevel();
}   

    //the universal hash function
    private int hash(int key, int a , int b, int tableSize){
        //aplies the hash formula and return a slot number between 0 and tableSize-1
        long value = (long) a* key +b;
        //return (int) ((value%PRIME)% tableSize);
        long afterPrimeModulo = Math.floorMod(value, (long) PRIME);
        return (int) (afterPrimeModulo % tableSize);
    }
    private int randomA() {
        return 1 + RANDOM.nextInt(PRIME - 1); // 1 through p-1
    }

    private int randomB() {
        return RANDOM.nextInt(PRIME); // 0 through p-1
    }

    //tries different firstA and firstB values until the 20 IDsform a suitable bucket
    private void buildFirstLevel(){
        int numberOfBuckets = Rule_ids.length;

        while(true){
            firstA= randomA();
            firstB=randomB();
            //records how many IDs land in each of the 20 buckets
            int [] counts = new int[numberOfBuckets];

            for(int id : Rule_ids){
                int bucket = hash(id,firstA,firstB,numberOfBuckets);
                counts[bucket]++;
            }
            int squaredTotal =0;
            for(int count: counts){
                squaredTotal += count*count;
            }
            //we accept a layout when the total is atmost 4*20 
            if(squaredTotal<=4*Rule_ids.length){
                buckets = new int[numberOfBuckets][];

                    for(int i=0;i<numberOfBuckets;i++){
                        buckets[i]= new int[counts[i]];
                    }

                    int[] nextPosition = new int[numberOfBuckets];

                    for(int id: Rule_ids){
                        int bucket = hash(id,firstA,firstB,numberOfBuckets);

                        buckets[bucket][nextPosition[bucket]]=id;
                        nextPosition[bucket]++;

                    }
                    return;
            }
        }
    }
    private void buildSecondLevel() {
    int numberOfBuckets = Rule_ids.length;

    secondLevelTables = new int[numberOfBuckets][];
    secondA = new int[numberOfBuckets];
    secondB = new int[numberOfBuckets];

    for (int bucketNumber = 0; bucketNumber < numberOfBuckets; bucketNumber++) {
        int[] currentBucket = buckets[bucketNumber];
        int bucketSize = currentBucket.length;

        if (bucketSize == 0) {
            secondLevelTables[bucketNumber] = new int[0];
            continue;
        }

        int tableSize = bucketSize * bucketSize;

        while (true) {
            int aCandidate = randomA();
            int bCandidate = randomB();
            int[] candidateTable = new int[tableSize];

            // -1 marks an empty slot; all rule IDs are positive.
            for (int i = 0; i < tableSize; i++) {
                candidateTable[i] = -1;
            }

            boolean collision = false;

            for (int id : currentBucket) {
                int slot = hash(id, aCandidate, bCandidate, tableSize);

                if (candidateTable[slot] != -1) {
                    collision = true;
                    break;
                }

                candidateTable[slot] = id;
            }

            if (!collision) {
                secondLevelTables[bucketNumber] = candidateTable;
                secondA[bucketNumber] = aCandidate;
                secondB[bucketNumber] = bCandidate;
                break;
            }
        } 
    }buckets=null;
}
    public boolean contains(int id) {
    int bucketNumber = hash(id, firstA, firstB, Rule_ids.length);
    int[] table = secondLevelTables[bucketNumber];

    if (table.length == 0) {
        return false;
    }

    int slot = hash(id, secondA[bucketNumber], secondB[bucketNumber],
                    table.length);

    return table[slot] == id;
}
public int getStorageSlots() {
    int total = 0;

    for (int[] table : secondLevelTables) {
        total += table.length;
    }

    return total;
}
}
