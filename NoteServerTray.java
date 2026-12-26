package osrxnotes;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import java.util.Vector;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.Timer;

public class NoteServerTray {

	private static String noteDir = System.getProperty("user.home")+"/.config/osrxnotes/";
	
	private static Timer autoSave = new Timer(30000, new ActionListener() {

		@Override
		public void actionPerformed(ActionEvent e) {
			System.out.println("Auto-Saving...");
			saveNotes();
			System.out.println("Auto-Save complete. Next Auto-Save is in 30 seconds.");
		}
		
	});
	
	
	private static Vector<Note> notes = new Vector<Note>();
	
	public static void loadNotes() {
		System.out.println("Loading notes from files...");
		Vector<String[]> files = NoteFM.loadFiles();
		for (int i=0; i<files.size(); i++)
		{
			Note tempNote = new Note();
			tempNote.getFrame().setBackground(new Color(Integer.parseInt(files.get(i)[0])));
			tempNote.getFrame().getContentPane().setBackground(new Color(Integer.parseInt(files.get(i)[0])));
			//process position (line 2)
			String[] xycoords = files.get(i)[1].split(","); tempNote.getFrame().setLocation(Integer.parseInt(xycoords[0].trim()), Integer.parseInt(xycoords[1].trim()));
	        //process size (line 3) (same stuff as position processing)
			String[] whdata = files.get(i)[2].split(","); tempNote.setSize(Integer.parseInt(whdata[0].trim()), Integer.parseInt(whdata[1].trim()));
			//process text (line 4+)
			tempNote.setText(files.get(i)[3]);
			notes.add(tempNote);
			System.out.println("Loaded note " + (i+1) + " of " + files.size());
		}
	}
	
	public static void deleteNote(Note N) {
		System.out.println("Deletion...");
		for(int i=0; i<notes.size();i++) {
			if(notes.get(i) == N)
			{
				System.out.println("Deleting note " + i);
				notes.remove(i);
				break;
			}
		}
	}
	
	public static void saveNotes() {
		System.out.println("Saving notes...");
		Vector<String[]> files = new Vector<String[]>();
		for (int i=0; i<notes.size(); i++)
		{
			String[] tempNote = new String[4];
			tempNote[0] = notes.get(i).getFrame().getContentPane().getBackground().getRGB()+"";
			tempNote[1] = notes.get(i).getFrame().getX()+","+notes.get(i).getFrame().getY();
			tempNote[2] = notes.get(i).getFrame().getWidth()+","+notes.get(i).getFrame().getHeight();
			tempNote[3] = notes.get(i).getText();
			files.add(tempNote);
		}
		NoteFM.saveFiles(noteDir, files);
	}
	
	public static void runNoteInThread(int i)
	{
		final int finalI = i; //prevents error where i must be final to call notes.get(i)
    	Thread noteThread = new Thread() {
    		public void run()
    		{
    			System.out.println("Starting thread for note " + finalI);
    			try {
    				notes.get(finalI).getFrame().setType(JFrame.Type.UTILITY);
    				notes.get(finalI).getFrame().setVisible(true);
    			} catch (Exception e) {
    				e.printStackTrace();
    			}
    		}
    	};
    	noteThread.start();
	}
	
    public static void main(String[] args) {
    	//lock & tray support check
        if (!SystemTray.isSupported()) {
            System.err.println("No tray support found, exiting.");
            return;
        }
        if(!NoteLockManager.lock()) {
        	System.err.println("Unable to use lock file, maybe another instance is running?");
        	return;
        }

        autoSave.setRepeats(true);
        autoSave.start();
        
        //system tray stuff
        final SystemTray tray = SystemTray.getSystemTray();
        URL imageURL = NoteServerTray.class.getResource("/icon.png");
        Image image = null;
        try {
        	image = new ImageIcon(NoteServerTray.class.getResource("/osrxnotes/notes16.png")).getImage();
        } catch (Exception noIcon) {
        	image = new java.awt.image.BufferedImage(16, 16, java.awt.image.BufferedImage.TYPE_INT_ARGB); //just make a square as a backup
        }

        //menu for the tray
        PopupMenu popup = new PopupMenu();
        MenuItem aboutItem = new MenuItem("About");
        MenuItem newNoteItem = new MenuItem("New Note");
        MenuItem exitItem = new MenuItem("Exit");

        newNoteItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                NoteEditor editor = new NoteEditor();
                String[] noteData = editor.display("Write here...", new Color(230, 230, 150).getRGB()+"");
                if(noteData[2] == "true")
                {
                	Note newNote = new Note();
                	newNote.setText(noteData[0]);
                	newNote.getFrame().getContentPane().setBackground(new Color(Integer.parseInt(noteData[1])));
                	notes.add(newNote);
                	runNoteInThread(notes.size()-1);
                	saveNotes();
                }
            }
        });
        
        aboutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(!About.isRunning)
                	About.main(null);
            }
        });
        
        exitItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Remove the icon from the tray before exiting
            	saveNotes();
                tray.remove(tray.getTrayIcons()[0]);
                for(int i=0; i < notes.size(); i++)
                	notes.get(i).getFrame().dispose();
                System.out.println("Goodbye! :)");
                NoteLockManager.unlock();
                System.exit(0);
            }
        });
        popup.add(newNoteItem);
        popup.add(aboutItem);
        popup.addSeparator();
        popup.add(exitItem);

        TrayIcon trayIcon = new TrayIcon(image, "OS/RX Notes", popup);

        trayIcon.setImageAutoSize(true);

        try {
            tray.add(trayIcon);
        } catch (AWTException e) {
            System.err.println("TrayIcon could not be added: " + e.getMessage());
        }
        
        loadNotes();
        for(int i=0; i<notes.size(); i++)
        {
        	runNoteInThread(i);
        }
    }
}
