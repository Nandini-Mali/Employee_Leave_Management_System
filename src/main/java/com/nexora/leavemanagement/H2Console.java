package com.nexora.leavemanagement;

import org.h2.tools.Server;

public class H2Console {

    public static void main(String[] args) {

        try {
            Server server = Server.createWebServer(
                    "-web",
                    "-webPort", "8082"
            ).start();

            System.out.println("H2 Console Started!");
            System.out.println("Open http://localhost:8082");
            System.out.println("Server: " + server.getURL());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
