
package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Torreta")
@Config
public class SeguidorTorretaServo extends OpMode {

    private Follower follower;
    private DcMotor motorTorreta;


    private final double distanciaCentroServoTorreta = 2.8;

    private static final double ticksPorVuelta = 28.0 * 4;

    public static double power = 0;
    public static double targetTicks = 0;
    public static double currentTicks = 0;

    public static double offSetX = 0;

    public static double offSetY = 0;




    public static double targetX = 32;
    public static double targetY = 40;

    private final double minAngle = Math.toRadians(225);
    private final double maxAngle = Math.toRadians(-45);

    private final double reduccionTotal = 2.896551724137931 * 5.230769230769231;

    private Telemetry dashboardTelemetry;

    TelemetryPacket   robotPacket = new TelemetryPacket(false);

    class Rotacion{
        double centroX;
        double centroY;
        double angulo;

        Rotacion(double _centroX, double _centroY, double _angulo){
            centroX = _centroX;
            centroY = _centroY;
            angulo = _angulo;
        }
    }
    private void drawCircle(double posicionX,double posicionY, Rotacion rotacion, int radio, String color){
        robotPacket.fieldOverlay()
                .setFill(color)
                .setTranslation(0,-72)
                .fillCircle(72, 72, radio);
    }

    private void drawRectangle(double posicionX, double posicionY, Rotacion rotacion, double ancho, double alto, String color ){
        robotPacket.fieldOverlay()
                .setFill(color)
                .setTranslation(0,0)
                .setRotation(-Math.PI/2)
                .setTranslation(rotacion.centroX, rotacion.centroY)
                .setRotation(rotacion.angulo)
                .setTranslation(-72,72)
                .fillRect(posicionX + ancho/2, -posicionY - alto/2, ancho, alto);
    }

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);

        motorTorreta = hardwareMap.get(DcMotor.class, "motorTorreta");
        motorTorreta.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motorTorreta.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motorTorreta.setTargetPosition(0);
        motorTorreta.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        motorTorreta.setPower(1);


        follower.setPose(new Pose(32, 8, Math.toRadians(90)));

        FtcDashboard dashboard = FtcDashboard.getInstance();
        dashboardTelemetry = dashboard.getTelemetry();


    }

    @Override
    public void loop() {

        dashboardTelemetry.addData("angulo objetivo", targetTicks);
        dashboardTelemetry.addData("angulo actual", currentTicks);
        dashboardTelemetry.addData("power",power );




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

        telemetry.addData("targetAngle 1: ", Math.toDegrees(targetAngle));

        targetTicks = targetAngle - robotPose.heading();

        telemetry.addData("targetTicks 2: ", Math.toDegrees(targetTicks));

        targetTicks = Math.atan2(
                Math.sin(targetTicks),
                Math.cos(targetTicks)
        ) /*+ Math.PI/2*/ ;
              
        telemetry.addData("fixed targetTicks: ", Math.toDegrees(targetTicks));

        targetTicks = (Math.round(14*(targetTicks/Math.PI+1)))*4;
        int ticks = (int) targetTicks;
        motorTorreta.setTargetPosition(ticks);
        

//mapea un angulo en radeanes de -PI a PI de 0 a 1

       /* double servoPosition = (targetTicks - minAngle)
                / (maxAngle - minAngle);

        telemetry.addData("Fase 4: ", servoPosition);
        if(servoPosition>=0 && servoPosition<=1){
            ServoTorreta.setPosition(servoPosition);
        }
*/


        telemetry.addData("X: ", robotPose.x());
        telemetry.addData("Y: ", robotPose.y());

        telemetry.update();


        robotPacket = new TelemetryPacket();
        robotPacket.fieldOverlay()
                    .drawImage("/images/Field.png", 0,0,144,144);

        /*
                    .setTranslation(robotPose.x() - 70.75, robotPose.y() - 70.75)
                    .setFill("blue")
                    .setRotation(0)
                    .fillRect(offSetX-9, offSetY-9, 18, 18)
                    .setFill("red")
                    .fillCircle(dxTorretaCentro,
                            dyTorretaCentro ,
                            2)
                    .setFill("green")
                    .setTranslation(0,0)
                    .fillCircle(0 , 72, 5);
*/

            drawCircle(0,141, new Rotacion(0,0,0), 5, "green");
            //drawRectangle(robotPose.x(), robotPose.y(), new Rotacion(0, 0, Math.PI/2),18,18,"blue" );
            FtcDashboard dashboard = FtcDashboard.getInstance();

            dashboard.sendTelemetryPacket(robotPacket);
            //dashboard.sendTelemetryPacket(turretPacket);

            robotPacket.fieldOverlay().setRotation(-Math.PI/2);

            dashboardTelemetry.update();

    }
}
