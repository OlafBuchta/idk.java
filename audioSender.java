/*
 * TextSender.java
 */

/**
 *
 * @author  abj
 */
import java.net.*;
import java.io.*;
import java.nio.ByteBuffer;
import java.util.Vector;

import CMPC3M06.AudioRecorder;

import javax.sound.sampled.LineUnavailableException;

public class audioSender implements Runnable {

    static DatagramSocket sending_socket;

    public void start() {
        Thread thread = new Thread(this);
        thread.start();
    }

    public void run() {

        //***************************************************
        //Port to send to
        int PORT = 55555;
        //IP ADDRESS to send to
        InetAddress clientIP = null;
        try {
            clientIP = InetAddress.getByName("localhost");
        } catch (UnknownHostException e) {
            System.out.println("ERROR: TextSender: Could not find client IP");
            e.printStackTrace();
            System.exit(0);
        }
        //***************************************************

        //***************************************************
        //Open a socket to send from
        //We dont need to know its port number as we never send anything to it.
        //We need the try and catch block to make sure no errors occur.

        //DatagramSocket sending_socket;
        try {
            sending_socket = new DatagramSocket();
        } catch (SocketException e) {
            System.out.println("ERROR: TextSender: Could not open UDP socket to send from.");
            e.printStackTrace();
            System.exit(0);
        }
        //***************************************************

        //***************************************************
        //Get a handle to the Standard Input (console) so we can read user input

        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        //***************************************************

        //***************************************************
        //Main loop.

        boolean running = true;


        try {

            Vector<byte[]> voiceVector = new Vector<byte[]>();

            AudioRecorder recorder = new AudioRecorder();
            int recordTime = 1500;


            for (int i = 0; i < Math.ceil(recordTime / 0.032); i++) {

                int key = 10000000;

                byte[] block = recorder.getBlock();

                ByteBuffer unwrapEncrypt = ByteBuffer.allocate(block.length);

                ByteBuffer buffer = ByteBuffer.wrap(block);
                for ( int j = 0; j < block.length/4; j++ ) {
                    int fourByte = buffer.getInt();
                    fourByte = fourByte ^ key;
                    unwrapEncrypt.putInt(fourByte);
                }
                byte[] encryptedBlock = unwrapEncrypt.array();

                DatagramPacket packet =
                        new DatagramPacket(encryptedBlock, encryptedBlock.length, clientIP, PORT);

                sending_socket.send(packet);

            }

            recorder.close();

        } catch (IOException e) {
            e.printStackTrace();
        } catch (LineUnavailableException e) {
            throw new RuntimeException(e);
        }
        sending_socket.close();


    }


    }


