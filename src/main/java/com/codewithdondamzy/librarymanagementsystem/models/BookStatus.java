package com.codewithdondamzy.librarymanagementsystem.models;

import lombok.Getter;
import lombok.Setter;

@Getter
public enum BookStatus {
    AVAILABLE,
    BORROWED,
    RESERVED
}
