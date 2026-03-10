package dev.fractal.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Представляет параметры аффинного преобразования. Аффинное преобразование: x' = a*x + b*y + c, y' = d*x + e*y + f */
public record AffineParams(
        @JsonProperty("a") double a,
        @JsonProperty("b") double b,
        @JsonProperty("c") double c,
        @JsonProperty("d") double d,
        @JsonProperty("e") double e,
        @JsonProperty("f") double f) {}
