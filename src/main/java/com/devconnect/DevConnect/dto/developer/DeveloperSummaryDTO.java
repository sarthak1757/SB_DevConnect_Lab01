package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

/**
 * Small "who is this" view of a developer, used inside project responses
 * (owner and members). Avoids nesting the full Developer entity graph.
 */
public class DeveloperSummaryDTO {

    private Long id;

    private String name;

    public DeveloperSummaryDTO() {
        // Default constructor required by Jackson
    }

    public static DeveloperSummaryDTO from(Developer developer) {
        DeveloperSummaryDTO summary = new DeveloperSummaryDTO();
        summary.id = developer.getDeveloperId();
        summary.name = developer.getName();
        return summary;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

}
