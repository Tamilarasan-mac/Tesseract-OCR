package com.example;

import net.sourceforge.tess4j.Tesseract;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {

    public static void main(String[] args) {

        try {

            File imageFile = new File("sample.png");

            if (!imageFile.exists()) {
                System.out.println("Image not found: " + imageFile.getAbsolutePath());
                return;
            }

            BufferedImage image = ImageIO.read(imageFile);

            int width = image.getWidth();
            int height = image.getHeight();

            System.out.println("Image Size : " + width + " x " + height);

            // Split image into two columns
            int splitX = (int) (width * 0.48);

            BufferedImage nameImage =
                    image.getSubimage(0, 0, splitX, height);

            BufferedImage phoneImage =
                    image.getSubimage(splitX, 0, width - splitX, height);

            //---------------- NAME OCR ----------------

            Tesseract nameOCR = new Tesseract();
            nameOCR.setDatapath(new File("tessdata").getAbsolutePath());
            nameOCR.setLanguage("eng");
            nameOCR.setPageSegMode(6);

            String nameText = nameOCR.doOCR(nameImage);

            //---------------- PHONE OCR ----------------

            Tesseract phoneOCR = new Tesseract();
            phoneOCR.setDatapath(new File("tessdata").getAbsolutePath());
            phoneOCR.setLanguage("eng");
            phoneOCR.setPageSegMode(6);

            String phoneText = phoneOCR.doOCR(phoneImage);

           
            List<String> names = new ArrayList<>();

            for (String line : nameText.split("\\R")) {

                line = line
                        .replace("|", "")
                        .replace("_", "")
                        .replace("'", "")
                        .replace(".", "")
                        .trim();

                if (!line.isEmpty()) {
                    names.add(line);
                }
            }

            //---------------- Extract Numbers ----------------

            List<String> numbers = new ArrayList<>();

            Pattern pattern = Pattern.compile("\\d{9,10}");

            Matcher matcher = pattern.matcher(phoneText);

            while (matcher.find()) {
                numbers.add(matcher.group());
            }

            //---------------- Print Table ----------------

            System.out.println();
            System.out.println("==============================================");
            System.out.printf("%-25s %-15s%n", "NAME", "PHONE");
            System.out.println("==============================================");

            int rows = Math.max(names.size(), numbers.size());

            for (int i = 0; i < rows; i++) {

                String name = i < names.size() ? names.get(i) : "";
                String phone = i < numbers.size() ? numbers.get(i) : "";

                System.out.printf("%-25s %-15s%n", name, phone);
            }

            System.out.println("==============================================");

            System.out.println("\nNames Found   : " + names.size());
            System.out.println("Phones Found  : " + numbers.size());

        } catch (Exception e) {

            System.out.println("OCR Error");
            e.printStackTrace();
        }
    }
}