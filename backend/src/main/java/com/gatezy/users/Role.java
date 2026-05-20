package com.gatezy.users;

import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.STRING)
public enum Role {
    STUDENT,
    VENDOR,
    DELIVERY_PARTNER,
    ADMIN
}
