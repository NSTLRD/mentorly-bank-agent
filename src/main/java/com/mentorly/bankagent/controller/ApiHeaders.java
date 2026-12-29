package com.mentorly.bankagent.controller;

// DEMO ONLY: in a real app the customer id comes from Spring Security, never from a header.
final class ApiHeaders {

    static final String CUSTOMER = "X-Customer";

    private ApiHeaders() {
    }
}
