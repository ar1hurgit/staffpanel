package me.ar1hurgit.staffpanel.model;

public record CpsSnapshot(
    int leftCurrent,
    int rightCurrent,
    int leftPeak,
    int rightPeak
) {

    public int totalCurrent() {
        return leftCurrent + rightCurrent;
    }
}
