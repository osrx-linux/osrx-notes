package osrxnotes;

import java.io.File;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;

public class NoteLockManager {
    private static File file;
    private static FileChannel channel;
    private static FileLock lock;
    
    public static void unlock() {
    	try {
            if (lock != null) lock.release();
            if (channel != null) channel.close();
            if (file != null) file.delete();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static boolean lock() {
        try {
            file = new File(System.getProperty("java.io.tmpdir"), "osrxnotes.lock");
            channel = new RandomAccessFile(file, "rw").getChannel();
            lock = channel.tryLock();
            return lock != null;
        } catch (Exception e) {
            return false;
        }
    }
}
