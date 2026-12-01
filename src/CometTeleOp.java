package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

/*
Note:
Set the intake up before clicking INIT
The intake will automatically drop on START

Driver (Gamepad 1):
Left stick y - drive forward/backward
Left stick x - strafe left/right
Right stick x - turn left/right

Operator (Gamepad 2):
Left bumper - intake
Right bumper - outtake
Right trigger - flywheel
A - transfer
*/

@TeleOp
public class CometTeleOp extends LinearOpMode {
    //private static final double LATCH_RELEASE_POSITION = 1.0;

    @Override
    public void runOpMode() throws InterruptedException {
        DcMotor frontLeft = hardwareMap.dcMotor.get("frontLeft");
        DcMotor frontRight = hardwareMap.dcMotor.get("frontRight");
        DcMotor backLeft = hardwareMap.dcMotor.get("backLeft");
        DcMotor backRight = hardwareMap.dcMotor.get("backRight");
        DcMotor intake = hardwareMap.dcMotor.get("intake");
        DcMotor flywheelLeft = hardwareMap.dcMotor.get("flywheelLeft");
        DcMotor flywheelRight = hardwareMap.dcMotor.get("flywheelRight");
        DcMotor transfer = hardwareMap.dcMotor.get("transfer");

        backRight.setDirection(DcMotorSimple.Direction.REVERSE);
        flywheelLeft.setDirection(DcMotorSimple.Direction.REVERSE);

        waitForStart();

        if (isStopRequested()) return;

        while (opModeIsActive()) {
            double y = -gamepad1.left_stick_y;
            double x = gamepad1.left_stick_x;
            double rx = gamepad1.right_stick_x;

            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);
            double frontLeftPower = (y + x + rx) / denominator;
            double backLeftPower = (y - x + rx) / denominator;
            double frontRightPower = (y - x - rx) / denominator;
            double backRightPower = (y + x - rx) / denominator;

            frontLeft.setPower(frontLeftPower);
            backLeft.setPower(backLeftPower);
            frontRight.setPower(frontRightPower);
            backRight.setPower(backRightPower);

            double intakePower = 0.0;
            if (gamepad2.left_bumper) {
                intakePower = 1.0;  // intake
            } else if (gamepad2.right_bumper) {
                intakePower = -1.0; // outtake
            }
            intake.setPower(intakePower);

            flywheelLeft.setPower(gamepad2.right_trigger * 0.65);
            flywheelRight.setPower(gamepad2.right_trigger * 0.65);
            
            if (gamepad2.a) {
                transfer.setPower(0.5);
            } else {
                transfer.setPower(0);
            }
            
            if (gamepad2.b) {
                transfer.setPower(-0.5);
            } else {
                transfer.setPower(0);
            }

        }
    }
}
