package org.firstinspires.ftc.teamcode.opmode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
import com.seattlesolvers.solverslib.hardware.motors.MotorGroup;

@Autonomous(group = "Pedro-free")
public class LeaveLinear extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {
        MotorGroup drive = new MotorGroup(
                new MotorEx(hardwareMap, "fl").setInverted(true),
                new MotorEx(hardwareMap, "bl").setInverted(true),
                new MotorEx(hardwareMap, "fr").setInverted(false),
                new MotorEx(hardwareMap, "br").setInverted(false)
        );
        drive.setRunMode(Motor.RunMode.RawPower);
        waitForStart();
        while(opModeIsActive()) {
            drive.set(0.5);
        }
    }
}
