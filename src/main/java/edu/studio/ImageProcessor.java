package edu.studio;

import java.awt.*;
import java.awt.image.*;
import java.util.*;

public class ImageProcessor {
    public static BufferedImage apply(BufferedImage source, String operation, int brightness,
            String flip, int x, int y, int width, int height, float[] customKernel) {
        BufferedImage image = copy(source);
        switch (operation.toLowerCase()) {
            case "grayscale": return grayscale(image);
            case "clockwise": return rotate(image, true);
            case "anticlockwise": return rotate(image, false);
            case "brightness": return brightness(image, brightness);
            case "flip": return flip(image, flip);
            case "blur": return convolve(image, new float[]{1/9f,1/9f,1/9f,1/9f,1/9f,1/9f,1/9f,1/9f,1/9f});
            case "crop":
                if (width <= 0 || height <= 0 || x < 0 || y < 0 || x + width > image.getWidth() || y + height > image.getHeight())
                    throw new IllegalArgumentException("Crop rectangle is outside the image.");
                BufferedImage cropped = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                Graphics2D cg = cropped.createGraphics();
                cg.drawImage(image, 0, 0, width, height, x, y, x+width, y+height, null); cg.dispose();
                return cropped;
            case "edges":
                return convolve(grayscale(image), new float[]{-1,-1,-1,-1,8,-1,-1,-1,-1});
            case "invert": return invert(image);
            case "custom":
                if (customKernel == null || customKernel.length != 9) throw new IllegalArgumentException("Custom filter needs 9 values.");
                return convolve(image, customKernel);
            default: throw new IllegalArgumentException("Unknown operation: " + operation);
        }
    }

    static BufferedImage copy(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics(); g.drawImage(src,0,0,null); g.dispose(); return out;
    }
    static BufferedImage grayscale(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(),src.getHeight(),BufferedImage.TYPE_INT_ARGB);
        for(int yy=0;yy<src.getHeight();yy++) for(int xx=0;xx<src.getWidth();xx++){
            int p=src.getRGB(xx,yy), a=(p>>>24)&255, r=(p>>>16)&255, g=(p>>>8)&255, b=p&255;
            int v=(int)(.299*r+.587*g+.114*b); out.setRGB(xx,yy,(a<<24)|(v<<16)|(v<<8)|v);
        } return out;
    }
    static BufferedImage rotate(BufferedImage src, boolean cw) {
        int w=src.getWidth(), h=src.getHeight();
        BufferedImage out=new BufferedImage(h,w,BufferedImage.TYPE_INT_ARGB);
        for(int yy=0;yy<h;yy++) for(int xx=0;xx<w;xx++)
            out.setRGB(cw ? h-1-yy : yy, cw ? xx : w-1-xx, src.getRGB(xx,yy));
        return out;
    }
    static BufferedImage brightness(BufferedImage src,int amount) {
        BufferedImage out=copy(src);
        for(int yy=0;yy<out.getHeight();yy++) for(int xx=0;xx<out.getWidth();xx++){
            int p=out.getRGB(xx,yy), a=p>>>24, r=clamp(((p>>>16)&255)+amount), g=clamp(((p>>>8)&255)+amount), b=clamp((p&255)+amount);
            out.setRGB(xx,yy,(a<<24)|(r<<16)|(g<<8)|b);
        } return out;
    }
    static BufferedImage flip(BufferedImage src,String direction) {
        int w=src.getWidth(),h=src.getHeight(); BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        for(int yy=0;yy<h;yy++) for(int xx=0;xx<w;xx++)
            out.setRGB(direction.equalsIgnoreCase("vertical") ? xx : w-1-xx,
                       direction.equalsIgnoreCase("vertical") ? h-1-yy : yy, src.getRGB(xx,yy));
        return out;
    }
    static BufferedImage invert(BufferedImage src) {
        BufferedImage out=copy(src);
        for(int yy=0;yy<out.getHeight();yy++) for(int xx=0;xx<out.getWidth();xx++){
            int p=out.getRGB(xx,yy), a=p>>>24; out.setRGB(xx,yy,(a<<24)|((255-((p>>>16)&255))<<16)|((255-((p>>>8)&255))<<8)|(255-(p&255)));
        } return out;
    }
    static BufferedImage convolve(BufferedImage src,float[] kernel) {
        Kernel k=new Kernel(3,3,kernel);
        ConvolveOp op=new ConvolveOp(k,ConvolveOp.EDGE_NO_OP,null);
        BufferedImage out=new BufferedImage(src.getWidth(),src.getHeight(),BufferedImage.TYPE_INT_ARGB);
        op.filter(src,out); return out;
    }
    static int clamp(int v){return Math.max(0,Math.min(255,v));}
}
