package com.codehub.platform.certification.model;

/**
 * Certification status calculated from the expiry date (Glossary 2.8.3). Never stored:
 * it changes with the calendar, so it is computed on read.
 */
public enum CertificationValidity {
    /** The certification has no expiry date. */
    NO_EXPIRY,
    /** Expires more than 90 days from today. */
    VALID,
    /** Expires within the next 90 days (today included). */
    EXPIRING,
    /** The expiry date is in the past. */
    EXPIRED
}
