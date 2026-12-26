package com.dkezara.lkvalidators;

import java.util.Objects;
import java.util.Optional;

/**
 * The result of a check: either an accepted value or the problem that was found.
 *
 * <p>Accepted means that the format is right. It does not mean that the number is real, active or
 * belongs to anyone. The text that was typed is not kept when it is refused.
 */
public final class CheckResult<T> {

    private final T value;
    private final Problem problem;

    private CheckResult(T value, Problem problem) {
        this.value = value;
        this.problem = problem;
    }

    static <T> CheckResult<T> accepted(T value) {
        return new CheckResult<>(Objects.requireNonNull(value), null);
    }

    static <T> CheckResult<T> refused(Problem problem) {
        return new CheckResult<>(null, Objects.requireNonNull(problem));
    }

    /** True when the format is right. */
    public boolean isAccepted() {
        return problem == null;
    }

    /** The accepted value, or empty when it was refused. */
    public Optional<T> value() {
        return Optional.ofNullable(value);
    }

    /** Why the value was refused, or empty when it was accepted. */
    public Optional<Problem> problem() {
        return Optional.ofNullable(problem);
    }

    /** Safe to log: it never contains the number. */
    @Override
    public String toString() {
        return isAccepted() ? "CheckResult[accepted]" : "CheckResult[refused: " + problem + "]";
    }
}
