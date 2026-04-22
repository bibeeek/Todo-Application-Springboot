package com.pm.todoapplication.Enum;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum Status {

    @JsonProperty("COMPLETED")
    COMPLETED,

    @JsonProperty("REMAINING")
    REMAINING
}