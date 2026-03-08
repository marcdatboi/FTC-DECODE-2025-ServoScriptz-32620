



package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.helpers.ServoHelper;


// === ROBOT HARDWARE CLASS ===
public class RobotHardware {

    // --- References ---
    private HardwareMap hardwareMap;
    private ServoHelper servoHelper = new ServoHelper();


    // --- Motors ---
    private DcMotor frontLeft, frontRight, backLeft, backRight;


    // --- Launch and Intake Control ---
    private static boolean intakeOn = false;
    private static boolean launchOn = false;


    // === Initilization ===
    public void init(HardwareMap hwMap) {

        // ---=== MAPPING HARDWARE ===---

        // --- Mapping Movement Motors ---
        this.frontLeft = hwMap.get(DcMotor.class, "frontLeft");
        this.frontRight = hwMap.get(DcMotor.class, "frontRight");
        this.backLeft = hwMap.get(DcMotor.class, "backLeft");
        this.backRight = hwMap.get(DcMotor.class, "backRight");



        // ---=== DECLARING MOTOR BEHAVIOR ===---

        // --- Movement Motor Directions ---
        this.frontLeft.setDirection(DcMotorSimple.Direction.FORWARD); // REVERSE
        this.frontRight.setDirection(DcMotorSimple.Direction.REVERSE); // REVERSE
        this.backLeft.setDirection(DcMotorSimple.Direction.REVERSE); // FORWARD
        this.backRight.setDirection(DcMotorSimple.Direction.FORWARD); // FORWARD


        // --- Brake on zero for tighter control --- (mecanum drive...)
        this.frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); // front-left
        this.frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); // front-right
        this.backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); // back-left
        this.backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); // back-right


        // --- Initilize ALL Motors & Servos To 0 Power ---
        this.stopAllMotors();
    } // init()


    // === Get Motor Powers ===
    public double[] getMovementPowers() {
        return new double[] {frontLeft.getPower(), frontRight.getPower(), backLeft.getPower(), backRight.getPower()};
    }

    // === Get Motors ===
    public DcMotor[] getMovementMotors() { return new DcMotor[] {this.frontLeft, this.frontRight, this.backLeft, this.backRight}; }



    // ---=== Motor Helpers ===---
    public void stopAllMotors() {

        // Movement motors
        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);
    }


    // === Stop Movement motors ===
    public void stopMovementMotors() {
        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);
    }


    // === Set Movement Motor Powers ===
    public void setMotorPowers(double fl, double fr, double bl, double br) {
        frontLeft.setPower(fl);
        frontRight.setPower(fr);
        backLeft.setPower(bl);
        backRight.setPower(br);

    }



    // === Check if motors are busy ===
    public boolean areMotorsBusy() {

        boolean[] motorStatus = {false, false, false, false};
        for (int i = 0; i < this.getMovementMotors().length; i++) { // Length = 4
            if (this.getMovementMotors()[i].getPower() != 0.0) {
                motorStatus[i] = true;
            }
            else {
                return false;
            }

        }
        return true;
    }

}