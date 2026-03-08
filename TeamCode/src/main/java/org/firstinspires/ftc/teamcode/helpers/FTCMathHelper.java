



package org.firstinspires.ftc.teamcode.helpers;
public final class FTCMathHelper {

    // --- Conversion stuffs ---
    private final double TICKS_PER_REV = 537.7; // we have the goBuilda 5202 yellow jacket 312 rpm
    private final double WHEEL_DIAMETER_INCHES = 4.09; // cuz we got mecanum wheels that are ~104mm
    private final double WHEEL_CIRCUMFERENCE = Math.PI * WHEEL_DIAMETER_INCHES;
    private final double TICKS_PER_INCH = TICKS_PER_REV / WHEEL_CIRCUMFERENCE;


    // --- Getters ---
    public double getTICKS_PER_REV() { return this.TICKS_PER_REV; }
    public double getWHEEL_DIAMETER_INCHES() { return this.WHEEL_DIAMETER_INCHES; }
    public double getWHEEL_CIRCUMFERENCE() { return this.WHEEL_CIRCUMFERENCE; }
    public double getTICKS_PER_INCH() { return this.TICKS_PER_INCH; }


    // Normalizer for any range (returns a single value)
    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    // Normalizer for any range (returns an array)
    public static double[] arrayClamp(double min, double max, double... values) {
        double[] results = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            results[i] = Math.max(min, Math.min(max, values[i]));
        }
        return results;
    }
}