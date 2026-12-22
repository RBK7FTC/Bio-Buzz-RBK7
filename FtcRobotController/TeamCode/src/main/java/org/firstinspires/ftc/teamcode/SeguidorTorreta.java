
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

    private final double targetX = 70.75;
    private final double targetY = 70.75;

    private final double minAngle = Math.toRadians(0);
    private final double maxAngle = Math.toRadians(270);
    private double radianesCampoARadianesRobot(double radianesCampo){
        return radianesCampo - Math.toRadians(45);
    }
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
                gamepad1.left_stick_x,
                gamepad1.right_stick_x
        );

        follower.update();

        Pose robotPose = follower.pose();
        telemetry.addData("Heading",robotPose.heading());

        double dx = targetX - robotPose.x();
        double dy = targetY - robotPose.y();

        double targetAngle = Math.atan2(dy, dx);

        telemetry.addData("Fase 1: ", targetAngle);

        double turretAngle = targetAngle - robotPose.heading();

        telemetry.addData("Fase 2: ", targetAngle);

        turretAngle = Math.atan2(
                Math.sin(turretAngle),
                Math.cos(turretAngle)
        );
              
        telemetry.addData("Fase 3: ", turretAngle);

        double servoPosition = (turretAngle - minAngle)
                / (maxAngle - minAngle);

        telemetry.addData("Fase 4: ", servoPosition);

        servoPosition = Range.clip(servoPosition, 0.0, 1.0);

        telemetry.addData("Fase 5: ", servoPosition);

        ServoTorreta.setPosition(radianesCampoARadianesRobot(servoPosition));

        telemetry.addData("X: ", robotPose.x());
        telemetry.addData("Y: ", robotPose.y());
        telemetry.addData("Angulo: ", Math.toDegrees(turretAngle));
        telemetry.addData("Servo: ", servoPosition);

        telemetry.update();
    }
}
