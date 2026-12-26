package osrxnotes;

import java.awt.Color;
import java.io.*;
import java.util.Vector;

public class NoteFM {
	
	public static Vector<String[]> loadFiles() {
		return loadFiles(System.getProperty("user.home")+"/.config/osrxnotes/");
	}
	
    public static Vector<String[]> loadFiles(String folderDirectory) {
        Vector<String[]> filesData = new Vector<>();
        File folder = new File(folderDirectory);
        System.out.println("[NoteFM] Opening folder " + folder.getAbsolutePath());
        if(!folder.exists()) //create if doesn't exist
        {
        	folder.mkdirs();
        }

        // Filter exclusively for ".nte" files
        File[] nteFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".nte"));
        if (nteFiles == null) {
            return filesData;
        }

        for (File file : nteFiles) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line1 = reader.readLine();
                String line2 = reader.readLine();
                String line3 = reader.readLine();

                if (line1 == null) line1 = ""+Color.red.getRGB();
                if (line2 == null) line2 = "100";
                if (line3 == null) line3 = "100";

                StringBuilder restOfFile = new StringBuilder();
                String currentLine;
                boolean firstLine = true;
                
                while ((currentLine = reader.readLine()) != null) {
                    if (!firstLine) {
                        restOfFile.append(System.lineSeparator());
                    }
                    restOfFile.append(currentLine);
                    firstLine = false;
                }
                String[] data = new String[] { line1, line2, line3, restOfFile.toString() };
                filesData.add(data);

            } catch (IOException e) {
                System.err.println("Error reading file " + file.getName() + ": " + e.getMessage());
            }
        }

        return filesData;
    }

    public static void saveFiles(String folderDirectory, Vector<String[]> filesData) {
        File folder = new File(folderDirectory);

        if (!folder.exists()) {
            folder.mkdirs();
        }

        File[] existingNteFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".nte"));
        if (existingNteFiles != null) {
            for (File file : existingNteFiles) {
                file.delete();
            }
        }

        if (filesData == null || filesData.isEmpty()) {
        	System.out.println("Nullvector, skipping...");
            return;
        }
        
        int index = 0;
        for (String[] data : filesData) {
            if (data == null || data.length < 4) {
                continue;
            }

            String fileName = "note_" + System.currentTimeMillis() + "_" + (index++) + ".nte"; //random name to avoid conflicts
            File file = new File(folder, fileName);

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write(data[0] != null ? data[0] : "");
                writer.newLine();
                writer.write(data[1] != null ? data[1] : "");
                writer.newLine();
                writer.write(data[2] != null ? data[2] : "");
                writer.newLine();
                writer.write(data[3] != null ? data[3] : "");
            } catch (IOException e) {
                System.err.println("Error writing file " + file.getName() + ": " + e.getMessage());
            }
        }
    }
}