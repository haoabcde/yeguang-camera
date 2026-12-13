#!/usr/bin/env bash
# Build the JNI library used by the ARM64 APK, retaining the stock 4.11 Java API.
set -eu
: "${ANDROID_NDK_HOME:?Set ANDROID_NDK_HOME to the NDK r28c directory}"
: "${ANDROID_HOME:?Set ANDROID_HOME to the Android SDK directory}"
export ANDROID_SDK="$ANDROID_HOME" ANDROID_NDK="$ANDROID_NDK_HOME"
root="$(cd "$(dirname "$0")/.." && pwd)"
work="$root/build/slim-opencv"
src="${OPENCV_SOURCE:-$work/opencv-4.11.0}"
mkdir -p "$work"
if [ ! -d "$src" ]; then
    curl -fSL --retry 2 https://codeload.github.com/opencv/opencv/zip/refs/tags/4.11.0 -o "$work/cv.zip"
    echo "11dbd2c8d248fa97ac7d20f33c4bab8559ef32835d1c9274009150bb2cf5218a  $work/cv.zip" | shasum -a 256 -c -
    unzip -q "$work/cv.zip" -d "$work"
fi
cmake -G Ninja -S "$src" -B "$work/out" \
    -DCMAKE_TOOLCHAIN_FILE="$ANDROID_NDK_HOME/build/cmake/android.toolchain.cmake" \
    -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-28 -DANDROID_STL=c++_shared \
    -DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON -DCMAKE_BUILD_TYPE=Release \
    -DBUILD_LIST=core,imgproc,photo,java,java_bindings_generator -DBUILD_SHARED_LIBS=OFF \
    -DBUILD_FAT_JAVA_LIB=ON -DOPENCV_SKIP_FAT_JAVA_LIB_LD_RULES=ON \
    -DBUILD_TESTS=OFF -DBUILD_PERF_TESTS=OFF -DBUILD_EXAMPLES=OFF \
    -DBUILD_ANDROID_EXAMPLES=OFF -DBUILD_ANDROID_PROJECTS=OFF -DANDROID_PROJECTS_BUILD_TYPE=GRADLE \
    -DWITH_OPENCL=OFF -DWITH_ITT=OFF -DWITH_ADE=OFF -DWITH_TBB=OFF \
    -DPYTHON3_EXECUTABLE="$(command -v python3)" -DOPENCV_DISABLE_PKG_CONFIG=ON
cmake --build "$work/out" --target opencv_java --parallel "${JOBS:-6}"
test -s "$work/out/jni/arm64-v8a/libopencv_java4.so"
