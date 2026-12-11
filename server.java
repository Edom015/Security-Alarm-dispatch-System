package alarm;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JOptionPane;

public class server implements Runnable {

    static final int port = 4321;
    static final Object lock = new Object();
    static volatile String address = "No alarms";
    static volatile boolean dispatch = false;
    static volatile String guardAction = "No action";
    static volatile int userIn;

    Socket socket;

    server(Socket socket) {
        this.socket = socket;
    }

    static synchronized void log(String text) {
        System.out.println(text);
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        try (FileWriter fw = new FileWriter("alarm_log.txt", true)) {
            fw.write("[" + time + "] " + text + "\n");
        } catch (IOException e) {
            System.out.println("Could not write to log file");
        }
    }

    public void run() {
        try {
            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            String clientType = in.readUTF();
            if (clientType.equals("Home")) {
                handleHome(in);
            } else if (clientType.equals("Guard")) {
                handleGuard(in, out);
            }
            socket.close();
        } catch (IOException e) {
            System.out.println("Connection error: " + e.getMessage());
        }
    }

    void handleHome(DataInputStream in) throws IOException {
        String houseAddress = in.readUTF();
        synchronized (lock) {
            if (!address.equals("No alarms")) {
                log("Alarm at " + houseAddress + " ignored, another alarm is active");
                return;
            }
            address = houseAddress;
        }
        log("address = " + address);
        userIn = JOptionPane.showConfirmDialog(null, "Must a guard be dispatched to the client?",
                "Select an Option", JOptionPane.YES_NO_CANCEL_OPTION);
        if (userIn == JOptionPane.YES_OPTION) {
            dispatch = true;
            log("Guard dispatched to " + address);
        } else {
            log("No guard dispatched to " + address);
            address = "No alarms";
        }
    }

    void handleGuard(DataInputStream in, DataOutputStream out) throws IOException {
        if (dispatch) {
            out.writeUTF(address);
        } else {
            out.writeUTF("No alarms");
        }
        guardAction = in.readUTF();
        if (!guardAction.equals("No action")) {
            log(guardAction);
        }
        if (guardAction.equals("House is save")) {
            address = "No alarms";
            dispatch = false;
        }
    }

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            log("Control room server running on port " + port);
            while (true) {
                Socket client = serverSocket.accept();
                new Thread(new server(client)).start();
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}