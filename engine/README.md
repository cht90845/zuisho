# Zuisho extension engine

The source of `ghcr.io/cht90845/zuisho:engine-20261230`: Suwayomi-Server (MPL-2.0,
https://github.com/Suwayomi/Suwayomi-Server) with the files under `android/` put into its jar. The Windows app
carries the same change.

    docker build --build-arg ENGINE_IMAGE=ghcr.io/suwayomi/suwayomi-server@sha256:27dd1b51c0497b8ed4ed7c22f8564483990ce04b376cacb73eab419e80022b75 -t zuisho-engine .
