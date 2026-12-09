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
    private static final double TICKS_PER_DEGREE = ((Math.PI * WHEEL_DIAMETER_IN) / 360) * TICKS_PER_INCH;

    private static final double HEADING_KP = 0.02;

    private static final double TURN_KP = 0.01;
    private static final double TURN_TOLERANCE_DEG = 1.0;

    private static final double MIN_POWER = 0.1;

    private final DcMotor frontLeft;
    private final DcMotor frontRight;
    private final DcMotor backLeft;
    private final DcMotor backRight;
    private final IMU imu;

    private final BooleanSupplier isActive;

    public Drivetrain(HardwareMap hardwareMap, BooleanSupplier isActive) {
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

        this.isActive = isActive;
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

    public void driveInches(Direction direction, double inches, double speed) {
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

            frontLeft.setPower(speed - (correction * flSign));
            backLeft.setPower(speed - (correction * blSign));
            frontRight.setPower(speed + (correction * frSign));
            backRight.setPower(speed + (correction * brSign));
        }

        stop();
        setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    public void turnDegrees(Direction direction, double degrees, double speed) {
        double targetHeading = 0;
        int flSign = 0, frSign = 0, blSign = 0, brSign = 0;
        if (direction == Direction.LEFT) {
            targetHeading = AngleUnit.normalizeDegrees(getHeading() + degrees);
            flSign = -1; frSign = 1; blSign = -1; brSign = 1;
        } else if (direction == Direction.RIGHT) {
            targetHeading = AngleUnit.normalizeDegrees(getHeading() - degrees);
            flSign = 1; frSign = -1; blSign = 1; brSign = -1;
        }

        while (isActive.getAsBoolean()) {
            double error = Math.abs(AngleUnit.normalizeDegrees(targetHeading - getHeading()));

            if (error <= TURN_TOLERANCE_DEG) {
                break;
            }

            double power = Range.clip(error * TURN_KP, MIN_POWER, speed);

            frontLeft.setPower(power * flSign);
            backLeft.setPower(power * blSign);
            frontRight.setPower(power * frSign);
            backRight.setPower(power * brSign);
        }

        stop();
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
