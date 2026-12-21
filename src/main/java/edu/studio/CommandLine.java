package edu.studio;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Scanner;

/** Optional CLI using the same Java processing engine as the web app. */
public class CommandLine {
    public static void main(String[] args) throws Exception {
        Scanner sc=new Scanner(System.in);
        System.out.println("JAVA IMAGE PROCESSING - CLI");
        System.out.print("Input image path: "); File inputFile=new File(sc.nextLine().trim());
        BufferedImage original=ImageIO.read(inputFile);
        if(original==null) throw new IllegalArgumentException("Could not read image.");
        BufferedImage current=ImageProcessor.copy(original);
        while(true){
            System.out.println("\n1 Grayscale  2 Rotate CW  3 Rotate CCW  4 Brightness  5 Flip");
            System.out.println("6 Blur  7 Crop  8 Boundary detection  9 Invert  10 Custom filter");
            System.out.println("11 Save image  12 Restore original  13 Exit");
            System.out.print("Choose: "); int choice=Integer.parseInt(sc.nextLine().trim());
            if(choice==13) break;
            if(choice==11){System.out.print("Save as (PNG path): ");ImageIO.write(current,"png",new File(sc.nextLine().trim()));continue;}
            if(choice==12){current=ImageProcessor.copy(original);continue;}
            String op=switch(choice){case 1->"grayscale";case 2->"clockwise";case 3->"anticlockwise";case 4->"brightness";case 5->"flip";case 6->"blur";case 7->"crop";case 8->"edges";case 9->"invert";case 10->"custom";default->throw new IllegalArgumentException("Invalid choice");};
            int b=0,x=0,y=0,w=current.getWidth(),h=current.getHeight();String f="horizontal";float[] k=null;
            if(choice==4){System.out.print("Brightness (-100 to 100): ");b=Integer.parseInt(sc.nextLine());}
            if(choice==5){System.out.print("Flip horizontal or vertical: ");f=sc.nextLine().trim();}
            if(choice==7){System.out.print("x y width height: ");String[] a=sc.nextLine().trim().split("\\s+");x=Integer.parseInt(a[0]);y=Integer.parseInt(a[1]);w=Integer.parseInt(a[2]);h=Integer.parseInt(a[3]);}
            if(choice==10){System.out.println("Enter 9 numbers for 3x3 filter, separated by spaces:");String[] a=sc.nextLine().trim().split("\\s+");k=new float[9];for(int i=0;i<9;i++)k[i]=Float.parseFloat(a[i]);}
            current=ImageProcessor.apply(current,op,b,f,x,y,w,h,k);System.out.println("Applied: "+op);
        }
        sc.close();
    }
}
