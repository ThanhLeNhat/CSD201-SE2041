package com.csd201.callcenter.model;

/**
 * Represents one concrete incoming call waiting to be served.
 */
public class Call {

    private final String callId;
    private final Caller caller;
    private final long arrivalTime;
    private final long sequenceNumber;
    private final int priorityScore;
    private CallStatus status;

    public Call(String callId, Caller caller, long arrivalTime, long sequenceNumber,
            int priorityScore, CallStatus status) {
        if (callId == null || callId.trim().isEmpty()) {
            throw new IllegalArgumentException("callId must not be null or blank.");
        }
        if (caller == null) {
            throw new IllegalArgumentException("caller must not be null.");
        }
        if (arrivalTime < 0) {
            throw new IllegalArgumentException("arrivalTime must not be negative.");
        }
        if (sequenceNumber < 0) {
            throw new IllegalArgumentException("sequenceNumber must not be negative.");
        }
        if (status == null) {
            throw new IllegalArgumentException("status must not be null.");
        }
        this.callId = callId.trim();
        this.caller = caller;
        this.arrivalTime = arrivalTime;
        this.sequenceNumber = sequenceNumber;
        this.priorityScore = priorityScore;
        this.status = status;
    }

    public String getCallId() {
        return callId;
    }

    public Caller getCaller() {
        return caller;
    }

    public long getArrivalTime() {
        return arrivalTime;
    }

    public long getSequenceNumber() {
        return sequenceNumber;
    }

    public int getPriorityScore() {
        return priorityScore;
    }

    public CallStatus getStatus() {
        return status;
    }

    public long getWaitingTime(long currentTime) {
        return Math.max(0L, currentTime - arrivalTime);
    }

    public void setStatus(CallStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("status must not be null.");
        }
        this.status = status;
    }

    @Override
    public String toString() {
        long waitingTime = getWaitingTime(System.currentTimeMillis());
        return "Call{"
                + "callId='" + callId + '\''
                + ", callerId='" + caller.getCallerId() + '\''
                + ", callerName='" + caller.getName() + '\''
                + ", vip=" + caller.isVip()
                + ", callbackCount=" + caller.getCallbackCount()
                + ", priorityScore=" + priorityScore
                + ", sequenceNumber=" + sequenceNumber
                + ", status=" + status
                + ", waitingTime=" + waitingTime + "ms"
                + '}';
    }
}
