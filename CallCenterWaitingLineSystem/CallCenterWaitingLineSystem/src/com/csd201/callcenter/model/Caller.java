package com.csd201.callcenter.model;

import java.util.Objects;

/**
 * Stores caller profile information used to classify future calls.
 */
public class Caller {

    private final String callerId;
    private String name;
    private boolean vip;
    private int callbackCount;

    public Caller(String callerId, String name, boolean vip) {
        this.callerId = validateText(callerId, "callerId");
        this.name = validateText(name, "name");
        this.vip = vip;
        this.callbackCount = 0;
    }

    public String getCallerId() {
        return callerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = validateText(name, "name");
    }

    public boolean isVip() {
        return vip;
    }

    public int getCallbackCount() {
        return callbackCount;
    }

    public boolean isPriorityCaller() {
        return vip || callbackCount > 0;
    }

    public void incrementCallbackCount() {
        callbackCount++;
    }

    public void setVip(boolean vip) {
        this.vip = vip;
    }

    @Override
    public String toString() {
        return "Caller{"
                + "callerId='" + callerId + '\''
                + ", name='" + name + '\''
                + ", vip=" + vip
                + ", callbackCount=" + callbackCount
                + '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Caller)) {
            return false;
        }
        Caller other = (Caller) obj;
        return callerId.equals(other.callerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(callerId);
    }

    private static String validateText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank.");
        }
        return value.trim();
    }
}
