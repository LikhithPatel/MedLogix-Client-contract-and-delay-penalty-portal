package com.mindmatrix.medlogix.dto;

import java.util.List;

public record ImportResult(int total, int accepted, int rejected, List<String> messages) { }
