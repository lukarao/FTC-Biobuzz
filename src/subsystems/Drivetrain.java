package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.Range;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import java.util.function.BooleanSupplier;

public class Drivetrain {
    public enum Direction {
        FORWARD,
        BACKWARD,
        LEFT,
        RIGHT
    }

    private static final double TICKS_PER_REV = 28.0; // REV UltraPlanetary HD Hex Motor
    private static final double WHEEL_DIAMETER_IN = 3.0; // REV Mecanum Wheel (75-78mm)
    private static final double GEAR_RATIO = 18.93; // REV Robotics UltraPlanetary 5:1 + 4:1
    private static final double TICKS_PER_INCH = (TICKS_PER_REV * GEAR_RATIO) / (WHEEL_DIAMETER_IN * Math.PI);

    private static final double HEADING_KP = 0.02;
    
    private DcMotor frontLeft;
    private DcMotor frontRight;
    private DcMotor backLeft;
    private DcMotor backRight;
    private IMU imu;

    public Drivetrain(HardwareMap hardwareMap) {
        frontLeft = hardwareMap.dcMotor.get("frontLeft");
        frontRight = hardwareMap.dcMotor.get("frontRight");
        backLeft = hardwareMap.dcMotor.get("backLeft");
        backRight = hardwareMap.dcMotor.get("backRight");

        backRight.setDirection(DcMotorSimple.Direction.REVERSE);

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        imu = hardwareMap.get(IMU.class, "imu");
        imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(
            RevHubOrientationOnRobot.LogoFacingDirection.UP,
            RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
        )));
    }

    public void drive(double y, double x, double rx) {
        double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);
        frontLeft.setPower((y + x + rx) / denominator);
        backLeft.setPower((y - x + rx) / denominator);
        frontRight.setPower((y - x - rx) / denominator);
        backRight.setPower((y + x - rx) / denominator);
    }

    public void stop() {
        drive(0, 0, 0);
    }

    public void driveInches(Direction direction, double inches, double speed, java.util.function.BooleanSupplier isActive) {
        setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        int ticks = (int) Math.round(inches * TICKS_PER_INCH);

        int flSign = 0, frSign = 0, blSign = 0, brSign = 0;
        switch (direction) {
            case FORWARD:
                flSign = 1; frSign = 1; blSign = 1; brSign = 1;
                break;
            case BACKWARD:
                flSign = -1; frSign = -1; blSign = -1; brSign = -1;
                break;
            case RIGHT:
                flSign = 1; frSign = -1; blSign = -1; brSign = 1;
                break;
            case LEFT:
                flSign = -1; frSign = 1; blSign = 1; brSign = -1;
                break;
        }

        frontLeft.setTargetPosition(flSign * ticks);
        frontRight.setTargetPosition(frSign * ticks);
        backLeft.setTargetPosition(blSign * ticks);
        backRight.setTargetPosition(brSign * ticks);

        setMode(DcMotor.RunMode.RUN_TO_POSITION);

        double targetHeading = getHeading();

        while (isActive.getAsBoolean() && frontLeft.isBusy() && frontRight.isBusy() && backLeft.isBusy() && backRight.isBusy()) {
            double currentHeading = getHeading();
            double error = AngleUnit.normalizeDegrees(targetHeading - currentHeading);
            double correction = error * HEADING_KP;

            frontLeft.setPower(Range.clip(speed - (correction * flSign), 0.05, 1.0));
            backLeft.setPower(Range.clip(speed - (correction * blSign), 0.05, 1.0));
            frontRight.setPower(Range.clip(speed + (correction * frSign), 0.05, 1.0));
            backRight.setPower(Range.clip(speed + (correction * brSign), 0.05, 1.0));
        }

        stop();
        setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    private void setMode(DcMotor.RunMode mode) {
        frontLeft.setMode(mode);
        frontRight.setMode(mode);
        backLeft.setMode(mode);
        backRight.setMode(mode);
    }

    private double getHeading() {
        return imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
    }
}
