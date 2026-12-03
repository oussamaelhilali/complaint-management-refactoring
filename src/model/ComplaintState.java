package model;

/**
 * Defines the transition behavior supplied by a complaint state.
 */
public interface ComplaintState {

    boolean canTransitionTo(ComplaintStatus next);
}