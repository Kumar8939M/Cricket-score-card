package com.cricket.scorer.utils;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for DateTimeUtils - covers all date/time formatting methods.
 */
public class DateTimeUtilsTest {

    // ==================== formatDate ====================

    @Test
    public void formatDate_withValidTimestamp_returnsFormattedDate() {
        // Jan 15, 2024 in millis (any timezone should produce a date string)
        long timestamp = 1705276800000L; // approx 15 Jan 2024
        String result = DateTimeUtils.formatDate(timestamp);
        assertNotNull(result);
        assertFalse(result.isEmpty());
        // Should contain slashes (dd/MM/yyyy format)
        assertTrue("Date should contain / separators", result.contains("/"));
    }

    @Test
    public void formatDate_withZeroTimestamp_returnsEpochDate() {
        // Unix epoch: 01/01/1970
        String result = DateTimeUtils.formatDate(0);
        assertNotNull(result);
        assertTrue(result.contains("01"));
        assertTrue(result.contains("1970"));
    }

    @Test
    public void formatDate_withCurrentTimestamp_returnsToday() {
        String result = DateTimeUtils.formatDate(System.currentTimeMillis());
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    // ==================== formatTime ====================

    @Test
    public void formatTime_withValidTimestamp_returnsFormattedTime() {
        long timestamp = 1705276800000L;
        String result = DateTimeUtils.formatTime(timestamp);
        assertNotNull(result);
        assertFalse(result.isEmpty());
        // HH:mm format should contain a colon
        assertTrue("Time should contain : separator", result.contains(":"));
    }

    // ==================== formatDateTime ====================

    @Test
    public void formatDateTime_withValidTimestamp_returnsFormattedDateTime() {
        long timestamp = 1705276800000L;
        String result = DateTimeUtils.formatDateTime(timestamp);
        assertNotNull(result);
        // Should contain both date and time separators
        assertTrue(result.contains("/"));
        assertTrue(result.contains(":"));
    }

    // ==================== getRelativeTime ====================

    @Test
    public void getRelativeTime_justNow_returnsJustNow() {
        String result = DateTimeUtils.getRelativeTime(System.currentTimeMillis());
        assertEquals("just now", result);
    }

    @Test
    public void getRelativeTime_fiveMinutesAgo_returnsMinAgo() {
        long fiveMinAgo = System.currentTimeMillis() - (5 * 60 * 1000);
        String result = DateTimeUtils.getRelativeTime(fiveMinAgo);
        assertTrue("Should contain 'min ago'", result.contains("min ago"));
        assertTrue(result.contains("5"));
    }

    @Test
    public void getRelativeTime_twoHoursAgo_returnsHoursAgo() {
        long twoHoursAgo = System.currentTimeMillis() - (2 * 60 * 60 * 1000);
        String result = DateTimeUtils.getRelativeTime(twoHoursAgo);
        assertTrue("Should contain 'hours ago'", result.contains("hours ago"));
        assertTrue(result.contains("2"));
    }

    @Test
    public void getRelativeTime_threeDaysAgo_returnsDaysAgo() {
        long threeDaysAgo = System.currentTimeMillis() - (3L * 24 * 60 * 60 * 1000);
        String result = DateTimeUtils.getRelativeTime(threeDaysAgo);
        assertTrue("Should contain 'days ago'", result.contains("days ago"));
        assertTrue(result.contains("3"));
    }

    @Test
    public void getRelativeTime_thirtySecondsAgo_returnsJustNow() {
        long thirtySecAgo = System.currentTimeMillis() - (30 * 1000);
        String result = DateTimeUtils.getRelativeTime(thirtySecAgo);
        assertEquals("just now", result);
    }

    @Test
    public void getRelativeTime_fiftyNineMinAgo_returnsMinAgo() {
        long fiftyNineMinAgo = System.currentTimeMillis() - (59 * 60 * 1000);
        String result = DateTimeUtils.getRelativeTime(fiftyNineMinAgo);
        assertTrue(result.contains("min ago"));
    }

    @Test
    public void getRelativeTime_twentyThreeHoursAgo_returnsHoursAgo() {
        long twentyThreeHrsAgo = System.currentTimeMillis() - (23L * 60 * 60 * 1000);
        String result = DateTimeUtils.getRelativeTime(twentyThreeHrsAgo);
        assertTrue(result.contains("hours ago"));
    }
}

