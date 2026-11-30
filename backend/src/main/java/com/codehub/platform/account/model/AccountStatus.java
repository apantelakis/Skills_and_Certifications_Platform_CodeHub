package com.codehub.platform.account.model;

/** Account lifecycle: invited by an administrator (UC-03), active after setting a password, or disabled. */
public enum AccountStatus {
    INVITED, ACTIVE, DISABLED
}
