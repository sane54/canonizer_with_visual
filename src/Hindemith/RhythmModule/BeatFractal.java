/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Hindemith.RhythmModule;

import java.util.ArrayList;
import org.jfugue.Pattern;
import java.util.Random;
/**
 *
 * @author witzg
 */
public class BeatFractal implements RhythmModule{
    @Override
    public Pattern[] generate(int pieceLength, int numberOfVoices) {
        Pattern VoiceArray [] = new Pattern[numberOfVoices];
        for (int voice = 0; voice < numberOfVoices; voice++) { 
            ArrayList<Boolean> pattern1 = new ArrayList<>(pieceLength);
            ArrayList<Boolean> pattern2 = new ArrayList<>(pieceLength);
            Random choose = new Random();
            for (int i = 0; i < pieceLength; i++) {
                if (choose.nextInt(2)== 0) pattern1.add(Boolean.TRUE);
                else pattern1.add(Boolean.FALSE);
                if (choose.nextInt(2)== 0) pattern2.add(Boolean.TRUE);
                else pattern2.add(Boolean.FALSE);
            }
            Pattern jPattern = new Pattern();
            Pattern bar1 = new Pattern();
            Pattern bar2 = new Pattern();
            for (Boolean beat: pattern1) {
                if (beat) bar1.add("C4q");
                else bar1.add("Rq");
            }
            for (Boolean beat: pattern2) {
                if (beat) bar2.add("C4q");
                else bar2.add("Rq");
            }
            for (Boolean beat: pattern2) {
                if (beat) jPattern.add(bar1);
                else jPattern.add(bar2);
            }
            VoiceArray[voice] = jPattern;
        }
        return VoiceArray;
    }
}
