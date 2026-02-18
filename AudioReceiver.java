import java.io.IOException;
import java.net.*;
import CMPC3M06.AudioPlayer;
import javax.sound.sampled.LineUnavailableException;
import java.util.Arrays;
import java.util.Vector;
import java.util.Iterator;
import java.nio.ByteBuffer;


public class AudioReceiver implements Runnable{
    static DatagramSocket receiving_socket;

    public void start(){
        Thread thread = new Thread(this);
        thread.start();
    }

    public void run(){
        int PORT=55555;
        try {
            receiving_socket = new DatagramSocket(PORT);
        } catch (SocketException e) {
            throw new RuntimeException(e);
        }
        AudioPlayer player = null;
        try {
            player = new AudioPlayer();
        } catch (LineUnavailableException e) {
            throw new RuntimeException(e);
        }

        boolean running=true;
        while(running){
            try{
                byte[] block = new byte[512];

                DatagramPacket packet=new DatagramPacket(block,0,512);

                receiving_socket.receive(packet);

                int key = 10000000;

                ByteBuffer unwrapDecrypt = ByteBuffer.allocate(block.length);

                ByteBuffer cipherText = ByteBuffer.wrap(block);
                for(int j = 0; j < block.length/4; j++) {
                    int fourByte = cipherText.getInt();
                    fourByte = fourByte ^ key; // XOR decrypt
                    unwrapDecrypt.putInt(fourByte);
                }
                byte[] decryptedBlock = unwrapDecrypt.array();


                player.playBlock(decryptedBlock);


            } catch (IOException e) {
                throw new RuntimeException(e);
            }


        }
        receiving_socket.close();
    }
}
