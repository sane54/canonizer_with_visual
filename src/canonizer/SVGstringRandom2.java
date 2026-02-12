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
public class SVGstringRandom2 {
    
    static Random roll = new Random();
    
//    final JFileChooser fc = new JFileChooser
//        ("C:\\Users\\witzg\\OneDrive\\Documents\\Animation\\");

    public String remove_prefix(String text, String prefix) {
        if (text.startsWith(prefix))
                return text.substring(prefix.length(), text.length());
        System.out.println(text.substring(0,20) + 
                " does not start with " + prefix.substring(0,20));
        return text;
    }    
    
    public String SVGstringMake(int tempo) throws FileNotFoundException{
        String dir_string = "/home/piadmin/musicbox/drawings/";
        if (System.getProperty("os.name").contains("Windows")) {
            dir_string = // "drawings\\";
                "C:\\Users\\witzg\\OneDrive\\Documents\\Animation\\"; 
            //"C:\\Users\\witzg\\OneDrive\\Documents\\Art\\CamScanner\\Animate\\SVG\\try\\";
        }
        File sf_dir = new File(dir_string);
        String[] sflist= sf_dir.list();
        Integer file_index = roll.nextInt(sflist.length);
        String file_path = dir_string + sflist[file_index];
        File file = new File(file_path);
        System.out.println("FILENAME ");
        return insert_animation_graphic_tag(file, tempo);    
    }
    
    public String insert_animation(File f, int tempo) throws FileNotFoundException {
        System.out.println(f.getName());
        String svgText = new String();
        ArrayList<String> pathinfo = new ArrayList();
        ArrayList<String> sub_path_list = new ArrayList();
        ArrayList<Double> sub_path_h_pos_list = new ArrayList();
        ArrayList<Double> sub_path_v_pos_list = new ArrayList();
        ArrayList<String> boilerplate_list = new ArrayList();
        ArrayList<String> post_boilerplate_list = new ArrayList();
        ArrayList<String> path_list= new ArrayList();
//        Pattern sub_path_regex = 
//                Pattern.compile("((\\s*M.*?[Zz]\\s*)*(\\s*m.*?[Zz]\\s*)+)M");
        Pattern sub_path_regex = 
                Pattern.compile("(\\s*[Mm].*?[Zz]\\s*)");
        Pattern center_regex = 
                Pattern.compile("[Mm]\\s*(-*\\d*\\.\\d*)\\,(-*\\d*\\.\\d*)\\s*(.*?[Zz]\\s*)");
        Boolean pathsignal = false;
        String new_path_string = "<path \n";
        int id_inc = 0;
        int tol = 12;
        int min = 5;
        int inc_duration = (int)60000/tempo;

        Scanner sc = new Scanner(f);
        ArrayList <String> filedata = new ArrayList();
        double v_pos = 0.00;
        double h_pos = 0.00;
        while (sc.hasNextLine()) filedata.add(sc.nextLine());
        for (String myline : filedata){
            if (myline.contains("<path")) {
                pathsignal = true;
                System.out.println("found start of path " + "in " + f.getName());
                v_pos = 0.00;
                h_pos = 0.00;
            }
            else if (myline.startsWith("d=")
                    || myline.contains(" d=") && pathsignal){
                myline = myline.strip();
                System.out.println("found d= ");
                myline = myline.replace("\"", " ");
                myline = remove_prefix(myline, "d=");
                while (true) {
                    Matcher matcher = sub_path_regex.matcher(myline);
                    boolean matchFound = matcher.find();
                    if(matchFound) {                        
                        Matcher matcher3 
                            = center_regex.matcher(matcher.group(1));
                        boolean matchFound3 = matcher3.find();
                        if (matchFound3) {
                            if(matcher.group(1).contains("M")) {
                                h_pos = Double.parseDouble(matcher3.group(1));
                                v_pos = Double.parseDouble(matcher3.group(2));
                                System.out.println
                                    ("I found M " + h_pos + ", "+ v_pos);
                            }
                            else{
                                h_pos = 
                                  h_pos + Double.parseDouble(matcher3.group(1));
                                v_pos = 
                                  v_pos + Double.parseDouble(matcher3.group(2));
                                System.out.println
                                    ("I found m " + h_pos + ", "+ v_pos);
                            }
                        String posString = "M" + h_pos + "," + v_pos + " " ;
                        sub_path_list.add(posString + matcher3.group(3));                        
                        }
                        
                        else {
                            System.out.println("match3 not found");
                        }
                        
                        sub_path_h_pos_list.add(h_pos);
                        sub_path_v_pos_list.add(v_pos);
                        
                        //System.out.println("Match found");


                    
                        myline = remove_prefix(myline, matcher.group(1));

                    } 
                    else {
                      System.out.println("Match not found");
                      break;              
                    }
                }
            }
            else if (myline.contains("/>")) {
                if(pathsignal == false){
                    boilerplate_list.add(myline);
                    continue;
                }
                pathsignal = false;
                for (int s = 0; s<sub_path_list.size(); s++) {
                    String path = sub_path_list.get(s);
                    //System.out.println(path);
                    String ctrx = "" + sub_path_h_pos_list.get(s);
                    String ctry = "" + sub_path_v_pos_list.get(s);
                    Matcher matcher2 = center_regex.matcher(path);
                    boolean matchFound2 = matcher2.find();
                    if (matchFound2) {
                        ctrx = matcher2.group(1);
                        ctry = matcher2.group(2);
                        System.out.println("found " + ctrx + ", "+ ctry);
                    }
                    else {
                        System.out.println("Could not find ctrx and ctry");
                        ctrx = "" + roll.nextInt(2000);
                        ctry = "" + roll.nextInt(1000);
                    }
                    new_path_string = 
                                "<path \nid=\"path3" + id_inc + " \" "
//                                "\" fill=\"rgb(" + roll.nextInt(255) + ", "
//                                                 + roll.nextInt(255) + ", "
//                                                 + roll.nextInt(255) + ")\" "
                                + "\n";
                    for (String item : pathinfo) {
                        new_path_string = 
                                new_path_string + item.strip() + "\n";
                    }

                    Integer my_inc = roll.nextInt(10);
                    Integer switcher = roll.nextInt(2);
                    Integer mult = -1;
                    if (switcher == 0) mult = 1;
                    String type_string = "\"rotate\"";
                    Integer vert_trans = (roll.nextInt(tol)+ min)*mult;
                    Integer horiz_trans = (roll.nextInt(tol)+min)*mult;
                    String values_string = "values=\"0 " 
                            + ctrx + " " + ctry + "; " + 
                            vert_trans + " " + ctrx + " " + ctry + "; " + 
                            horiz_trans + " " + ctrx + " " + ctry + "\"";
                    int animation_chooser = roll.nextInt(5);
                    if (animation_chooser == 0) {
                        type_string = "\"translate\"";
                        values_string = "values=\"0 0; " + 
                                vert_trans + " " + horiz_trans + "; 0 0\"";
                    }
//                    if (animation_chooser == 1) {
//                        type_string = "\"scale\"";
//                        values_string = "values=\"0 0; " + vert_trans +
//                                " " + horiz_trans + "; 0 0\"";
//                    }
                    if (animation_chooser == 2) {
                        type_string = "\"skewX\"";
                        values_string = "values=\"0; " + horiz_trans + "; 0\"";
                    }
                    if (animation_chooser == 3) {
                        type_string = "\"skewY\"";
                        values_string = "values=\"0; " + vert_trans + "; 0\"";
                    }                            

                    String animate_string3 = 
                            "<animateTransform attributeName=\"transform\"" +
                            " attributeType=\"XML\"" + 
                            " type=" + type_string + " " + values_string + 
                            " dur=\"" + my_inc*inc_duration + "ms\"" + 
                            " repeatCount=\"indefinite\"/>";
                    new_path_string = 
                        new_path_string + "d=\"" + path.strip() + "\"\n>\n" + 
                              animate_string3 + "\n</path>";
                    id_inc++;
                    path_list.add(new_path_string);            
                }
                sub_path_list.clear();
                pathinfo.clear();
            }
            else if (myline.contains("</g>") || myline.contains("</svg>"))
                post_boilerplate_list.add(myline);
            else if (pathsignal && !myline.contains("id")) pathinfo.add(myline);
            else
                boilerplate_list.add(myline);
        }

        for (String path : boilerplate_list) 
            svgText = svgText + path + "\n";
        for (String path : path_list)
            svgText = svgText + path + "\n";
        for (String path : post_boilerplate_list)
            svgText = svgText + path + "\n";
        
        return svgText;
    }
public String insert_animation_graphic_tag(File f, int tempo) throws FileNotFoundException {
        //System.out.println(f.getName());
        String svgText = new String();
        ArrayList<String> pathinfo = new ArrayList();
        ArrayList<String> boilerplate_list = new ArrayList();
        ArrayList<String> post_boilerplate_list = new ArrayList();
        ArrayList<String> path_list= new ArrayList();
        String path_drawing_string = "";
        Pattern center_regex = 
                Pattern.compile("[mM]\\s*(\\d*\\.\\d*)\\,(\\d*\\.\\d*)\\s");
        Boolean pathsignal = false;
        String new_path_string;
        int id_inc = 0;
        int tol = 12;
        int min = 5;
        int inc_duration = roll.nextInt((int)60000/tempo);
        int dur_limit = 1 + roll.nextInt(20);
        boolean do_i_insert = false;
        Scanner sc = new Scanner(f);
        while (sc.hasNextLine()) {
            
            String myline = sc.nextLine();
            if (myline.contains("<path")) {
                pathsignal = true;
                //System.out.println("found start of path " + "in " + f.getName());
            }
            else if (myline.startsWith("d=")
                    || myline.contains(" d=") && pathsignal){
                myline = myline.strip();
                //sub_path_list.add(myline);
                path_drawing_string = myline;
                //System.out.println("found d= ");
            }
            else if (myline.contains("/>")) {
                if (pathsignal == false){
                    boilerplate_list.add(myline);
                    continue;
                }
                //ELSE BUILD STRING
                pathsignal = false;
                new_path_string = 
                            "<path \nid=\"path3" + id_inc +
                            "\" "
                            + "\n";
                if (roll.nextInt(2) == 0) {
                    do_i_insert = true;
                    new_path_string = "<g> \n" + new_path_string;
                }
                for (String item : pathinfo) {
                    new_path_string = 
                            new_path_string + item.strip() + "\n";
                }
                new_path_string = 
                    new_path_string + path_drawing_string.strip()
                        + "\n>\n</path>\n";
                if (do_i_insert) {
                    //FIND ANIMATION CENTER in first coordinates of path
                    String ctrx = "100";
                    String ctry = "100";
                    Matcher matcher2 = center_regex.matcher(path_drawing_string);
                    boolean matchFound2 = matcher2.find();
                    if (matchFound2) {
                        ctrx = matcher2.group(1);
                        ctry = matcher2.group(2);
                        //System.out.println(ctrx + ", "+ ctry);
                    }
                    else { 
                        System.out.println("could not find center for ");
                        System.out.println(path_drawing_string);
                    }
                    //ADD ADnimation
                    Integer my_inc = roll.nextInt(10);
                    Integer switcher = roll.nextInt(2);
                    Integer mult = -1;
                    if (switcher == 0) mult = 1;
                    String type_string = "\"rotate\"";
                    Integer vert_trans = (roll.nextInt(tol)+ min)*mult;
                    Integer horiz_trans = (roll.nextInt(tol)+min)*mult;
                    String values_string = "values=\"0 " 
                            + ctrx + " " + ctry + "; " + 
                            vert_trans + " " + ctrx + " " + ctry + "; " + 
                            "0 " + ctrx + " " + ctry + "\"";
                    int animation_chooser = roll.nextInt(5);
                    animation_chooser = 4;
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
                    
                    if (animation_chooser == 4) {
                        animate_string3 ="\n<animateMotion ";
                        animate_string3+="dur=\""+ (1 + roll.nextInt(dur_limit)) + "s\" ";
                        animate_string3+= "repeatCount=\"indefinite\" \n";
                        animate_string3+= "path=\"M" + horiz_trans + "," + vert_trans + " c" +
                        roll.nextInt(50)+","+ roll.nextInt(50) +" "+
                        roll.nextInt(50)+","+ roll.nextInt(50) +" "+
                        roll.nextInt(50)+","+ roll.nextInt(50) +"z\" />\n";
                    }
                    //Finish Add Animation
                    new_path_string = new_path_string + animate_string3 + 
                            "\n</g>";
                }            
                id_inc++;
                path_list.add(new_path_string);
                path_drawing_string = "";
                pathinfo.clear();
                do_i_insert = false;
            }
            else if (myline.contains("</g>") || myline.contains("</svg>"))
                post_boilerplate_list.add(myline);
            else if (pathsignal) pathinfo.add(myline);
            else
                boilerplate_list.add(myline);
        }

        for (String path : boilerplate_list) 
            svgText = svgText + path + "\n";
        for (String path : path_list)
            svgText = svgText + path + "\n";
        for (String path : post_boilerplate_list)
            svgText = svgText + path + "\n";
        
        return svgText;
    }
}
