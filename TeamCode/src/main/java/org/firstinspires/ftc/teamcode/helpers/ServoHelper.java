



package org.firstinspires.ftc.teamcode.helpers;

// Imports

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode; // Linear opmode is here.
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.opmodes.RobotHardware;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.hardware.CRServo;

public class ServoHelper {

    // --- References ---
    private LinearOpMode linOpMode;
    private Telemetry telemetry;
    private RobotHardware robot = new RobotHardware();

    // Elapsed time objects
    private ElapsedTime launchServoRuntime;
    private ElapsedTime intakeServoRuntime;


    // --- LAUNCH WHEEL STUFF ---
    private DcMotor launchWheel;
    private static boolean isLaunchMotorOn = false;


    // --- CR Servo Properties ---
    private CRServo launchServo;
    private CRServo intakeServo1;
    private CRServo intakeServo2;
    private boolean currentDirection = false;
    private boolean isLaunchServoOn = false;
    private int numOfRevolutions = 0; // num of CR revolutions


    // === init() ===
    public void init(HardwareMap hwMap)
    {
        launchServo = hwMap.get(CRServo.class, "launchServo");
        intakeServo1 = hwMap.get(CRServo.class, "intakeServo1");
        intakeServo2 = hwMap.get(CRServo.class, "intakeServo2");

        // Mapping Outtake Motor
        this.launchWheel = hwMap.get(DcMotor.class, "launchWheel");

        // Output Motor configs
        this.launchWheel.setDirection(DcMotorSimple.Direction.FORWARD);
        launchWheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }


    // --- Motor Methods ---
    public double getLaunchPower() { return this.launchWheel.getPower(); }


    // === Toggle Launching ===
    private void toggleLaunchPowers() {

        // If true, shut off -> if false, turn on
        double newPower = (isLaunchMotorOn) ? 0.0 : 1.0;
        this.launchWheel.setPower(newPower);

        // Invert the condition
        isLaunchMotorOn = !isLaunchMotorOn;
    }


    // === Check if outtake motors are running ===
    public boolean areOuttakeMotorsBusy() { return (isLaunchMotorOn) ? true : false; }



    // ---=== CR Servo Methods ===---

    // --- Servo Helpers ---
    public CRServo getLaunchServo() { return this.launchServo; }
    public CRServo getIntakeServo1() { return this.intakeServo1; }
    public CRServo getGetIntakeServo2() { return this.intakeServo2; }


    // === Toggle Launch Method ===
    public void startLaunchServoSequence(boolean direction) { // false = forward | true = reverse
        // Check if the launch servo is not assigned.
        if (this.launchServo == null)
        {
            throw new NullPointerException("ServoHelper.java - Launch Servo not Initialized!");
        }
        // Check for direction.
        else {
            // Start the timer and toggle launch motors.
            if (!direction) {
                launchServoRuntime.reset();
                toggleLaunchPowers();
                this.currentDirection = false;
            }
            else {
                launchServoRuntime.reset();
                toggleLaunchPowers();
                this.currentDirection = true;
            }
        }

    }


    // === Update the servo in OpMode Loop ( Autonomous & TeleOp ) ===
    public void updateLaunchServo(int revolutions) {
        startServoAfterTimeSeconds(4.0); // Start servo after 2 seconds of intake being ON.
        // NOTE: Time the amount of seconds it takes for a full revolution: 1.4 - 1.5 sec

        // Stop the servo after specified revolutions else, increment revolutions by 1.
        if (this.numOfRevolutions == revolutions) { this.stopLaunchSequence(); }

        // If the servo is ON and 1.4 seconds has passed.
        else if (this.isLaunchServoOn == true && launchServoRuntime.milliseconds() > 1500)
        {
            this.numOfRevolutions++;
            launchServoRuntime.reset(); // Reset the timer every rotation
        }
    }



    // ---=== Helper Methods ===---
    private void startServoAfterTimeSeconds(double seconds) {

        if (areOuttakeMotorsBusy() && this.isLaunchServoOn == false && this.launchServoRuntime.seconds() >= seconds) {
            double newPower = (this.currentDirection) ? -1.0 : 1.0;
            this.launchServoRuntime.reset();
            this.launchServo.setPower(newPower);
            this.isLaunchServoOn = true; // Declare that the servo IS on
            return;
        }
    }


    // === Stop the Servo and Launch Motors ===
    public void stopLaunchSequence()
    {
        // Stop the servo and launch motors
        this.launchServo.setPower(0.0);
        toggleLaunchPowers(); // Shut off motors.
        this.isLaunchServoOn = false;
        this.numOfRevolutions = 0;
        return; // Exit the method
    }
}













