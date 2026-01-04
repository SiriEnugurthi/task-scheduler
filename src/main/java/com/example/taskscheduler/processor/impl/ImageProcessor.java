package com.example.taskscheduler.processor.impl;

import com.example.taskscheduler.model.Job;
import com.example.taskscheduler.processor.JobProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;

@Slf4j
@Component("IMAGE")
public class ImageProcessor implements JobProcessor {

    private static final String UPLOAD_DIR = "uploads/";

    @Override
    public void process(Job job) throws Exception {
        String filename = job.getPayload();
        File inputFile = new File(UPLOAD_DIR + filename);

        if (!inputFile.exists()) {
            throw new IllegalArgumentException("File not found: " + filename);
        }

        log.info("Processing Image: {}", filename);
        BufferedImage validImage = ImageIO.read(inputFile);

        // Convert to Grayscale
        BufferedImage grayscale = new BufferedImage(
                validImage.getWidth(), validImage.getHeight(), BufferedImage.TYPE_BYTE_GRAY);

        Graphics2D g = grayscale.createGraphics();
        g.drawImage(validImage, 0, 0, null);
        g.dispose();

        String outputName = "processed_" + filename;
        File outputFile = new File(UPLOAD_DIR + outputName);
        ImageIO.write(grayscale, "png", outputFile); // specific cases might fail if not png/jpg matching but keeping
                                                     // simple

        log.info("Saved processed image: {}", outputName);
        job.setResult("Processed: " + outputName);
    }
}
