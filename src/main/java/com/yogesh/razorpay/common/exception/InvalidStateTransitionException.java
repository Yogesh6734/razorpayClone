package com.yogesh.razorpay.common.exception;

public class InvalidStateTransitionException extends RuntimeException {

    private final String fromState;
    private final String toEvent;

    public InvalidStateTransitionException(String fromState, String event) {
        super("Invalid state transition from " + fromState + " with event " + event);
        this.fromState = fromState;
        this.toEvent = event;
    }
}
