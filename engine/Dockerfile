# The extension engine (Suwayomi-Server, MPL-2.0) with the Android calls it lacks put in: the upstream image, its jar
# rebuilt with the files under android/ (the changed source is here, as the licence asks).
ARG ENGINE_IMAGE=ghcr.io/suwayomi/suwayomi-server:preview
FROM ${ENGINE_IMAGE} AS engine

# The jar is the same for every platform, so it is rebuilt on the building machine's own.
FROM --platform=$BUILDPLATFORM eclipse-temurin:25-jdk-noble AS patch
COPY --from=engine /home/suwayomi/startup/tachidesk_latest.jar /in.jar
COPY PatchJar.java /src/
COPY android /src/android
RUN javac --release 21 -encoding utf-8 -nowarn -cp /in.jar -d /classes $(find /src/android -name '*.java') \
 && java /src/PatchJar.java /in.jar /classes /out.jar

FROM engine
COPY --from=patch --chown=suwayomi:suwayomi /out.jar /home/suwayomi/startup/tachidesk_latest.jar
