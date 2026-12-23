
package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Torreta")
public class SeguidorTorreta extends OpMode {

    private Follower follower;
    private Servo ServoTorreta;

    private final double distanciaCentroServoTorreta = 7.08661;

    private final double targetX = 32;
    private final double targetY = 40;

    private final double minAngle = Math.toRadians(225);
    private final double maxAngle = Math.toRadians(-45);

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        ServoTorreta = hardwareMap.get(Servo.class, "torreta");

        follower.setPose(new Pose(32, 8, Math.toRadians(90)));

    }

    @Override
    public void loop() {

        follower.manual(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                gamepad1.right_stick_x
        );

        follower.update();

        Pose robotPose = follower.pose();
        telemetry.addData("Heading",Math.toDegrees(robotPose.heading()));

        double dxTorretaCentro = Math.cos(robotPose.heading())*distanciaCentroServoTorreta;
        double dyTorretaCentro = Math.sin(robotPose.heading())*distanciaCentroServoTorreta;

        double dx = targetX - robotPose.x() - dxTorretaCentro;
        double dy = targetY - robotPose.y() - dyTorretaCentro;

        telemetry.addData("dxTorretaCentro: ",dxTorretaCentro);
        telemetry.addData("dyTorretaCentro: ", dyTorretaCentro);

        double targetAngle = Math.atan2(dy, dx);

        telemetry.addData("Fase 1: ", Math.toDegrees(targetAngle));

        double turretAngle = targetAngle - robotPose.heading();

        telemetry.addData("Fase 2: ", Math.toDegrees(turretAngle));

        turretAngle = Math.atan2(
                Math.sin(turretAngle),
                Math.cos(turretAngle)
        ) + Math.PI/2 ;
              
        telemetry.addData("Fase 3: ", Math.toDegrees(turretAngle));

        double servoPosition = (turretAngle - minAngle)
                / (maxAngle - minAngle);

        telemetry.addData("Fase 4: ", servoPosition);

        if(servoPosition>=0 && servoPosition<=1){
            ServoTorreta.setPosition(servoPosition);
        }

        telemetry.addData("X: ", robotPose.x());
        telemetry.addData("Y: ", robotPose.y());

        telemetry.update();
    }
}
