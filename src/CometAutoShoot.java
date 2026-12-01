package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

@Autonomous
public class CometAutoShoot extends LinearOpMode {
    private static final double SPIN_TIME = 5.0;
    private static final double SHOOT_TIME = 5.0;
    private static final double SHOOT_POWER = 0.65;
    private static final double TRANSFER_POWER = 0.8;

    @Override
    public void runOpMode() throws InterruptedException {
        DcMotor flywheelLeft = hardwareMap.dcMotor.get("flywheelLeft");
        DcMotor flywheelRight = hardwareMap.dcMotor.get("flywheelRight");
        DcMotor transfer = hardwareMap.dcMotor.get("transfer");
        DcMotor frontLeft = hardwareMap.dcMotor.get("frontLeft");
        DcMotor frontRight = hardwareMap.dcMotor.get("frontRight");
        DcMotor backLeft = hardwareMap.dcMotor.get("backLeft");
        DcMotor backRight = hardwareMap.dcMotor.get("backRight");

        backRight.setDirection(DcMotorSimple.Direction.REVERSE);
        flywheelLeft.setDirection(DcMotorSimple.Direction.REVERSE);

        waitForStart();

        if (isStopRequested()) return;

        resetRuntime();
        while (opModeIsActive() && getRuntime() < SPIN_TIME) {
            flywheelLeft.setPower(SHOOT_POWER);
            flywheelRight.setPower(SHOOT_POWER);
            transfer.setPower(0);
        }

        resetRuntime();
        while (opModeIsActive() && getRuntime() < SHOOT_TIME) {
            flywheelLeft.setPower(SHOOT_POWER);
            flywheelRight.setPower(SHOOT_POWER);
            transfer.setPower(0.5);
        }
        
        resetRuntime();
        while (opModeIsActive() && getRuntime() < 3.0) {
            frontLeft.setPower(0.5);
            backLeft.setPower(0.5);
            frontRight.setPower(0.5);
            backRight.setPower(0.5);
        }

        frontLeft.setPower(0.0);
        backLeft.setPower(0.0);
        frontRight.setPower(0.0);
        backRight.setPower(0.0);

        flywheelLeft.setPower(0);
        flywheelRight.setPower(0);
        transfer.setPower(0);
    }

}