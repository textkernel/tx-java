// Copyright © 2023 Textkernel BV. All rights reserved.
// This file is provided for use by, or on behalf of, Textkernel licensees
// within the terms of their license of Textkernel products or Textkernel customers
// within the Terms of Service pertaining to the Textkernel SaaS products.

package com.textkernel.tx.services;

import com.textkernel.tx.DataCenter;
import org.junit.jupiter.api.Test;

import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

public class ApiEndpointsTests {

    private static final String BASE = "https://api.us.textkernel.com/tx/v10";
    private final ApiEndpoints endpoints = new ApiEndpoints(new DataCenter(BASE));

    private static final String[] INVALID_IDS = {
        "../admin",
        "..",
        "../../account",
        "..\\admin",
        "%2e%2e%2fadmin",
        "%2e%2e/admin",
        "..%2fadmin",
        "doc/other",
        "doc?x=1",
        "doc#frag",
        "doc id",
        "doc;x",
        "doc%00",
        "",
        null
    };

    private void assertRejectsInvalid(Function<String, String> endpoint) {
        for (String id : INVALID_IDS) {
            assertThrows(IllegalArgumentException.class, () -> endpoint.apply(id), "Expected rejection of id: " + id);
        }
    }

    @Test
    public void matchV2CandidatesAddDocumentRejectsTraversal() {
        assertRejectsInvalid(endpoints::matchV2CandidatesAddDocument);
    }

    @Test
    public void matchV2JobsAddDocumentRejectsTraversal() {
        assertRejectsInvalid(endpoints::matchV2JobsAddDocument);
    }

    @Test
    public void matchV2AddDocumentAcceptsValidIds() {
        assertEquals(BASE + "/matchv2/candidates/abc-123_DEF", endpoints.matchV2CandidatesAddDocument("abc-123_DEF"));
        assertEquals(BASE + "/matchv2/vacancies/abc-123_DEF", endpoints.matchV2JobsAddDocument("abc-123_DEF"));
    }
}
