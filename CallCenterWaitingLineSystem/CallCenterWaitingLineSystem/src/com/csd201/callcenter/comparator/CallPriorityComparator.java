package com.csd201.callcenter.comparator;

import com.csd201.callcenter.model.Call;
import java.util.Comparator;

/**
 * Higher-priority calls must be served first, and equal scores are resolved by
 * sequence number so the queue stays deterministic.
 */
public class CallPriorityComparator implements Comparator<Call> {

    @Override
    public int compare(Call first, Call second) {
        int scoreCompare = Integer.compare(second.getPriorityScore(), first.getPriorityScore());
        if (scoreCompare != 0) {
            return scoreCompare;
        }
        return Long.compare(first.getSequenceNumber(), second.getSequenceNumber());
    }
}
