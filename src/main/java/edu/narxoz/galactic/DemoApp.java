package edu.narxoz.galactic;

import edu.narxoz.galactic.bodies.Planet;
import edu.narxoz.galactic.bodies.SpaceStation;
import edu.narxoz.galactic.cargo.Cargo;
import edu.narxoz.galactic.dispatcher.Dispatcher;
import edu.narxoz.galactic.dispatcher.Result;
import edu.narxoz.galactic.drones.HeavyDrone;
import edu.narxoz.galactic.drones.LightDrone;
import edu.narxoz.galactic.task.DeliveryTask;

public class DemoApp {

    public static void main(String[] args) {

        var earth = new Planet("Earth", 0, 0, "Nitrogen-Oxygen");
        var station = new SpaceStation("ISS", 30, 40, 5);

        var cargo = new Cargo(20.0, "Metal parts");

        var light = new LightDrone("L-1", 10.0);
        var heavy = new HeavyDrone("H-1", 50.0);

        var dispatcher = new Dispatcher();

        // 1) failure to assign overweight cargo to LightDrone
        var task1 = new DeliveryTask(earth, station, cargo);
        Result r1 = dispatcher.assignTask(task1, light);
        System.out.println("1) assign to LightDrone: ok=" + r1.ok() + ", reason=" + r1.reason());

        // 2) success with HeavyDrone
        var task2 = new DeliveryTask(earth, station, cargo);
        Result r2 = dispatcher.assignTask(task2, heavy);
        System.out.println("2) assign to HeavyDrone: ok=" + r2.ok() + ", reason=" + r2.reason());

        // 3) estimated time
        System.out.println("3) estimated time (min): " + task2.estimateTime());

        // 4) completion result + final statuses
        Result r3 = dispatcher.completeTask(task2);
        System.out.println("4) complete: ok=" + r3.ok() + ", reason=" + r3.reason());
        System.out.println("Final: droneStatus=" + heavy.getStatus() + ", taskState=" + task2.getState());
    }
}
