#!/bin/bash
# Script to run fractal flame generator
mvn compile exec:java -Dexec.mainClass="dev.fractal.Application" -Dexec.args="$@"
