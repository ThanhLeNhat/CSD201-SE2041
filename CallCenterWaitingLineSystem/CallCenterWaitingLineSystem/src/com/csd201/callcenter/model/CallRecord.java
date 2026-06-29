package com.csd201.callcenter.model;

/**
 * Stores the final outcome of a completed call.
 */
public class CallRecord {

    private final String callId;
    private final String callerId;
    private final long startTime;
    private final long endTime;
    private final long waitingTime;

    public CallRecord(String callId, String callerId, long startTime, long endTime, long waitingTime) {
        if (callId == null || callId.trim().isEmpty()) {
            throw new IllegalArgumentException("callId must not be null or blank.");
        }
        if (callerId == null || callerId.trim().isEmpty()) {
            throw new IllegalArgumentException("callerId must not be null or blank.");
        }
        if (startTime < 0 || endTime < 0 || waitingTime < 0) {
            throw new IllegalArgumentException("Time values must not be negative.");
        }
        this.callId = callId.trim();
        this.callerId = callerId.trim();
        this.startTime = startTime;
        this.endTime = endTime;
        this.waitingTime = waitingTime;
    }

    public String getCallId() {
        return callId;
    }

    public String getCallerId() {
        return callerId;
    }

    public long getStartTime() {
        return startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public long getWaitingTime() {
        return waitingTime;
    }

    public long getDuration() {
        return endTime - startTime;
    }

    @Override
    public String toString() {
        return "CallRecord{"
                + "callId='" + callId + '\''
                + ", callerId='" + callerId + '\''
                + ", startTime=" + startTime
                + ", endTime=" + endTime
                + ", waitingTime=" + waitingTime + "ms"
                + ", duration=" + getDuration() + "ms"
                + '}';
    }
}
