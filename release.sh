#!/bin/bash
set -e

./gradlew bundleRelease

cd app/build/intermediates/stripped_native_libs/release/stripReleaseDebugSymbols/out/lib
zip -r ../../../../../../outputs/bundle/release/native-debug-symbols.zip arm64-v8a armeabi-v7a x86 x86_64

echo ""
echo "AAB:     app/build/outputs/bundle/release/app-release.aab"
echo "Symbols: app/build/outputs/bundle/release/native-debug-symbols.zip"
