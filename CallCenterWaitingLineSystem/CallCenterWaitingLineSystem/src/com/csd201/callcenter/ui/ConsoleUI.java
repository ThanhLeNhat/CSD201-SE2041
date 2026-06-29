package com.csd201.callcenter.ui;

import com.csd201.callcenter.benchmark.BenchmarkRunner;
import com.csd201.callcenter.model.Call;
import com.csd201.callcenter.model.CallRecord;
import com.csd201.callcenter.model.Caller;
import com.csd201.callcenter.service.CallCenter;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * Console menu for interacting with the call center system.
 */
public class ConsoleUI {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());
    private static final String WAITING_CALL_HEADER =
            "%-4s %-24s %-10s %-20s %-5s %-10s %-7s %-12s %-15s%n";
    private static final String WAITING_CALL_ROW =
            "%-4d %-24s %-10s %-20s %-5s %-10d %-7d %-12s %-15d%n";
    private static final String HISTORY_HEADER =
            "%-4s %-24s %-10s %-20s %-20s %-15s %-12s%n";
    private static final String HISTORY_ROW =
            "%-4d %-24s %-10s %-20s %-20s %-15d %-12d%n";

    private final CallCenter callCenter;
    private final Scanner scanner;
    private Call currentCall;
    private long currentCallStartTime;

    public ConsoleUI(CallCenter callCenter) {
        if (callCenter == null) {
            throw new IllegalArgumentException("callCenter must not be null.");
        }
        this.callCenter = callCenter;
        this.scanner = new Scanner(System.in);
        this.currentCall = null;
        this.currentCallStartTime = 0L;
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            System.out.println();
            switch (choice) {
                case 1:
                    receiveIncomingCall();
                    break;
                case 2:
                    serveNextCall();
                    break;
                case 3:
                    completeCurrentCall();
                    break;
                case 4:
                    viewWaitingCalls();
                    break;
                case 5:
                    viewCallHistory();
                    break;
                case 6:
                    searchCaller();
                    break;
                case 7:
                    viewSystemStatistics();
                    break;
                case 8:
                    runDemonstrationScenario();
                    break;
                case 9:
                    runPerformanceBenchmark();
                    break;
                case 0:
                    running = false;
                    System.out.println("Exiting system.");
                    break;
                default:
                    System.out.println("Invalid option. Please choose between 0 and 9.");
                    break;
            }
            if (running) {
                waitForEnter();
            }
        }
    }

    private void printMenu() {
        System.out.println("=========================================");
        System.out.println(" CALL CENTER WAITING LINE SYSTEM");
        System.out.println("=========================================");
        System.out.println("1. Receive incoming call");
        System.out.println("2. Serve next call");
        System.out.println("3. Complete current call");
        System.out.println("4. View waiting calls");
        System.out.println("5. View call history");
        System.out.println("6. Search caller by ID");
        System.out.println("7. View system statistics");
        System.out.println("8. Run demonstration scenario");
        System.out.println("9. Run performance benchmark");
        System.out.println("0. Exit");
        System.out.println("=========================================");
    }

    private void receiveIncomingCall() {
        String callerId = readNonBlankString("Enter caller ID: ");

        Caller existingCaller = null;
        try {
            existingCaller = callCenter.getCallerById(callerId);
        } catch (IllegalArgumentException exception) {
            // Ignored
        }

        String callerName;
        boolean vip;

        if (existingCaller != null) {
            System.out.println("Found existing profile: " + existingCaller.getName() 
                    + " (VIP: " + (existingCaller.isVip() ? "Y" : "N") + ")");
            boolean update = readYesNo("Do you want to update this profile? (Y/N): ");
            if (update) {
                callerName = readNonBlankString("Enter new caller name: ");
                vip = readYesNo("Is VIP caller? (Y/N): ");
            } else {
                callerName = existingCaller.getName();
                vip = existingCaller.isVip();
            }
        } else {
            callerName = readNonBlankString("Enter caller name: ");
            vip = readYesNo("Is VIP caller? (Y/N): ");
        }

        Call call = callCenter.receiveCall(callerId, callerName, vip);
        String queueName = call.getPriorityScore() > 0 ? "priorityQueue" : "standardQueue";

        System.out.println("Call received successfully.");
        System.out.println("Generated Call ID: " + call.getCallId());
        System.out.println("Priority Score: " + call.getPriorityScore());
        System.out.println("Assigned Queue: " + queueName);
        System.out.println("Callback Count: " + call.getCaller().getCallbackCount());
        System.out.println("Status: " + call.getStatus());
    }

    private void serveNextCall() {
        if (currentCall != null) {
            System.out.println("The current active call must be completed before serving another call.");
            return;
        }

        currentCall = callCenter.serveNextCall();
        if (currentCall == null) {
            System.out.println("No waiting calls.");
            return;
        }
        currentCallStartTime = System.currentTimeMillis();
        System.out.println("Serving call:");
        System.out.println(currentCall);
    }

    private void completeCurrentCall() {
        if (currentCall == null) {
            System.out.println("There is no active call.");
            return;
        }

        CallRecord record = callCenter.completeCall(currentCall, currentCallStartTime);
        System.out.println("Call completed:");
        System.out.println(record);
        currentCall = null;
        currentCallStartTime = 0L;
    }

    private void viewWaitingCalls() {
        List<Call> waitingCalls = callCenter.getWaitingCalls();
        if (waitingCalls.isEmpty()) {
            System.out.println("No waiting calls.");
            return;
        }
        printWaitingCalls(waitingCalls);
    }

    private void viewCallHistory() {
        List<CallRecord> history = callCenter.getHistory();
        if (history.isEmpty()) {
            System.out.println("Call history is empty.");
            return;
        }

        System.out.printf(HISTORY_HEADER,
                "No", "Call ID", "Caller ID", "Start Time", "End Time", "Wait(ms)", "Duration(ms)");
        int index = 1;
        for (CallRecord record : history) {
            System.out.printf(HISTORY_ROW,
                    index++,
                    record.getCallId(),
                    record.getCallerId(),
                    formatTimestamp(record.getStartTime()),
                    formatTimestamp(record.getEndTime()),
                    record.getWaitingTime(),
                    record.getDuration());
        }
    }

    private void searchCaller() {
        String callerId = readNonBlankString("Enter caller ID to search: ");
        Caller caller;
        try {
            caller = callCenter.getCallerById(callerId);
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
            return;
        }

        if (caller == null) {
            System.out.println("Caller not found.");
            return;
        }

        System.out.println("Caller found:");
        System.out.println("Caller ID: " + caller.getCallerId());
        System.out.println("Name: " + caller.getName());
        System.out.println("VIP: " + (caller.isVip() ? "Yes" : "No"));
        System.out.println("Callback Count: " + caller.getCallbackCount());
        System.out.println("Is Priority Caller: " + caller.isPriorityCaller());
    }

    private void viewSystemStatistics() {
        System.out.println("Registered callers: " + callCenter.getRegisteredCallerCount());
        System.out.println("Standard queue size: " + callCenter.getStandardQueueSize());
        System.out.println("Priority queue size: " + callCenter.getPriorityQueueSize());
        System.out.println("Total waiting calls: " + callCenter.getTotalWaitingCalls());
        System.out.println("Completed calls: " + callCenter.getHistory().size());
        System.out.println("Active call: " + (currentCall == null ? "None" : currentCall.getCallId()));
    }

    private void runDemonstrationScenario() {
        CallCenter demoCenter = new CallCenter();
        demoCenter.receiveCall("C001", "Alice", false);
        demoCenter.receiveCall("C002", "Bob", true);
        demoCenter.receiveCall("C001", "Alice", false);
        demoCenter.receiveCall("C003", "Carol", false);

        System.out.println("Waiting calls after demo setup:");
        printWaitingCallsForCenter(demoCenter);

        System.out.println();
        System.out.println("Service order:");
        while (demoCenter.hasWaitingCalls()) {
            Call served = demoCenter.serveNextCall();
            System.out.println(served.getCaller().getCallerId() + " -> " + served.getCallId()
                    + " (score=" + served.getPriorityScore() + ")");
        }
    }

    private void runPerformanceBenchmark() {
        new BenchmarkRunner().runBenchmark();
    }

    private int readInt(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();
            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException exception) {
                System.out.println("Invalid number. Please enter an integer.");
            }
        }
    }

    private String readNonBlankString(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();
            if (!input.trim().isEmpty()) {
                return input.trim();
            }
            System.out.println("Input must not be blank.");
        }
    }

    private boolean readYesNo(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            if ("Y".equalsIgnoreCase(input)) {
                return true;
            }
            if ("N".equalsIgnoreCase(input)) {
                return false;
            }
            System.out.println("Invalid input. Please enter Y or N.");
        }
    }

    private void waitForEnter() {
        System.out.println();
        System.out.print("Press Enter to continue...");
        scanner.nextLine();
        System.out.println();
    }

    private void printWaitingCallsForCenter(CallCenter center) {
        printWaitingCalls(center.getWaitingCalls());
    }

    private void printWaitingCalls(List<Call> waitingCalls) {
        System.out.printf(WAITING_CALL_HEADER,
                "No", "Call ID", "Caller ID", "Name", "VIP", "Callbacks", "Score", "Status", "Wait(ms)");
        long now = System.currentTimeMillis();
        int index = 1;
        for (Call call : waitingCalls) {
            printWaitingCallRow(index++, call, now);
        }
    }

    private void printWaitingCallRow(int index, Call call, long currentTime) {
        System.out.printf(WAITING_CALL_ROW,
                index,
                call.getCallId(),
                call.getCaller().getCallerId(),
                call.getCaller().getName(),
                call.getCaller().isVip() ? "Yes" : "No",
                call.getCaller().getCallbackCount(),
                call.getPriorityScore(),
                call.getStatus(),
                call.getWaitingTime(currentTime));
    }

    private String formatTimestamp(long timestamp) {
        return DATE_TIME_FORMATTER.format(Instant.ofEpochMilli(timestamp));
    }
}
