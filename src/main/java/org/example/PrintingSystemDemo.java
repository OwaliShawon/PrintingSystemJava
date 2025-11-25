package org.example;

import java.util.*;

// ==========================================
// 1. Interfaces (Addressing ISP)
// ==========================================

/**
 * ISP (Interface Segregation Principle):
 * Instead of one fat abstract class forcing methods on unrelated subclasses,
 * we break behaviors into specific interfaces.
 */
interface ITonerSaver {
    void saveToner();
}

interface IPageSaver {
    void savePage();
    void renderPreview();
}

interface IBooster {
    void boost();
}

// ==========================================
// 2. Strategy Pattern for Toner (Addressing OCP & SRP)
// ==========================================

/**
 * SRP (Single Responsibility): Encapsulates the algorithm logic.
 * OCP (Open/Closed): We can add "Critical" or "Custom" algorithms later
 * without modifying the TonerSaveMode class.
 */
interface TonerReductionAlgorithm {
    void reduceIntensity(PrintMode mode);
}

class HighReductionAlgorithm implements TonerReductionAlgorithm {
    public void reduceIntensity(PrintMode mode) {
        System.out.println("   [Algo] Reducing color intensity using STANDARD HIGH reduction algorithm.");
        mode.setColorIntensity(mode.getColorIntensity() * 0.5); // Simulated reduction
    }
}

class MediumReductionAlgorithm implements TonerReductionAlgorithm {
    public void reduceIntensity(PrintMode mode) {
        System.out.println("   [Algo] Reducing color intensity using MEDIUM reduction algorithm.");
        mode.setColorIntensity(mode.getColorIntensity() * 0.75);
    }
}

class LowReductionAlgorithm implements TonerReductionAlgorithm {
    public void reduceIntensity(PrintMode mode) {
        System.out.println("   [Algo] Reducing color intensity using LOW reduction algorithm.");
        mode.setColorIntensity(mode.getColorIntensity() * 0.9);
    }
}

// ==========================================
// 3. Domain Entities & Modes
// ==========================================

class Document {
    private String content;
    public Document(String content) { this.content = content; }
    public String getContent() { return content; }
}

/**
 * Abstract Base Class.
 * Note: I removed the abstract methods (saveToner, etc.) from here to fix LSP violations.
 * This class now adheres to SRP by only managing common state data.
 */
abstract class PrintMode {
    // Fields required by specification
    private int numberOfPages;
    private String pageSize;
    private String orientation;
    private double colorIntensity;
    private double costPerPage;

    public PrintMode(int numberOfPages, String pageSize, String orientation, double colorIntensity, double costPerPage) {
        this.numberOfPages = numberOfPages;
        this.pageSize = pageSize;
        this.orientation = orientation;
        this.colorIntensity = colorIntensity;
        this.costPerPage = costPerPage;
    }

    // Getters and Setters
    public double getColorIntensity() { return colorIntensity; }
    public void setColorIntensity(double colorIntensity) { this.colorIntensity = colorIntensity; }
    public int getNumberOfPages() { return numberOfPages; }
    public void setNumberOfPages(int numberOfPages) { this.numberOfPages = numberOfPages; }
    public String getPageSize() { return pageSize; }
    public String getOrientation() { return orientation; }
    public double getCostPerPage() { return costPerPage; }
}

class TonerSaveMode extends PrintMode implements ITonerSaver {
    private String tonerSavingLevel; // High, Medium, Low
    private TonerReductionAlgorithm algorithm; // Composition for OCP

    public TonerSaveMode(int pages, String size, String orient, double intensity, double cost, String level) {
        super(pages, size, orient, intensity, cost);
        this.tonerSavingLevel = level;
        this.algorithm = AlgorithmFactory.getAlgorithm(level); // Simple factory to bind level to algo
    }

    /**
     * LSP (Liskov Substitution): This class only implements saveToner.
     * It is not forced to implement boost() or savePage().
     */
    @Override
    public void saveToner() {
        System.out.println("-> Executing Toner Save Mode...");
        if (algorithm != null) {
            algorithm.reduceIntensity(this);
        }
    }
}

class PageSaveMode extends PrintMode implements IPageSaver {

    public PageSaveMode(int pages, String size, String orient, double intensity, double cost) {
        super(pages, size, orient, intensity, cost);
    }

    @Override
    public void savePage() {
        System.out.println("-> Executing Page Save Mode...");
        System.out.println("   [Logic] Adjusting page size and orientation to reduce page count.");
        // Logic to reduce pages
        this.setNumberOfPages(Math.max(1, this.getNumberOfPages() / 2));
    }

    @Override
    public void renderPreview() {
        System.out.println("   [Preview] Showing preview of the updated document layout.");
    }
}

class BoosterMode extends PrintMode implements IBooster {
    private double intensityThreshold;

    public BoosterMode(int pages, String size, String orient, double intensity, double cost, double threshold) {
        super(pages, size, orient, intensity, cost);
        this.intensityThreshold = threshold;
    }

    @Override
    public void boost() {
        System.out.println("-> Executing Booster Mode...");
        if (this.getColorIntensity() < intensityThreshold) {
            System.out.println("   [Logic] Boosting intensity to threshold: " + intensityThreshold);
            this.setColorIntensity(intensityThreshold);
        } else {
            System.out.println("   [Logic] Intensity already meets or exceeds threshold.");
        }
    }
}

// Helper to simulate the selection logic mentioned in spec
class AlgorithmFactory {
    public static TonerReductionAlgorithm getAlgorithm(String level) {
        switch (level.toLowerCase()) {
            case "high": return new HighReductionAlgorithm();
            case "medium": return new MediumReductionAlgorithm();
            case "low": return new LowReductionAlgorithm();
            default: return new LowReductionAlgorithm();
        }
    }
}

// ==========================================
// 4. Job Management (Addressing DIP)
// ==========================================

class PrioritySetting {
    private int priorityLevel; // Higher number = higher priority

    public PrioritySetting(int level) { this.priorityLevel = level; }
    public int getPriorityLevel() { return priorityLevel; }
    public void setPriorityLevel(int level) { this.priorityLevel = level; }
}

class PrintRequest implements Comparable<PrintRequest> {
    private Document document;
    // Using composition. These can be null if a specific mode isn't requested.
    private TonerSaveMode tonerSaveMode;
    private PageSaveMode pageSaveMode;
    private BoosterMode boosterMode;
    private PrioritySetting priority; // Each request has a priority context

    public PrintRequest(Document doc, TonerSaveMode tsm, PageSaveMode psm, BoosterMode bm, PrioritySetting priority) {
        this.document = doc;
        this.tonerSaveMode = tsm;
        this.pageSaveMode = psm;
        this.boosterMode = bm;
        this.priority = priority;
    }

    // Getters for the modes
    public TonerSaveMode getTonerSaveMode() { return tonerSaveMode; }
    public PageSaveMode getPageSaveMode() { return pageSaveMode; }
    public BoosterMode getBoosterMode() { return boosterMode; }

    public PrioritySetting getPriority() { return priority; }
    public void setPriority(PrioritySetting p) { this.priority = p; }

    @Override
    public int compareTo(PrintRequest other) {
        // Higher priority comes first
        return Integer.compare(other.priority.getPriorityLevel(), this.priority.getPriorityLevel());
    }

    public String getDocContent() { return document.getContent(); }
}

class PrintJob {
    // DIP: We use a Queue of PrintRequests.
    // The queue logic depends on the data inside Request, not the implementation of printing.
    private PriorityQueue<PrintRequest> jobQueue;
    private PrioritySetting globalSetting; // Default setting for new jobs

    public PrintJob() {
        this.jobQueue = new PriorityQueue<>();
        this.globalSetting = new PrioritySetting(1);
    }

    public void pullJob(PrintRequest request) {
        // Assign priority based on setting if not manually overridden, then add to queue
        System.out.println("Received Job: " + request.getDocContent() + " | Priority: " + request.getPriority().getPriorityLevel());
        jobQueue.add(request);
        processQueue();
    }

    public void changePriority(PrintRequest request, int newLevel) {
        // Remove, update, re-add to re-sort the PriorityQueue
        if(jobQueue.remove(request)) {
            request.getPriority().setPriorityLevel(newLevel);
            jobQueue.add(request);
            System.out.println("Priority changed for: " + request.getDocContent());
        }
    }

    /**
     * Simulates sending the job to production.
     * DIP applied here: This method doesn't know HOW toner is saved,
     * it just calls the interface methods if they exist.
     */
    private void processQueue() {
        while (!jobQueue.isEmpty()) {
            PrintRequest req = jobQueue.poll();
            System.out.println("\n--- Processing: " + req.getDocContent() + " ---");

            // Processing Page Save Logic
            if (req.getPageSaveMode() != null) {
                req.getPageSaveMode().savePage();
                req.getPageSaveMode().renderPreview();
            }

            // Processing Toner Save Logic
            if (req.getTonerSaveMode() != null) {
                req.getTonerSaveMode().saveToner();
            }

            // Processing Booster Logic
            if (req.getBoosterMode() != null) {
                req.getBoosterMode().boost();
            }

            System.out.println("Job Sent to Printer.\n");
        }
    }
}

// ==========================================
// 5. Simulation (Main)
// ==========================================

public class PrintingSystemDemo {
    public static void main(String[] args) {
        System.out.println("=== Printing Management System Simulation ===\n");

        PrintJob printJobManager = new PrintJob();
        Document doc1 = new Document("Thesis.pdf");
        Document doc2 = new Document("Photo.jpg");

        // Scenario 1: User wants to save Toner (High saving) and Pages
        TonerSaveMode tsMode = new TonerSaveMode(100, "A4", "Portrait", 100.0, 0.5, "High");
        PageSaveMode psMode = new PageSaveMode(100, "A4", "Portrait", 100.0, 0.5);

        // Scenario 2: User wants to Boost quality
        BoosterMode bMode = new BoosterMode(1, "A4", "Landscape", 50.0, 2.0, 95.0);

        // Creating requests
        PrintRequest req1 = new PrintRequest(doc1, tsMode, psMode, null, new PrioritySetting(1));
        PrintRequest req2 = new PrintRequest(doc2, null, null, bMode, new PrioritySetting(5)); // Higher priority

        // Pulling jobs
        printJobManager.pullJob(req1);
        printJobManager.pullJob(req2); // Should be processed first due to priority
    }
}

