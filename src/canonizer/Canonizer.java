/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package canonizer;

import Hindemith.MidiOut;
import Hindemith.ModelIncubator;
import canonizer.BahtikSVGDisplay.bahtikPerm;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Sequencer;
import javax.sound.midi.Soundbank;
import javax.sound.midi.Synthesizer;
import org.jfugue.Player;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Owner
 */
public class Canonizer {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws InvalidMidiDataException, IOException, MidiUnavailableException, Exception {
        Random roll = new Random();
        System.out.println("Getting STarted");
        MidiOut.setDevice();
        System.out.println("Finished Midi Setup");
        Synthesizer synth;
        Soundbank soundbank;
        Player player1;
        String dir_string = "/home/piadmin/musicbox/soundfonts/";
        if (System.getProperty("os.name").contains("Windows")) {
            dir_string = 
                "C:\\Users\\witzg\\OneDrive\\Documents\\Soundfonts\\canon_soundfonts\\";
        }
        System.out.println("Getting File");
        File sf_dir = new File(dir_string);
        String[] sflist= sf_dir.list();
        try {
            System.out.println("ME Getting Synth");
            synth = MidiSystem.getSynthesizer();
            System.out.println("Opening Synth");
            synth.open();
            soundbank = synth.getDefaultSoundbank();
            Integer file_index = roll.nextInt(sflist.length);
            String file_path = dir_string + sflist[file_index];
            System.out.println(file_path);
            File sbfile = new File(file_path);
            synth.unloadAllInstruments(soundbank);
            soundbank = MidiSystem.getSoundbank(sbfile);
            Boolean did_it_load = synth.loadAllInstruments(soundbank);
            System.out.println("Yo did it load: " + did_it_load);
        }
        catch (Exception e) {
            System.out.println(e);
            System.out.println("I could not initialize Synth");
            return;
        }
        Integer file_index = roll.nextInt(sflist.length);
        System.out.println("File Index: " + file_index);
        String file_path = dir_string + sflist[file_index];
        System.out.println("File: " + file_path);
        File sbfile = new File(file_path);
        System.out.println("getting synth");
        System.out.println("Loading Soundbank");
        synth.unloadAllInstruments(soundbank);
        soundbank = MidiSystem.getSoundbank(sbfile);
        Boolean did_it_load = synth.loadAllInstruments(soundbank);
        System.out.println("ME did it load: " + did_it_load);
//            javax.sound.midi.Instrument[] instlist = soundbank.getInstruments();
//            for (javax.sound.midi.Instrument inst: instlist){
//                System.out.println(inst.getName());
//            }
        //System.out.println(soundbank.getDescription());
        //System.out.println("is soundbank supported " + synth.isSoundbankSupported(soundbank));
        javax.sound.midi.Instrument[] instlist2 = synth.getLoadedInstruments();
//            for (javax.sound.midi.Instrument inst: instlist2){
//                System.out.println(inst.getName());
//            }
        
        int instlist_len = instlist2.length;
        instlist_len = roll.nextInt(instlist2.length);
        if (instlist_len > 127) instlist_len = 127;
        if (instlist_len < 1) instlist_len = 1;
        Sequencer myseq = Player.getSequencerConnectedToSynthesizer(synth);
        System.out.println(myseq.getDeviceInfo());
        player1 = new Player(myseq);
        
        
        bahtikPerm P = new bahtikPerm();
        
        //P.set_player(player1);
        P.start();
        
        int canon_count = 0;
        String queue_path = "/home/piadmin/musicbox/queue/";
        if (System.getProperty("os.name").contains("Windows"))
            queue_path = ".\\queue\\";
        File q_dir = new File(queue_path);
        String[] qlist= q_dir.list();
        for (String s : qlist) System.out.println(s);
        System.out.println(q_dir.list());
        System.out.println("LOOK AT THIS");
        System.out.println(q_dir.list().length);
        while(true)
        if  (q_dir.list().length < 100) {
            try {
                TimeUnit.SECONDS.sleep(30);
            } catch (InterruptedException ex) {
                Logger.getLogger(Canonizer.class.getName()).log(Level.SEVERE, null, ex);
            }
            switch ( roll.nextInt(5) ){
                case (0):
                    Hindemith.InputParameters.setModeModule("Lydian");
                    break;
                case (1):
                    Hindemith.InputParameters.setModeModule("Minor");
                    break;
                case (2):
                    Hindemith.InputParameters.setModeModule("Atonal (w/o Repeat Notes)");
                    break;
                case (3):
                    Hindemith.InputParameters.setModeModule("Blues");
                    break;
                case (4):
                    Hindemith.InputParameters.setModeModule("Eno");
                    break;
                case (5):
                    Hindemith.InputParameters.setModeModule("Chromatic Tonic");
                    break;
            }
            ///For Debugging
            //Hindemith.InputParameters.setModeModule("Atonal (w/o Repeat Notes)");
            //Hindemith.InputParameters.setModeModule("Blues");
            //if (canon_count < 2) Hindemith.InputParameters.setModeModule("Eno");
            
            switch ( roll.nextInt(9) ){
                case (0):
                    Hindemith.InputParameters.setJames("Drum and Bass Patterns 1");
                    break;
                case (1):
                    Hindemith.InputParameters.setJames("Variable Time Signature Unfunky");
                    break;
                case (2):
                    Hindemith.InputParameters.setJames("Funk Rhythm Patterns 1");
                    break;
                case (3):
                    Hindemith.InputParameters.setJames("BeatFractal");
                    break;
                case (4):
                    Hindemith.InputParameters.setJames("Funk Rhythm Patterns 2");
                    break;
                case (5):
                    Hindemith.InputParameters.setJames("Variable Time Signature Funky");
                    break;
                case (6):
                    Hindemith.InputParameters.setJames("Variable TS Funky Last Hold");
                    break;
                case (7):
                    Hindemith.InputParameters.setJames("Variable TS Funk Riff Multibar");
                    break;
                case (8):
                    Hindemith.InputParameters.setJames("Variable TS Funky Motive");
                    break; 
                case (9):
                    Hindemith.InputParameters.setJames("Variable TS Straight Time");
                    break;                    
            }
            //For Debugging
            
            //Hindemith.InputParameters.setJames("Variable TS Straight Time");
            Hindemith.InputParameters.setTempo(70 + roll.nextInt(200));
//            if (canon_count < 2)
//                Hindemith.InputParameters.setTempo(40);
            
            Integer number_voices = 2 + roll.nextInt(3);
            //For Debugging
            //number_voices = 5;
            
            Hindemith.InputParameters.setPieceLength(2 *(1 + roll.nextInt(3)));
            if (Hindemith.InputParameters.getTempo() < 200 && number_voices > 2)
                Hindemith.InputParameters.setPieceLength(2);
            //For Debugging
            //Hindemith.InputParameters.setPieceLength(8);
            
            String []  voice_array = new String[number_voices];
            byte [] inst_array = new byte[number_voices];
            //Integer [] t_intervals = {2, 4, 5, 7, 9, 11, 12}; //Relevant intervals are 2, 4, 5, 7, 9, 11, 12
            Integer [] t_intervals = {7, 12}; //{2, 4, 7, 12}
            int [] transpose_intervals = new int[number_voices];
            for (int i = 0; i < number_voices; i++){
                voice_array[i] = "tenor";
            }
            transpose_intervals[0] = 0;
            for (int i = 1; i < number_voices; i++){
                transpose_intervals[i] = t_intervals[roll.nextInt(t_intervals.length)];
            }
            for (int i = 0; i < number_voices; i++){
                byte inst_number = (byte)roll.nextInt(instlist_len);
                if (inst_number == 63 || inst_number == 62) inst_number = 61;
                inst_array[i] = inst_number;
            }
            Hindemith.InputParameters.setInstByte(inst_array);
            Hindemith.InputParameters.setVoiceArray(voice_array);
            Hindemith.InputParameters.setTransposeIntervals(transpose_intervals);
            Hindemith.InputParameters.setOverallTranspose(roll.nextInt(5));
            
            try {
                    ModelIncubator mymodel = new ModelIncubator(player1, canon_count);
                    
                }
             catch ( Exception e ){
                 System.out.println("There was an error generating the canon: " + e);
             }
            canon_count++;
            //System.out.println("canon count: " + canon_count);
        }
    }
    
}
