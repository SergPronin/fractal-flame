package dev.fractal.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Представляет конфигурацию размера изображения. */
public record Size(@JsonProperty("width") int width, @JsonProperty("height") int height) {}
