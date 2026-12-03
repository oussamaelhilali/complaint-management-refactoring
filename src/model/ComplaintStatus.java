package model;

/**
 * Each status supplies its own allowed-transition behavior.
 */
public enum ComplaintStatus implements ComplaintState {

    OPEN {
        @Override
        public boolean canTransitionTo(ComplaintStatus next) {
            return next == ASSIGNED
                    || next == IN_PROGRESS
                    || next == REJECTED;
        }
    },

    ASSIGNED {
        @Override
        public boolean canTransitionTo(ComplaintStatus next) {
            return next == IN_PROGRESS
                    || next == RESOLVED
                    || next == REJECTED;
        }
    },

    IN_PROGRESS {
        @Override
        public boolean canTransitionTo(ComplaintStatus next) {
            return next == RESOLVED || next == REJECTED;
        }
    },

    RESOLVED {
        @Override
        public boolean canTransitionTo(ComplaintStatus next) {
            return next == CLOSED;
        }
    },

    CLOSED {
        @Override
        public boolean canTransitionTo(ComplaintStatus next) {
            return false;
        }
    },

    REJECTED {
        @Override
        public boolean canTransitionTo(ComplaintStatus next) {
            return next == CLOSED;
        }
    };

    @Override
    public abstract boolean canTransitionTo(ComplaintStatus next);

    public String display() {
        String[] parts = name().split("_");
        StringBuilder result = new StringBuilder();

        for (String part : parts) {
            result.append(Character.toUpperCase(part.charAt(0)))
                    .append(part.substring(1).toLowerCase())
                    .append(" ");
        }

        return result.toString().trim();
    }
}