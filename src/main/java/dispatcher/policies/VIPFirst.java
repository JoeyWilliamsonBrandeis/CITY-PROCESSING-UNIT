package dispatcher.policies;

import trip.Trip;

import java.util.List;

/**
 * The VIP First policy.
 * The trip with the lowest priority number goes first, since it is the most important.
 * Trips with the same priority number go in the order they joined the ready line.
 */
public class VIPFirst implements Policy {

    @Override
    public Trip pickNext(List<Trip> readyLine) {
        
        Trip lowest = null;
        
        for (Trip t: readyLine){
            double priority = t.getPriority();
            if (lowest == null || priority < lowest.getPriority()){
                lowest = t;
            }
            if (lowest.getPriority() == priority){
                if (readyLine.indexOf(t) < readyLine.indexOf(lowest)){
                    lowest = t;
                }
            }
        }

        return lowest;
    }
}
