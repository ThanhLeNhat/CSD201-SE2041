package com.csd201.callcenter;

import com.csd201.callcenter.service.CallCenter;
import com.csd201.callcenter.ui.ConsoleUI;

/**
 * Application entry point for the call center waiting line system.
 */
public final class CallCenterWaitingLineSystem {

    private CallCenterWaitingLineSystem() {
    }

    public static void main(String[] args) {
        CallCenter callCenter = new CallCenter();
        ConsoleUI consoleUI = new ConsoleUI(callCenter);
        consoleUI.start();
    }
}
