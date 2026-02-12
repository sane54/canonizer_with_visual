/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Hindemith;
 

import org.apache.batik.swing.JSVGCanvas;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.File;
import java.util.Random;

/**
 *
 * @author witzg
 */

public class BahtikSVGDisplayStandAlone extends JFrame {

    /**
     * @param args the command line arguments
     * @param g
     */
    private JSVGCanvas canvas = new JSVGCanvas();
    
    
    public BahtikSVGDisplayStandAlone (){

        super("SVG Viewer");
        Random generator = new Random();
        File sf_dir = new File(".\\drawings\\");
        String[] sflist= sf_dir.list();
        //System.out.println(sflist.toString());
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        canvas.setMySize(new Dimension(3000, 3000));
        panel.add("Center", canvas);
        Integer file_index = generator.nextInt(sflist.length);
        String file_path = ".\\drawings\\" + sflist[file_index];
        canvas.loadSVGDocument(file_path);
        this.setContentPane(panel);
        this.pack();
        this.setBounds(150,150, this.getWidth(), this.getHeight());
        
    }
    
    
    public static void main(String[] args) {
        BahtikSVGDisplayStandAlone myDisplay = new BahtikSVGDisplayStandAlone();
        myDisplay.setVisible(true);
    }
    
 
    
}
