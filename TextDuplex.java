/*
 * TextDuplex.java
 */

/**
 *
 * @author  abj
 */
public class TextDuplex {
    
    public static void main (String[] args){
        
        AudioReceiver receiver = new AudioReceiver();
        audioSender sender = new audioSender();
        
        receiver.start();
        sender.start();
        
    }
    
}
