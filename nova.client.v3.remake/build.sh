#!/bin/sh
# Requires JDK 21. Produces build/libs/nova.client.v3.remake-1.0.0.jar
chmod +x gradlew
./gradlew build && echo "Done! Copy build/libs/nova.client.v3.remake-1.0.0.jar into your .minecraft/mods folder."
