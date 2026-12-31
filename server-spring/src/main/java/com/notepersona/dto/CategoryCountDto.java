package com.notepersona.dto;

/** One category folder: its name and how many notes are in it. */
public record CategoryCountDto(String category, int count) {
}
