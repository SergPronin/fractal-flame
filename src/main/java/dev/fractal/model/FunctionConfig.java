package dev.fractal.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Представляет конфигурацию функции трансформации с её весом. */
public record FunctionConfig(@JsonProperty("name") String name, @JsonProperty("weight") double weight) {}
