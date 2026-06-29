package com.csd201.callcenter.service;

import com.csd201.callcenter.comparator.CallPriorityComparator;
import com.csd201.callcenter.model.Call;
import com.csd201.callcenter.model.CallRecord;
import com.csd201.callcenter.model.CallStatus;
import com.csd201.callcenter.model.Caller;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * Core service coordinating waiting queues, caller registry, and call history.
 */
public class CallCenter {

    private static final int VIP_SCORE = 100;
    private static final int CALLBACK_SCORE_STEP = 10;
    private static final int CALLBACK_SCORE_CAP = 50;

    private final Queue<Call> standardQueue;
    private final PriorityQueue<Call> priorityQueue;
    private final Map<String, Caller> callerMap;
    private final List<CallRecord> history;
    private long nextSequence;

    public CallCenter() {
        standardQueue = new ArrayDeque<>();
        priorityQueue = new PriorityQueue<>(new CallPriorityComparator());
        callerMap = new HashMap<>();
        history = new ArrayList<>();
        nextSequence = 0L;
    }

    public Call receiveCall(String callerId, String callerName, boolean isVip) {
        String normalizedCallerId = validateText(callerId, "callerId");
        String normalizedCallerName = validateText(callerName, "callerName");

        Caller caller = callerMap.get(normalizedCallerId);
        if (caller == null) {
            caller = new Caller(normalizedCallerId, normalizedCallerName, isVip);
            callerMap.put(normalizedCallerId, caller);
        } else {
            updateExistingCaller(caller, normalizedCallerName, isVip);
        }

        int priorityScore = calculatePriorityScore(caller);
        long arrivalTime = System.currentTimeMillis();
        long sequenceNumber = nextSequence++;
        String callId = generateCallId(sequenceNumber, arrivalTime);
        Call call = new Call(callId, createCallerSnapshot(caller),
                arrivalTime, sequenceNumber, priorityScore, CallStatus.WAITING);

        if (priorityScore > 0) {
            priorityQueue.offer(call);
        } else {
            standardQueue.offer(call);
        }
        return call;
    }

    public Call serveNextCall() {
        Call selectedCall;
        if (!priorityQueue.isEmpty()) {
            selectedCall = priorityQueue.poll();
        } else if (!standardQueue.isEmpty()) {
            selectedCall = standardQueue.poll();
        } else {
            return null;
        }
        selectedCall.setStatus(CallStatus.IN_PROGRESS);
        return selectedCall;
    }

    public CallRecord completeCall(Call call, long serviceStartTime) {
        if (call == null) {
            throw new IllegalArgumentException("call must not be null.");
        }
        if (call.getStatus() != CallStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("Only calls in IN_PROGRESS state can be completed.");
        }

        long endTime = System.currentTimeMillis();
        long waitingTime = Math.max(0L, serviceStartTime - call.getArrivalTime());
        CallRecord record = new CallRecord(
                call.getCallId(),
                call.getCaller().getCallerId(),
                serviceStartTime,
                endTime,
                waitingTime
        );
        call.setStatus(CallStatus.COMPLETED);
        history.add(record);
        return record;
    }

    public List<Call> getWaitingCalls() {
        List<Call> snapshot = new ArrayList<>(priorityQueue.size() + standardQueue.size());
        PriorityQueue<Call> priorityCopy = new PriorityQueue<>(priorityQueue);
        while (!priorityCopy.isEmpty()) {
            snapshot.add(priorityCopy.poll());
        }
        snapshot.addAll(standardQueue);
        return Collections.unmodifiableList(snapshot);
    }

    public Caller getCallerById(String callerId) {
        return callerMap.get(validateText(callerId, "callerId"));
    }

    public List<CallRecord> getHistory() {
        return Collections.unmodifiableList(new ArrayList<>(history));
    }

    public int getStandardQueueSize() {
        return standardQueue.size();
    }

    public int getPriorityQueueSize() {
        return priorityQueue.size();
    }

    public int getTotalWaitingCalls() {
        return standardQueue.size() + priorityQueue.size();
    }

    public boolean hasWaitingCalls() {
        return !standardQueue.isEmpty() || !priorityQueue.isEmpty();
    }

    public int getRegisteredCallerCount() {
        return callerMap.size();
    }

    public void clearAllData() {
        standardQueue.clear();
        priorityQueue.clear();
        callerMap.clear();
        history.clear();
        nextSequence = 0L;
    }

    private int calculatePriorityScore(Caller caller) {
        int vipScore = caller.isVip() ? VIP_SCORE : 0;
        int callbackScore = Math.min(caller.getCallbackCount() * CALLBACK_SCORE_STEP, CALLBACK_SCORE_CAP);
        return vipScore + callbackScore;
    }

    private String generateCallId(long sequenceNumber, long arrivalTime) {
        return "CALL-" + arrivalTime + "-" + sequenceNumber;
    }

    private void updateExistingCaller(Caller caller, String callerName, boolean isVip) {
        caller.incrementCallbackCount();
        caller.setName(callerName);
        caller.setVip(isVip);
    }

    private Caller createCallerSnapshot(Caller caller) {
        Caller snapshot = new Caller(caller.getCallerId(), caller.getName(), caller.isVip());
        for (int i = 0; i < caller.getCallbackCount(); i++) {
            snapshot.incrementCallbackCount();
        }
        return snapshot;
    }

    private String validateText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank.");
        }
        return value.trim();
    }
}
