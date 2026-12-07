package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class FlowerIntake {
    private Servo servo;

    public FlowerIntake(HardwareMap hardwareMap) {
        servo = hardwareMap.servo.get("flowerIntake");
    }

    public void up() {
        servo.setPosition(1.0);
    }

    public void down() {
        servo.setPosition(0.0);
    }
}
