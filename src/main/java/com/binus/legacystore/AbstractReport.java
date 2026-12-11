package com.binus.legacystore;

import java.util.Date;

/**
 * Template Method base class defining the invariant header, summary, detail list, and footer
 * layout shared by all operational store reports.
 */
public abstract class AbstractReport {

    protected static final String DOUBLE_LINE = "====================================================\n";
    protected static final String SINGLE_LINE = "----------------------------------------------------\n";

    /**
     * Executes the fixed report generation skeleton while delegating report-specific
     * sections to concrete subclasses.
     */
    public final String generate() {
        StringBuilder sb = new StringBuilder();
        sb.append(DOUBLE_LINE);
        sb.append(getTitle()).append("\n");
        sb.append(DOUBLE_LINE);
        sb.append("Generated: ").append(new Date()).append("\n\n");
        sb.append(buildSummary()).append("\n");
        sb.append(getDetailsHeading()).append("\n");
        sb.append(SINGLE_LINE);
        sb.append(buildDetails());
        sb.append(DOUBLE_LINE);
        return sb.toString();
    }

    /** Returns the centered report title banner text. */
    protected abstract String getTitle();

    /** Builds the aggregate summary metrics block for this report. */
    protected abstract String buildSummary();

    /** Returns the heading displayed above the itemized detail lines. */
    protected abstract String getDetailsHeading();

    /** Builds the itemized detail rows for this report. */
    protected abstract String buildDetails();
}
