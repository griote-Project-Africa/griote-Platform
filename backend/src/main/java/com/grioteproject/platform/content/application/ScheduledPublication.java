package com.grioteproject.platform.content.application;

public interface ScheduledPublication {

    /** Puts online every article and announcement whose publication date has come. Returns how many. */
    int publishDue();
}
