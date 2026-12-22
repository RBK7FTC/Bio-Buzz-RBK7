package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.Constants;
@TeleOp(name = "Octavio")
public class Octavio extends LinearOpMode {
    private Servo ServoTorreta;

    private Follower follower;

    private float posicionServo;

    @Override
    public void runOpMode(){
        init_();

        waitForStart();
        while(opModeIsActive()){
            loop_();
        }
    }


    public void init_() {

        follower = Constants.create(hardwareMap);
        ServoTorreta = hardwareMap.get(Servo.class, "torreta");

        follower.setPose(new Pose(32, 8, Math.toRadians(90)));

    }


    public void loop_(){

        follower.manual(
                -gamepad1.left_stick_y,
                gamepad1.left_stick_x,
                gamepad1.right_stick_x
        );
        follower.update();




    }



}
