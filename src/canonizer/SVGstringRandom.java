/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package canonizer;

import java.io.*;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;


//import javax.swing.JFileChooser;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
/**
 *
 * @author witzg
 */
public class SVGstringRandom {
    
    static Random roll = new Random();
    static int id_inc = 0; /* Used to increment the path id*/
    static int tol = 12; 
        /* Pixel unit increment size limit
        - for calculating initial animation position */
    static int min = 5;
        /* Pixel unit increment size minimum 
        - for calculating  initial animation position */
    static boolean do_i_insert = false;
        /* controls whether you insert animation  */
    static int ipt = 2; /* insertion probability threshold */
    //static String linux_dir = "/home/piadmin/musicbox/drawings/";
    static String linux_dir = "/home/jw/Desktop/Arny_Video_Show/drawings/";
    static String windows_dir = ".\\drawings\\";
    static Pattern center_regex = 
                Pattern.compile("M\\s*(\\d*\\.\\d*)\\,(\\d*\\.\\d*)\\s");
    static  Pattern sub_path_regex = 
                Pattern.compile("((\\s*M.*?[Zz]\\s*)*(\\s*m.*?[Zz]\\s*)+)M");


    public String remove_prefix(String text, String prefix) {
        if (text.startsWith(prefix))
                return text.substring(prefix.length(), text.length());
        System.out.println(text.substring(0,20) + 
                " does not start with " + prefix.substring(0,20));
        return text;
    }    
    
    public String SVGStringMake(int tempo) throws FileNotFoundException{
        File file = getDrawing();
        //if (roll.nextInt(2) ==0) return insert_animation_graphic_tag(file, tempo);
        return insertAnimation(file, tempo);
    }
    
    public File getDrawing() {
        String dir_string = linux_dir;
        if (System.getProperty("os.name").contains("Windows")) {
            dir_string = windows_dir;             
        }
        File sf_dir = new File(dir_string);
        String[] sflist= sf_dir.list();
        Integer file_index = roll.nextInt(sflist.length);
        String file_path = dir_string + sflist[file_index];
        return new File(file_path);    
    }

    
    public String insertAnimation(File f, int tempo)throws FileNotFoundException {
        ArrayList<String> pathinfo = new ArrayList();
        ArrayList<String> sub_path_list = new ArrayList();
        ArrayList<String> boilerplate_list = new ArrayList();
        ArrayList<String> post_boilerplate_list = new ArrayList();
        ArrayList<String> path_list= new ArrayList();
        Boolean pathsignal = false;
        String new_path_string; 
        Scanner sc = new Scanner(f);
        String path_drawing_string = "";
        Boolean graphic_tag = false;
        
        if (roll.nextInt(2) ==0) graphic_tag = true;
        while (sc.hasNextLine()) {
            String myline = sc.nextLine();
            if (myline.contains("<path")) {
                pathsignal = true;
            }
            else if (myline.startsWith("d=")
                    || myline.contains(" d=") && pathsignal){
                if (graphic_tag) path_drawing_string = myline.strip();
                else sub_path_list = extractSubPath(myline, sub_path_list);
            }
            else if (myline.contains("/>")) {
                if(pathsignal == false){
                    boilerplate_list.add(myline);
                    continue;
                }
                pathsignal = false;
                
                if (graphic_tag) {
                    new_path_string = buildPathGTag(pathinfo, path_drawing_string);         
                    path_list.add(new_path_string);
                    id_inc++;
                }
                else {
                    for (String path : sub_path_list) {                  
                        Coordinate my_co = findCenter(path);
                        new_path_string = buildPath(pathinfo, 
                                       path, my_co.x_string, 
                                       my_co.y_string, tempo);
                        path_list.add(new_path_string);
                        id_inc++;
                    }                    
                }
                path_drawing_string = "";
                sub_path_list.clear();
                pathinfo.clear();
            }
            else if (myline.contains("</g>") || myline.contains("</svg>"))
                post_boilerplate_list.add(myline);
            else if (pathsignal && !myline.contains("id")) pathinfo.add(myline);
            else
                boilerplate_list.add(myline);
        }         
        String svg_text = buildSVG (boilerplate_list, post_boilerplate_list, path_list);
        return svg_text;        
    }
       
    
    public  ArrayList<String> extractSubPath(String myline, ArrayList<String> sub_path_list) {
        myline = myline.strip();
        myline = myline.replace("\"", " ");
        myline = remove_prefix(myline, "d=");
        while (true) {
            Matcher matcher = sub_path_regex.matcher(myline);
            boolean matchFound = matcher.find();
            if(matchFound) {
              sub_path_list.add(matcher.group(1));
              myline = remove_prefix(myline, matcher.group(1));

            } 
            else {
              //System.out.println("Match not found");
              break;              
            }
        }
        return sub_path_list;
    }
    
    
    public static Coordinate findCenter(String path) {
        Coordinate my_co = new Coordinate();
        String ctrx = "100";
        String ctry = "100";
        Matcher matcher2 = center_regex.matcher(path);
        boolean matchFound2 = matcher2.find();
         if (matchFound2) {
             ctrx = matcher2.group(1);
             ctry = matcher2.group(2);

         }
        my_co.x_string = ctrx;
        my_co.y_string = ctry;
        return my_co;
    }
    
    public static String insertRandomColor(String path) {
        
        path = path + "\" fill=\"rgb(" + roll.nextInt(255) + ", "
                                       + roll.nextInt(255) + ", "
                                       + roll.nextInt(255) + ")\" ";
        return path;
    }
    

    

    
    

    public static String buildSVG ( ArrayList<String> boilerplate_list,
            ArrayList<String> post_boilerplate_list, ArrayList<String> path_list) {
        String svg_text = "";
        for (String path : boilerplate_list) 
            svg_text = svg_text + path + "\n";
        for (String path : path_list)
            svg_text = svg_text + path + "\n";
        for (String path : post_boilerplate_list)
            svg_text = svg_text + path + "\n";
        
        return svg_text;
    }
    

    public static String buildPath(ArrayList<String> pathinfo, 
                                   String path, String ctrx, 
                                   String ctry, int tempo) {
        String new_path_string = "<path \nid=\"path3" + id_inc;
        new_path_string = insertRandomColor(new_path_string) + "\n";
        for (String item : pathinfo) {
            new_path_string = 
                    new_path_string + item.strip() + "\n";
        }
        Integer mult = -1;
        if (roll.nextInt(2) == 0) mult = 1;
        Integer vert_trans = (roll.nextInt(tol)+ min)*mult;
        Integer horiz_trans = (roll.nextInt(tol)+min)*mult;
        String animate_string3 = createAnimationString(tempo, ctrx, 
                ctry, vert_trans, horiz_trans);
        new_path_string = 
            new_path_string + "d=\"" + path.strip() + "\"\n>\n" + 
                  animate_string3 + "\n</path>"; 
       return new_path_string;            
    }

    
    public static String buildPathGTag(ArrayList<String> pathinfo, String path_drawing_string) {
        String new_path_string = "<path \nid=\"path3" + id_inc + "\" " + "\n";
        if (roll.nextInt(ipt) != 0) { /*animate w 1 in ipt probability*/
            do_i_insert = true;
            new_path_string = "<g> \n" + new_path_string;
        }
        for (String item : pathinfo) {
            new_path_string = new_path_string + item.strip() + "\n";
        }
        new_path_string = new_path_string + path_drawing_string.strip()
                        + "\n>\n</path>\n";
        if (do_i_insert) {
            Integer mult = -1;
            if (roll.nextInt(2) == 0) mult = 1;
            Integer vert_trans = (roll.nextInt(tol)+ min)*mult;
            Integer horiz_trans = (roll.nextInt(tol)+min)*mult;            
            String animate_string3 = createGTagAnimationString(vert_trans, horiz_trans );
            new_path_string = new_path_string + animate_string3 + "\n</g>";
            do_i_insert = false;
        }
        return new_path_string;   
    }

    public static String createAnimationString(int tempo, String ctrx, String ctry,
                                               Integer vert_trans, Integer horiz_trans) {
        Integer my_inc = roll.nextInt(tempo);
        int inc_duration = (int)60000/tempo;
        String type_string = "\"rotate\"";
        String values_string = "values=\"0 " 
                + ctrx + " " + ctry + "; " + 
                vert_trans + " " + ctrx + " " + ctry + "; " + 
                "0 " + ctrx + " " + ctry + "\"";
        int animation_chooser = roll.nextInt(5);
        if (animation_chooser == 0) {
            type_string = "\"translate\"";
            values_string = "values=\"0 0; " +
                    vert_trans + " " + horiz_trans + "; 0 0\"";
        }
        if (animation_chooser == 1) {
            type_string = "\"scale\"";
            values_string = "values=\"0 0; " + vert_trans +
                    " " + horiz_trans + "; 0 0\"";
        }
        if (animation_chooser == 2) {
            type_string = "\"skewX\"";
            values_string = "values=\"0; " + horiz_trans + "; 0\"";
        }
        if (animation_chooser == 3) {
            type_string = "\"scale\"";
            values_string = "values=\"0; " + vert_trans + "; 0\"";
        }                           
        String animate_string3 = 
                "<animateTransform attributeName=\"transform\"" +
                " attributeType=\"XML\"" + 
                " type=" + type_string + " " + values_string + 
                " dur=\"" + my_inc*inc_duration + "ms\"" + 
                " repeatCount=\"indefinite\"/>";
        return animate_string3;
    }

     
    public static String createGTagAnimationString(Integer vert_trans,
            Integer horiz_trans ) {
        Integer dur_limit = 1 + roll.nextInt(30); /* duration limit */                                      
        String animate_string3 ="\n<animateMotion ";
        animate_string3+="dur=\""+ (1 + roll.nextInt(dur_limit)) + "s\" ";
        animate_string3+= "repeatCount=\"indefinite\" \n";
        animate_string3+= "path=\"M" + horiz_trans + "," + vert_trans + " c" +
        roll.nextInt(50)+","+ roll.nextInt(50) +" "+
        roll.nextInt(50)+","+ roll.nextInt(50) +" "+
        roll.nextInt(50)+","+ roll.nextInt(50) +"z\" />\n";
        
        return animate_string3;
    }

public static class SVGComponentLists {
        ArrayList<String> pathinfo = new ArrayList();
        ArrayList<String> boilerplate_list = new ArrayList();
        ArrayList<String> post_boilerplate_list = new ArrayList();
        ArrayList<String> path_list= new ArrayList();
        String path_drawing_string = "";  
    }

public static class Coordinate {
    String x_string;
    String y_string;           
}
    
}
